# Refugio "Patitas Traviesas": Sistema de gestión de adopciones

Trabajo Práctico Integrador de **Programación Web III (2026)**.

**Autor:** Facundo Martinez Della Bella

Aplicación web para gestionar los animales de un refugio y sus solicitudes de adopción,
desarrollada con **Jakarta EE 10 + Jakarta MVC 2.1 (Eclipse Krazo)**, vistas **JSP + JSTL + EL**,
y persistencia en **MySQL** mediante **JDBC**.

**Demo visual:** [facundo-martinez.vercel.app/proyectos/refugio-patitas](https://facundo-martinez.vercel.app/proyectos/refugio-patitas/index.html)
(réplica estática con los datos de prueba; la aplicación real necesita GlassFish y MySQL, ver la sección 3).

**Portfolio:** [facundo-martinez.vercel.app](https://facundo-martinez.vercel.app)

![Recorrido por la aplicación: animales, solicitudes, validaciones y pruebas de seguridad](docs/demo-refugio-patitas.gif)

---

## 1. Tecnologías

| Capa | Tecnología |
|------|------------|
| Lenguaje | Java 17 |
| Framework web | Jakarta MVC 2.1 (implementación Eclipse Krazo 3.0.1) |
| Vistas | JSP + JSTL (`jakarta.tags.core`, `jakarta.tags.functions`) + EL |
| Base de datos | MySQL 8 / MariaDB 10.4+ (XAMPP), acceso con JDBC puro (`PreparedStatement`) |
| Servidor de aplicaciones | GlassFish 7.0.x (Jakarta EE 10) |
| Build | Maven 3.9 (genera `target/refugio.war`) |
| Interfaz | HTML + CSS propio (sin frameworks) |

---

## 2. Requisitos previos

| Programa | Versión | Descarga |
|----------|---------|----------|
| JDK | 17 | https://adoptium.net/temurin/releases/?version=17 |
| Maven | 3.9.x | https://maven.apache.org/download.cgi (archivo *Binary zip archive*) |
| MySQL | 8.x | https://dev.mysql.com/downloads/mysql/ (o XAMPP: https://www.apachefriends.org/es/download.html) |
| GlassFish | 7.0.x | https://glassfish.org/download (*Eclipse GlassFish 7.0.x, Jakarta EE Platform*) |
| Visual Studio Code | - | Extensión **Extension Pack for Java** (Microsoft) |

Variables de entorno en Windows (Panel de control → Sistema → Variables de entorno):

- `JAVA_HOME` = carpeta del JDK (ej. `C:\Program Files\Eclipse Adoptium\jdk-17...`)
- Agregar al `Path`: `%JAVA_HOME%\bin` y la carpeta `bin` de Maven (ej. `C:\maven\apache-maven-3.9.9\bin`)

Para verificar, en una terminal nueva:

```bash
java -version
mvn -version
```

---

## 3. Puesta en marcha

### Paso 1: Crear la base de datos

Con MySQL iniciado, ejecutar el script `sql/refugio.sql`. Crea la base `refugio_patitas`,
sus tres tablas (`especie`, `animal`, `solicitud`) y los datos de prueba.

- **Desde MySQL Workbench / phpMyAdmin:** abrir el archivo `sql/refugio.sql` y ejecutarlo completo.
- **Desde la terminal:**

```bash
mysql -u root -p < sql/refugio.sql
```

> ⚠️ El script borra y vuelve a crear la base `refugio_patitas`. Sirve también para
> volver los datos al estado inicial.

### Paso 2: Configurar la conexión

Editar `src/main/resources/db.properties` con el usuario y la contraseña de MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/refugio_patitas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Argentina/Buenos_Aires&characterEncoding=UTF-8
db.usuario=root
db.password=
```

En `db.password` va la contraseña de root que se eligió al instalar MySQL (con XAMPP queda vacía).

### Paso 3: Compilar

Desde la carpeta del proyecto (en VS Code: *Terminal → New Terminal*):

```bash
mvn clean package
```

Se genera el archivo `target/refugio.war`.

### Paso 4: Desplegar en GlassFish

1. Descomprimir GlassFish (ej. en `C:\glassfish7`).
2. Iniciar el servidor:

```bash
C:\glassfish7\bin\asadmin start-domain
```

3. Desplegar la aplicación:

```bash
C:\glassfish7\bin\asadmin deploy --force=true target\refugio.war
```

   *Alternativa:* entrar a la consola de administración http://localhost:4848 →
   **Applications → Deploy** → elegir `target/refugio.war`.

4. Abrir en el navegador: **http://localhost:8080/refugio/**

Para detener el servidor: `C:\glassfish7\bin\asadmin stop-domain`.

> Cada vez que se cambia el código: `mvn clean package` y volver a ejecutar el `deploy`.

---

## 4. Funcionalidades

### Gestión de animales (`/app/animales`)
- Alta, edición y baja de animales (nombre, especie, edad).
- Listado con especie y estado actual.
- Filtros por **especie** y por **estado** (disponible, en proceso de adopción, adoptado).
- **No se puede eliminar** un animal que tenga solicitudes de adopción registradas.
- Los animales nuevos ingresan como *Disponibles*. El estado no se edita a mano: lo
  actualiza automáticamente el circuito de solicitudes, para que nunca quede inconsistente.

### Gestión de solicitudes (`/app/solicitudes`)
- Registro de una solicitud eligiendo el animal y cargando nombre, apellido, documento,
  teléfono y observaciones del adoptante. Al registrarla, el animal pasa a *En proceso de adopción*.
- Sólo se pueden pedir animales **disponibles**: no se aceptan solicitudes para animales
  en proceso de adopción (con una solicitud pendiente) ni adoptados.
- Sobre una solicitud **pendiente** se puede:
  - **Aprobar**: la solicitud queda *Aprobada* y el animal *Adoptado*.
  - **Rechazar**: la solicitud queda *Rechazada* y el animal vuelve a *Disponible*.
  - **Eliminar**: se borra la solicitud y el animal vuelve a *Disponible*.
- Listado con filtros por **estado**, por **animal** y por **documento** del adoptante.
- **Historial de adopciones** (`/app/solicitudes/historial`) con animal, adoptante y fecha.

Cada cambio de estado de una solicitud y del animal se hace en **una única transacción JDBC**
(`commit`/`rollback`) y con la fila bloqueada (`SELECT ... FOR UPDATE`). Así, aunque dos
personas operen al mismo tiempo, un animal nunca puede "prometerse a dos familias".

---

## 5. Seguridad, validaciones y manejo de errores

| Aspecto | Cómo se resuelve |
|---------|------------------|
| **CSRF** | Protección CSRF de Jakarta MVC en modo `IMPLICIT` (`MvcApplication`): todo `POST` debe traer el token oculto `${mvc.csrf.token}`; si no, se responde 403. Además, la cookie de sesión es `HttpOnly` (no accesible desde JavaScript). |
| **XSS** | Todo dato ingresado por usuarios se muestra con `<c:out>` o `fn:escapeXml` (escape de HTML). Además, el filtro `SecurityHeadersFilter` envía una cabecera `Content-Security-Policy` que no permite JavaScript inline, junto con `X-Frame-Options`, `X-Content-Type-Options` y `Referrer-Policy`. |
| **Inyección SQL** | Todas las consultas usan `PreparedStatement` con parámetros. |
| **Validaciones** | Bean Validation (`@NotBlank`, `@Size`, `@Pattern`) en `AnimalForm` y `SolicitudForm`, con `@MvcBinding` + `BindingResult`: los errores se muestran junto a cada campo y se conservan los datos cargados. Los filtros y los IDs de la URL también se validan. |
| **Reglas de negocio** | Se validan en la capa de servicio (`NegocioException`) y se informan al usuario con mensajes claros. La base de datos tiene además claves foráneas `ON DELETE RESTRICT` y restricciones `CHECK`. |
| **Errores técnicos** | Los errores de base de datos (`DatosException`) se registran en el log del servidor y al usuario se le muestra un mensaje amigable. Páginas de error propias para 400/403/404/405/500, sin mostrar trazas. |
| **Mensajes** | Patrón Post/Redirect/Get con un bean `@RedirectScoped` (`Mensajes`) para mostrar el resultado de cada operación. |

---

## 6. Estructura del proyecto

```
refugio-patitas/
├── pom.xml
├── README.md
├── sql/
│   └── refugio.sql                  -> creación de tablas + datos de prueba
└── src/main/
    ├── java/ar/edu/refugio/
    │   ├── config/                  -> MvcApplication (Jakarta MVC + CSRF), SecurityHeadersFilter
    │   ├── controller/              -> HomeController, AnimalController, SolicitudController  (C)
    │   │   └── form/                -> AnimalForm, SolicitudForm (datos del formulario + validaciones)
    │   ├── model/                   -> Animal, Especie, Solicitud, EstadoAnimal, EstadoSolicitud  (M)
    │   ├── service/                 -> AnimalService, SolicitudService (reglas de negocio)
    │   ├── dao/                     -> AnimalDAO, EspecieDAO, SolicitudDAO (JDBC)
    │   ├── db/                      -> ConexionDB, Transaccion
    │   ├── exception/               -> NegocioException, DatosException
    │   └── web/                     -> Mensajes (@RedirectScoped), Errores (utilidades)
    ├── resources/
    │   └── db.properties            -> datos de conexión a MySQL
    └── webapp/
        ├── index.jsp                -> redirige a /app/
        ├── css/estilos.css
        ├── js/app.js                -> confirmación antes de eliminar/aprobar/rechazar
        └── WEB-INF/
            ├── web.xml, beans.xml
            └── views/               -> JSP  (V)
                ├── inicio.jsp, error.jsp
                ├── comun/           -> encabezado, pie y token CSRF reutilizables
                ├── animales/        -> lista.jsp, formulario.jsp
                └── solicitudes/     -> lista.jsp, formulario.jsp, historial.jsp
```

### Modelo de datos

```
especie (id PK, nombre UNIQUE)
   1
   │
   N
animal (id PK, nombre, especie_id FK, edad, estado)          estado: DISPONIBLE | EN_PROCESO | ADOPTADO
   1
   │
   N
solicitud (id PK, animal_id FK, nombre, apellido, documento, telefono,
           fecha_solicitud, fecha_resolucion, observaciones, estado)   estado: PENDIENTE | APROBADA | RECHAZADA
```

### Rutas principales

| Método | Ruta | Acción |
|--------|------|--------|
| GET | `/app/` | Inicio (resumen) |
| GET | `/app/animales?especie=&estado=` | Listado de animales con filtros |
| GET / POST | `/app/animales/nuevo` | Alta de animal |
| GET / POST | `/app/animales/{id}/editar` | Edición de animal |
| POST | `/app/animales/{id}/eliminar` | Baja de animal |
| GET | `/app/solicitudes?estado=&animal=&documento=` | Listado de solicitudes con filtros |
| GET / POST | `/app/solicitudes/nueva` | Nueva solicitud |
| POST | `/app/solicitudes/{id}/aprobar` | Aprobar solicitud pendiente |
| POST | `/app/solicitudes/{id}/rechazar` | Rechazar solicitud pendiente |
| POST | `/app/solicitudes/{id}/eliminar` | Eliminar solicitud pendiente |
| GET | `/app/solicitudes/historial` | Historial de adopciones |

---

## 7. Datos de prueba incluidos

- 5 especies (Perro, Gato, Conejo, Ave, Otro) y 12 animales en distintos estados.
- 6 solicitudes: 2 pendientes (Michi y Garfield, por eso figuran *en proceso*),
  2 aprobadas (Firulais y Piolín, que figuran *adoptados*) y 2 rechazadas.

Algunas pruebas rápidas:
1. Intentar eliminar a **Firulais**: no se permite porque tiene solicitudes.
2. Crear una solicitud: **Michi** y **Garfield** no aparecen porque ya están en proceso.
3. Aprobar la solicitud de **Garfield**: pasa a *Adoptado* y aparece en el historial.
4. Rechazar la de **Michi**: vuelve a *Disponible*.

---

## 8. Problemas frecuentes

| Problema | Solución |
|----------|----------|
| "No se pudo conectar con la base de datos" | Verificar que MySQL esté iniciado y que usuario y contraseña en `db.properties` sean correctos. Recompilar y volver a desplegar. |
| `Access denied for user 'root'` | Contraseña incorrecta en `db.properties`. |
| `Unknown database 'refugio_patitas'` | Falta ejecutar `sql/refugio.sql`. |
| Error 403 "Acceso denegado" al enviar un formulario | El token CSRF expiró (por ejemplo, porque se reinició el servidor). Recargar la página y reintentar. |
| El puerto 8080 está ocupado | Detener el otro programa que lo usa (por ejemplo, Tomcat o Apache de XAMPP) o cambiar el puerto de GlassFish. |
| `mvn` no se reconoce como comando | Falta agregar la carpeta `bin` de Maven al `Path` (y abrir una terminal nueva). |
