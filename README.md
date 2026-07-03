# 🎓 Student Project Assignment (Monorepo)

> Sistema web completo para la gestión y asignación automática de proyectos a estudiantes, basado en rendimiento académico y preferencias de proyectos.

Este repositorio contiene tanto el **Frontend** (Angular 21) como el **Backend** (Spring Boot 3) en una estructura de monorepo.

---

## 📂 Estructura del Repositorio

*   **[`/frontend`](./frontend)**: Cliente de SPA interactivo desarrollado con Angular 21, Hydration SSR, y estilos premium (Dark Glassmorphism).
*   **[`/backend`](./backend)**: API REST backend desarrollada en Java con Spring Boot, encargada de la lógica de negocio, persistencia, y el algoritmo de asignación.

---

## 🚀 Cómo Iniciar el Proyecto

### 1. Requisitos Previos

Asegúrate de tener instalado:
*   **Java JDK** 17 o superior
*   **Node.js** v20 o superior
*   **pnpm** (Gestor de paquetes para el frontend)
*   **Maven** (Opcional, viene empaquetado con `mvnw` en el backend)

---

### 2. Levantar el Backend (Spring Boot)

El backend expone la API REST en el puerto `9090` de manera predeterminada.

1.  Navega a la carpeta del backend:
    ```bash
    cd backend
    ```
2.  Arranca la aplicación de Spring Boot:
    *   **En Windows (CMD / PowerShell):**
        ```bash
        ./mvnw.cmd spring-boot:run
        ```
    *   **En macOS / Linux:**
        ```bash
        ./mvnw spring-boot:run
        ```

El backend estará disponible en `http://localhost:9090`.

---

### 3. Levantar el Frontend (Angular)

El frontend se comunica con el puerto `9090` del backend y corre en el puerto `4200` en desarrollo.

1.  Navega a la carpeta del frontend:
    ```bash
    cd frontend
    ```
2.  Instala las dependencias necesarias:
    ```bash
    pnpm install
    ```
3.  Inicia el servidor de desarrollo (con soporte SSR e hidratación activa):
    ```bash
    pnpm start
    ```

El frontend estará listo en `http://localhost:4200`.

---

## 🛡️ Características Principales

1.  **Algoritmo de Asignación**: Lógica en el backend que empareja a los estudiantes con sus proyectos preferidos ordenándolos por su promedio académico.
2.  **Interfaz Premium**: Rediseño moderno con tema oscuro, glassmorphism, badges dinámicos y animaciones de entrada.
3.  **Robusto frente a SSR**: Prevención de errores de hidratación (`NG0100`) y desactivación de caché de transferencia para llamadas API dinámicas mediante interceptores.
4.  **Enrutamiento SPA**: Enrutamiento dinámico reactivo en Angular que carga y actualiza componentes al instante sin necesidad de recargar la página manualmente.
