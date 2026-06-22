# EstudiantesPoliApp

Aplicación Java con interfaz gráfica (Swing) para gestionar la colección `estudiantes` en Google Firestore: carga masiva desde CSV, búsqueda, edición y eliminación de registros.

Proyecto desarrollado para la Actividad Sumativa de la Unidad 4 — Fundamentos de la Tecnología Cloud — Politécnico Grancolombiano.

---

## Requisitos previos

| Herramienta | Version minima | Verificar |
|---|---|---|
| Java JDK | 11 | `java -version` |
| Apache Maven | 3.6.0 | `mvn -version` |
| Proyecto Firebase | — | console.firebase.google.com |

### Instalar Java 11 (Amazon Corretto — recomendado)

Descarga desde: https://aws.amazon.com/corretto/

Después de instalar, verifica:
```cmd
java -version
```

### Instalar Apache Maven

1. Descarga desde: https://maven.apache.org/download.cgi
2. Extrae en una carpeta (ej: `C:\tools\maven`)
3. Agrega `C:\tools\maven\bin` al PATH del sistema:
   - Panel de Control → Sistema → Propiedades avanzadas → Variables de entorno → PATH
4. Abre una nueva terminal CMD y verifica: `mvn -version`

---

## Configuracion de credenciales Firebase

1. Ve a https://console.firebase.google.com y abre tu proyecto
2. Haz clic en el icono de engranaje → **Configuracion del proyecto**
3. Pestaña **Cuentas de servicio**
4. Clic en **Generar nueva clave privada** → se descarga un archivo JSON
5. Renombra el archivo a `credenciales.json`
6. Colócalo en la **raiz del proyecto** (mismo nivel que `pom.xml`)

```
EstudiantesPoliApp/
├── pom.xml
├── credenciales.json    <-- aqui
├── estudiantes.csv
└── src/
```

> Este archivo otorga acceso administrativo completo a la base de datos.
> No debe subirse a repositorios publicos (ya esta excluido en `.gitignore`).

---

## Estructura del proyecto

```
EstudiantesPoliApp/
├── pom.xml
├── estudiantes.csv
├── credenciales.json          (debes agregarlo tu, no viene incluido)
├── .gitignore
├── .vscode/
│   └── settings.json
└── src/main/java/com/poli/estudiantes/
    ├── Main.java               (punto de entrada, lanza la GUI)
    ├── AppGUI.java             (interfaz grafica Swing)
    ├── Estudiante.java         (modelo de datos)
    ├── LectorCSV.java          (lectura del archivo CSV)
    └── FirestoreManager.java   (conexion y operaciones CRUD con Firestore)
```

---

## Compilar el proyecto

```cmd
mvn clean package
```

Esto genera el archivo ejecutable `target/EstudiantesPoliApp.jar`.

Tiempo estimado: 30-60 segundos (la primera vez descarga dependencias).

Resultado esperado:
```
[INFO] BUILD SUCCESS
```

---

## Ejecutar la aplicacion

```cmd
java -jar target/EstudiantesPoliApp.jar
```

Ejecuta el comando desde la raiz del proyecto, donde estan `credenciales.json` y `estudiantes.csv`.

Se abrira una ventana con cuatro pestanas:

1. **Cargar CSV** — Importa estudiantes desde un archivo CSV a Firestore
2. **Buscar** — Consulta registros por nombre, apellido o correo
3. **Editar** — Modifica los datos de un registro seleccionado
4. **Eliminar** — Elimina un registro con confirmacion previa

---

## Flujo de uso recomendado

1. Ir a la pestana **Cargar CSV** y cargar `estudiantes.csv`
2. Ir a la pestana **Buscar** y hacer clic en **Mostrar todos**
3. Seleccionar una fila de la tabla (los datos se cargan en Editar y Eliminar)
4. Ir a **Editar** para modificar campos → clic en **Guardar cambios**
5. Ir a **Eliminar** para borrar el registro → clic en **Confirmar eliminacion**

---

## Formato del CSV

El archivo debe tener encabezado y 10 columnas en este orden exacto:

```
nombre,apellido,telefono,edad,correo,direccion,universidad,semestre,jornada,sexo
```

Se incluye `estudiantes.csv` de ejemplo con 10 registros.

---

## Solucion de problemas

