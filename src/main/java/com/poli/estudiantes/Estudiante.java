package com.poli.estudiantes;

/**
 * Clase modelo que representa un estudiante.
 * Cada instancia corresponde a un documento de la colección "estudiantes" en Firestore.
 */
public class Estudiante {

    // id del documento Firestore (no se persiste en el mapa, se asigna al leer)
    private String id;

    private String nombre;
    private String apellido;
    private String telefono;
    private long edad;
    private String correo;
    private String direccion;
    private String universidad;
    private long semestre;
    private String jornada;
    private String sexo;

    public Estudiante() {
        // Constructor vacío requerido por el SDK de Firestore para deserializar documentos
    }

    public Estudiante(String nombre, String apellido, String telefono, long edad, String correo,
                       String direccion, String universidad, long semestre, String jornada, String sexo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.edad = edad;
        this.correo = correo;
        this.direccion = direccion;
        this.universidad = universidad;
        this.semestre = semestre;
        this.jornada = jornada;
        this.sexo = sexo;
    }

    // Getters y setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public long getEdad() {
        return edad;
    }

    public void setEdad(long edad) {
        this.edad = edad;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getUniversidad() {
        return universidad;
    }

    public void setUniversidad(String universidad) {
        this.universidad = universidad;
    }

    public long getSemestre() {
        return semestre;
    }

    public void setSemestre(long semestre) {
        this.semestre = semestre;
    }

    public String getJornada() {
        return jornada;
    }

    public void setJornada(String jornada) {
        this.jornada = jornada;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    @Override
    public String toString() {
        return String.format(
            "Nombre: %s %s | Tel: %s | Edad: %d | Correo: %s | Dir: %s | Univ: %s | Semestre: %d | Jornada: %s | Sexo: %s",
            nombre, apellido, telefono, edad, correo, direccion, universidad, semestre, jornada, sexo
        );
    }
}
