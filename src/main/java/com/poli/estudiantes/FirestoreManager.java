package com.poli.estudiantes;

import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Clase encargada de gestionar la conexión con Firebase/Firestore
 * y de realizar las operaciones CRUD (Crear, Buscar, Editar, Eliminar)
 * sobre la colección "estudiantes".
 */
public class FirestoreManager {

    private static final String NOMBRE_COLECCION = "estudiantes_actividad_final"; // Cambia el nombre de la colección si es necesario
    private Firestore db;

    /**
     * Inicializa la conexión con Firebase utilizando el archivo de credenciales
     * de la cuenta de servicio (Service Account JSON) generado desde la
     * consola de Firebase.
     *
     * @param rutaCredenciales ruta del archivo JSON de credenciales
     * @throws IOException si el archivo de credenciales no existe o es inválido
     */
    public void inicializar(String rutaCredenciales) throws IOException {
        FileInputStream serviceAccount = new FileInputStream(rutaCredenciales);

        GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount);

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .build();

        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options);
        }

        this.db = FirestoreClient.getFirestore();
        System.out.println("Conexión con Firestore inicializada correctamente.\n");
    }

    /**
     * CREATE - Inserta un estudiante en la colección de Firestore.
     * Firestore genera automáticamente el ID del documento (Auto-ID).
     *
     * @param estudiante objeto Estudiante a insertar
     * @return el ID del documento generado
     */
    public String insertarEstudiante(Estudiante estudiante) throws ExecutionException, InterruptedException {
        CollectionReference coleccion = db.collection(NOMBRE_COLECCION);
        ApiFuture<DocumentReference> future = coleccion.add(convertirAMapa(estudiante));
        DocumentReference docRef = future.get();
        return docRef.getId();
    }

    /**
     * CREATE (masivo) - Inserta una lista completa de estudiantes, uno por uno,
     * mostrando el progreso en consola. Utilizado para la carga inicial desde el CSV.
     */
    public void cargarEstudiantesDesdeLista(List<Estudiante> estudiantes) throws ExecutionException, InterruptedException {
        int contador = 0;
        for (Estudiante e : estudiantes) {
            String id = insertarEstudiante(e);
            contador++;
            System.out.println(contador + ". Insertado -> ID: " + id + " | " + e);
        }
        System.out.println("\nCarga finalizada. Total de registros insertados: " + contador);
    }

    /**
     * READ - Busca un estudiante por su ID de documento en Firestore.
     *
     * @param idDocumento ID del documento a buscar
     * @return el DocumentSnapshot encontrado, o null si no existe
     */
    public DocumentSnapshot buscarPorId(String idDocumento) throws ExecutionException, InterruptedException {
        DocumentReference docRef = db.collection(NOMBRE_COLECCION).document(idDocumento);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot documento = future.get();

        if (documento.exists()) {
            return documento;
        } else {
            return null;
        }
    }

    /**
     * READ - Busca estudiantes cuyo campo "correo" coincida exactamente
     * con el valor indicado (el correo es único por estudiante).
     *
     * @param correo correo electrónico a buscar
     * @return lista de documentos que coinciden con la búsqueda
     */
    public List<QueryDocumentSnapshot> buscarPorCorreo(String correo) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = db.collection(NOMBRE_COLECCION)
                .whereEqualTo("correo", correo)
                .get();
        QuerySnapshot querySnapshot = future.get();
        return querySnapshot.getDocuments();
    }

    /**
     * READ - Busca estudiantes cuyo nombre o apellido contenga el texto indicado.
     * Firestore no soporta búsquedas "contains" nativas sobre texto, por lo que
     * la búsqueda se realiza descargando la colección y filtrando en memoria.
     *
     * @param texto texto a buscar dentro de nombre o apellido (no sensible a mayúsculas)
     * @return lista de documentos que coinciden
     */
    public List<QueryDocumentSnapshot> buscarPorNombreOApellido(String texto) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = db.collection(NOMBRE_COLECCION).get();
        QuerySnapshot querySnapshot = future.get();

        String textoBusqueda = texto.toLowerCase().trim();
        return querySnapshot.getDocuments().stream()
                .filter(doc -> {
                    String nombre = String.valueOf(doc.get("nombre")).toLowerCase();
                    String apellido = String.valueOf(doc.get("apellido")).toLowerCase();
                    return nombre.contains(textoBusqueda) || apellido.contains(textoBusqueda);
                })
                .collect(Collectors.toList());
    }

    /**
     * READ (todos) - Retorna todos los documentos de la colección "estudiantes".
     */
    public List<QueryDocumentSnapshot> listarTodos() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = db.collection(NOMBRE_COLECCION).get();
        QuerySnapshot querySnapshot = future.get();
        return querySnapshot.getDocuments();
    }

    /**
     * UPDATE - Edita uno o varios campos de un estudiante existente,
     * identificado por su ID de documento.
     *
     * @param idDocumento ID del documento a editar
     * @param camposActualizados mapa con los campos y nuevos valores a actualizar
     */
    public void editarEstudiante(String idDocumento, Map<String, Object> camposActualizados)
            throws ExecutionException, InterruptedException {
        DocumentReference docRef = db.collection(NOMBRE_COLECCION).document(idDocumento);
        ApiFuture<WriteResult> future = docRef.update(camposActualizados);
        future.get(); // Espera la confirmación de la operación
    }

    /**
     * READ - Busca estudiantes por texto libre: coincide contra nombre, apellido o correo.
     * Si el texto está vacío retorna todos los registros.
     * Retorna objetos Estudiante con el id de documento ya asignado.
     *
     * @param texto texto a buscar (puede ser vacío para traer todos)
     * @return lista de Estudiante que coinciden con la búsqueda
     */
    public List<Estudiante> buscarPorTexto(String texto) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = db.collection(NOMBRE_COLECCION).get();
        List<QueryDocumentSnapshot> docs = future.get().getDocuments();

        if (texto != null && !texto.trim().isEmpty()) {
            String q = texto.toLowerCase().trim();
            docs = docs.stream()
                    .filter(doc -> {
                        String nombre   = String.valueOf(doc.get("nombre")).toLowerCase();
                        String apellido = String.valueOf(doc.get("apellido")).toLowerCase();
                        String correo   = String.valueOf(doc.get("correo")).toLowerCase();
                        return nombre.contains(q) || apellido.contains(q) || correo.contains(q);
                    })
                    .collect(Collectors.toList());
        }

        return docs.stream().map(doc -> {
            Estudiante e = new Estudiante();
            e.setId(doc.getId());
            e.setNombre(String.valueOf(doc.get("nombre")));
            e.setApellido(String.valueOf(doc.get("apellido")));
            e.setTelefono(String.valueOf(doc.get("telefono")));
            Object edad = doc.get("edad");
            e.setEdad(edad instanceof Long ? (Long) edad : Long.parseLong(String.valueOf(edad)));
            e.setCorreo(String.valueOf(doc.get("correo")));
            e.setDireccion(String.valueOf(doc.get("direccion")));
            e.setUniversidad(String.valueOf(doc.get("universidad")));
            Object semestre = doc.get("semestre");
            e.setSemestre(semestre instanceof Long ? (Long) semestre : Long.parseLong(String.valueOf(semestre)));
            e.setJornada(String.valueOf(doc.get("jornada")));
            e.setSexo(String.valueOf(doc.get("sexo")));
            return e;
        }).collect(Collectors.toList());
    }

    /**
     * DELETE - Elimina un estudiante de la colección, identificado por su ID de documento.
     *
     * @param idDocumento ID del documento a eliminar
     */
    public void eliminarEstudiante(String idDocumento) throws ExecutionException, InterruptedException {
        DocumentReference docRef = db.collection(NOMBRE_COLECCION).document(idDocumento);
        ApiFuture<WriteResult> future = docRef.delete();
        future.get(); // Espera la confirmación de la operación
    }

    /**
     * Convierte un objeto Estudiante en un Map<String, Object>, formato
     * requerido por el SDK de Firestore para guardar documentos.
     */
    private Map<String, Object> convertirAMapa(Estudiante e) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", e.getNombre());
        datos.put("apellido", e.getApellido());
        datos.put("telefono", e.getTelefono());
        datos.put("edad", e.getEdad());
        datos.put("correo", e.getCorreo());
        datos.put("direccion", e.getDireccion());
        datos.put("universidad", e.getUniversidad());
        datos.put("semestre", e.getSemestre());
        datos.put("jornada", e.getJornada());
        datos.put("sexo", e.getSexo());
        return datos;
    }
}
