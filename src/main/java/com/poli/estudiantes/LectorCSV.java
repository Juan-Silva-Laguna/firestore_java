package com.poli.estudiantes;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase encargada de leer el archivo CSV de estudiantes y convertir
 * cada línea en un objeto Estudiante.
 *
 * Formato esperado del CSV (con encabezado):
 * nombre,apellido,telefono,edad,correo,direccion,universidad,semestre,jornada,sexo
 */
public class LectorCSV {

    /**
     * Lee el archivo CSV indicado y retorna una lista de objetos Estudiante.
     *
     * @param rutaArchivo ruta del archivo CSV a leer
     * @return lista de estudiantes leídos del archivo
     * @throws IOException si ocurre un error al leer el archivo
     */
    public static List<Estudiante> leerEstudiantes(String rutaArchivo) throws IOException {
        List<Estudiante> estudiantes = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            boolean primeraLinea = true;
            int numeroLinea = 0;

            while ((linea = br.readLine()) != null) {
                numeroLinea++;

                // La primera línea es el encabezado, se omite
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }

                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] campos = linea.split(",");

                if (campos.length != 10) {
                    System.out.println("Advertencia: la línea " + numeroLinea +
                            " no tiene 10 campos y será omitida -> " + linea);
                    continue;
                }

                try {
                    Estudiante e = new Estudiante(
                            campos[0].trim(),                     // nombre
                            campos[1].trim(),                     // apellido
                            campos[2].trim(),                     // telefono
                            Long.parseLong(campos[3].trim()),     // edad
                            campos[4].trim(),                     // correo
                            campos[5].trim(),                     // direccion
                            campos[6].trim(),                     // universidad
                            Long.parseLong(campos[7].trim()),     // semestre
                            campos[8].trim(),                     // jornada
                            campos[9].trim()                      // sexo
                    );
                    estudiantes.add(e);
                } catch (NumberFormatException ex) {
                    System.out.println("Advertencia: error de formato numérico en la línea " +
                            numeroLinea + " y será omitida -> " + linea);
                }
            }
        }

        return estudiantes;
    }
}
