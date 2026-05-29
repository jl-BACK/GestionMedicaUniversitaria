# Plataforma de Reservas de Consultorios Médicos Universitarios

Este proyecto es una solución integral para la gestión de citas médicas en entornos universitarios, permitiendo la administración eficiente de doctores, pacientes, consultorios y la programación de citas bajo estrictas reglas de negocio.

## Guía de Ejecución

### Requisitos Previos
- **Java 21** o superior.
- **Maven 3.8+**.
- **PostgreSQL 15+** o **Docker** (para bases de datos en contenedores).
- **Node.js 18+** y **npm** (para el frontend).

### Backend (Spring Boot)
1. **Configuración de DB**: Asegúrese de tener PostgreSQL corriendo. Por defecto busca `db_reservas` en `localhost:5432`ajustar esto en `src/main/resources/application.properties`.
2. **Ejecutar**:
   ```bash
   ./mvnw spring-boot:run
   ```
3. **Tests**: Para ejecutar las pruebas unitarias y de integración:
   ```bash
   ./mvnw test
   ```

### Frontend (React + Vite)
1. Navegar a la carpeta: `cd frontend`.
2. Instalar dependencias: `npm install`.
3. Ejecutar en modo desarrollo: `npm run dev`.

---

## Decisiones de Diseño

### Arquitectura
- **Clean Architecture / N-Layer**: Se utiliza una separación clara entre la capa de presentación (Controllers), lógica de negocio (Services), persistencia (Repositories) y transferencia de datos (DTOs).
- **Seguridad con JWT**: Implementación de Spring Security con Stateless Session y autenticación basada en tokens JWT.
- **Manejo de Errores**: Centralizado mediante `@RestControllerAdvice`, traduciendo excepciones técnicas en respuestas HTTP semánticas (404, 409, 422, etc.).

### Base de Datos
- **Modelo Relacional**: Diseñado en PostgreSQL para garantizar la integridad referencial.
- **Auditoría Básica**: Entidades incluyen campos de `created_at` y `updated_at`.
- **Enums**: Uso de tipos enumerados para estados (Status) y roles, garantizando consistencia.

---

## Reglas de Negocio

1. **Validación de Traslapes (Core)**:
   - **Doctor**: Un doctor no puede tener dos citas que se crucen en el tiempo.
   - **Consultorio**: Un consultorio no puede albergar dos citas simultáneas.
   - **Paciente**: Un paciente no puede estar en dos citas al mismo tiempo.
2. **Disponibilidad Laboral**: Las citas solo pueden agendarse dentro de los rangos de `DoctorSchedule` configurados para cada especialista.
3. **Gestión de Estados**:
   - Una cita inicia como `SCHEDULED`.
   - Puede pasar a `CONFIRMED`.
   - Solo citas programadas o confirmadas pueden ser `CANCELLED`.
   - Al finalizar, pasan a `COMPLETED` con observaciones.
4. **Integridad de Recursos**: Solo se pueden crear citas con recursos en estado `ACTIVE`.

---

## 🧪 Pruebas Manuales
Se incluye el archivo `postman_collection.json` en la raíz.
2. Ejecute el request **Auth > Login Admin** para obtener el token automáticamente.
3. El token se guarda en una variable de entorno de Postman y se usa en el resto de los requests.

**Credenciales por defecto:**
- **Usuario**: `admin`
- **Contraseña**: `admin123`