### `illegal character: '\ufeff'` en Main.java

El archivo tiene un BOM (Byte Order Mark). Ejecuta en CMD desde la raiz del proyecto:

```cmd
powershell -Command "$f='src\main\java\com\poli\estudiantes\Main.java';$b=[IO.File]::ReadAllBytes($f);if($b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF){[IO.File]::WriteAllBytes($f,$b[3..($b.Length-1)]);Write-Host 'BOM eliminado'}"
```

### `ClassNotFoundException: com.poli.estudiantes.Main`

Vuelve a compilar desde la raiz del proyecto:

```cmd
mvn clean package -DskipTests
java -jar target/EstudiantesPoliApp.jar
```

### Error de conexion a Firestore

- Verifica que `credenciales.json` exista en la raiz del proyecto
- Verifica que el proyecto Firebase este activo
- Verifica conexion a internet

---

## Comandos utiles

```cmd
mvn clean                    # Limpia la carpeta target
mvn compile                  # Solo compila
mvn package -DskipTests      # Empaqueta sin ejecutar tests
jar tf target/EstudiantesPoliApp.jar | find "Main.class"   # Verifica el JAR
```

---

**Ultima actualizacion:** 2026-06-22


## Requisitos previos

- Java JDK 17 o superior instalado (`java -version`)
- Apache Maven instalado (`mvn -version`)
- Un proyecto de Firebase con Firestore habilitado (el mismo `EstudiantesPoli`
  de la Actividad 1, o uno nuevo)
- Un archivo de credenciales de cuenta de servicio (Service Account JSON)

## Cómo obtener el archivo de credenciales

1. Ir a https://console.firebase.google.com y abrir el proyecto.
2. Clic en el ícono de engranaje → **Configuración del proyecto**.
3. Pestaña **Cuentas de servicio**.
4. Clic en **Generar nueva clave privada**.
5. Se descarga un archivo `.json`. Renombrarlo a `credenciales.json`
   y colocarlo en la raíz del proyecto (mismo nivel que `pom.xml`).

> ⚠️ Este archivo otorga acceso administrativo completo a la base de datos.
> No debe subirse a repositorios públicos (ya está excluido en `.gitignore`).

## Estructura del proyecto

```
EstudiantesPoliApp/
├── pom.xml
├── estudiantes.csv
├── credenciales.json          (debes agregarlo tú, no viene incluido)
├── .gitignore
└── src/main/java/com/poli/estudiantes/
    ├── Main.java               (menú de consola)
    ├── Estudiante.java         (modelo de datos)
    ├── LectorCSV.java          (lectura del archivo CSV)
    └── FirestoreManager.java   (conexión y operaciones CRUD)
```

## Formato del CSV de entrada

El archivo debe tener encabezado y 10 columnas, en este orden exacto:

```
nombre,apellido,telefono,edad,correo,direccion,universidad,semestre,jornada,sexo
```

Se incluye un `estudiantes.csv` de ejemplo con los 10 registros usados
en la Actividad 1.

## Compilar el proyecto

```bash
mvn clean package
```

Esto genera el archivo ejecutable `target/EstudiantesPoliApp.jar`.

## Ejecutar la aplicación

```bash
java -jar target/EstudiantesPoliApp.jar
```

Asegúrate de ejecutar el comando desde la raíz del proyecto, donde están
`credenciales.json` y `estudiantes.csv`.

## Funcionalidades del menú

1. **Cargar estudiantes desde CSV hacia Firestore**: lee el archivo CSV y
   sube cada fila como un nuevo documento en la colección `estudiantes`.
2. **Buscar estudiante**: por ID de documento, por correo electrónico
   (exacto) o por nombre/apellido (búsqueda parcial).
3. **Editar estudiante**: localizado por ID, permite modificar cualquier
   campo dejando en blanco los que no se desean cambiar.
4. **Eliminar estudiante**: localizado por ID, con confirmación previa.
5. **Listar todos los estudiantes**: muestra todos los documentos de la
   colección.

## Notas técnicas

- Los campos `edad` y `semestre` se guardan como tipo numérico (`int64`
  en Firestore), igual que en la Actividad 1.
- El resto de los campos se guardan como `string`.
- Firestore asigna automáticamente el ID de cada documento (Auto-ID).
"# firestore_java" 
