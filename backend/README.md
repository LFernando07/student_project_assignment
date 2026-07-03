# ☕ Student Project Assignment — Backend API

> API REST desarrollada con Java 17 y Spring Boot 3 para la gestión y asignación de proyectos.

---

## 🛠️ Tecnologías y Librerías

*   **Java JDK**: 17
*   **Spring Boot**: 3.x / 4.x
*   **Spring Data JPA**: Abstracción de persistencia de datos.
*   **Hibernate**: Motor ORM principal.
*   **MySQL Connector**: Driver oficial de conexión a bases de datos MySQL.
*   **Spring Boot DevTools**: Recarga automática en desarrollo.
*   **Springdoc OpenAPI (Swagger)**: Documentación e interfaz de prueba interactiva de endpoints.

---

## 📖 Documentación Interactiva (Swagger UI)

Una vez que el backend esté en ejecución, puedes acceder a la interfaz interactiva de Swagger para probar los endpoints directamente desde tu navegador en la siguiente URL:

👉 **[http://localhost:9090/swagger-ui/index.html](http://localhost:9090/swagger-ui/index.html)**

---

## ⚙️ Configuración del Entorno (`application.properties`)

El archivo de configuración principal se encuentra en [`src/main/resources/application.properties`](file:///c:/Users/luisf/OneDrive/Documentos/VisualEstudios/Desarrollo_Web/Java/student-project-assignment/backend/src/main/resources/application.properties).

### Variables de Entorno soportadas:

| Propiedad | Variable de Entorno | Valor por Defecto | Descripción |
|---|---|---|---|
| `spring.datasource.url` | `MYSQL_HOST`, `MYSQL_PORT` | `localhost:3306/sockproject` | URL de la base de datos |
| `spring.datasource.username` | `MYSQL_USERNAME` | `root` | Usuario de base de datos |
| `spring.datasource.password` | `MYSQL_PASSWORD` | `root` | Contraseña de base de datos |
| `spring.jpa.hibernate.ddl-auto` | `MYSQL_STRATEGY` | `update` | Estrategia de sincronización Hibernate |
| `server.port` | `SERVER_PORT` | `9090` | Puerto del servidor de la API |
| `origins` | `SPRING_ORIGINS` | `*` | Orígenes CORS permitidos |

---

## 📡 Endpoints de la API REST

Todos los endpoints consumen y devuelven datos en formato **JSON**.

### 1. Endpoint de Proyectos (`/projects`)

| Método | Ruta | Cuerpo de Petición (Request Body) | Descripción |
|---|---|---|---|
| **GET** | `/projects/` | *Ninguno* | Lista todos los proyectos. |
| **GET** | `/projects/{id}` | *Ninguno* | Obtiene un proyecto específico por ID. |
| **POST** | `/projects/` | `{"name": "string"}` | Crea un nuevo proyecto. |
| **PUT** | `/projects/{id}` | `{"name": "string"}` | Actualiza el nombre del proyecto. |
| **DELETE** | `/projects/{id}` | *Ninguno* | Elimina el proyecto y limpia sus asignaciones. |

---

### 2. Endpoint de Estudiantes (`/students`)

| Método | Ruta | Cuerpo de Petición (Request Body) | Descripción |
|---|---|---|---|
| **GET** | `/students/` | *Ninguno* | Lista todos los estudiantes con sus promedios y proyectos. |
| **GET** | `/students/{id}` | *Ninguno* | Obtiene un estudiante específico por ID. |
| **POST** | `/students/` | `{"name": "string", "average": double}` | Registra un nuevo estudiante. |
| **PUT** | `/students/{id}` | `{"name": "string", "average": double}` | Actualiza datos del estudiante. |
| **DELETE** | `/students/{id}` | *Ninguno* | Elimina el estudiante de la base de datos. |

#### Sub-gestión de proyectos por Estudiante:

*   **GET** `/students/{studentId}/available-projects`  
    Retorna los proyectos que el estudiante aún **no** tiene asignados. Si ya alcanzó el límite máximo de proyectos, retorna una lista vacía.
*   **POST** `/students/{studentId}/projects/{projectId}`  
    Asigna un proyecto al estudiante (valida que no esté duplicado y que no supere el límite máximo de proyectos permitidos).
*   **DELETE** `/students/{studentId}/projects/{projectId}`  
    Desasigna un proyecto del estudiante.

---

### 3. Configuración del Límite de Proyectos

*   **GET** `/students/max-projects`  
    Retorna el número máximo de proyectos que se le pueden asignar a un estudiante (por defecto `3`).
*   **PUT** `/students/max-projects`  
    Actualiza dinámicamente en memoria el número máximo de proyectos (Cuerpo: `Integer`).

---

### 4. Algoritmo de Asignación Automática

*   **GET** `/students/assignment`  
    Ejecuta el emparejamiento automático y devuelve un mapa JSON de asignación definitiva `{"Nombre Estudiante": "Nombre Proyecto"}`.

#### 🧠 Reglas del Algoritmo:
1.  Ordena la lista de estudiantes de mayor a menor promedio de calificaciones (`average`).
2.  Itera sobre los estudiantes ordenados y comprueba sus proyectos elegidos en orden de prioridad.
3.  Asigna al estudiante el primer proyecto de su lista que aún no haya sido asignado a nadie más (un proyecto por estudiante).
4.  Si el proyecto ya está ocupado por un estudiante con mejor promedio, el algoritmo salta a su siguiente preferencia.
