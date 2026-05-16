# Microservicio de Pedidos (ms-pedidos)

Este microservicio se encarga de la gestión de pedidos de productos. Fue desarrollado con Spring Boot y se conecta a una base de datos PostgreSQL.

## Características Principales
- CRUD completo de Pedidos.
- Cálculo automático del monto total (`cantidad * precioUnitario`).
- Actualización de estado mediante un endpoint `PATCH` (PENDIENTE, COMPLETADO, CANCELADO).

## Tecnologías Utilizadas
- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- Lombok
- Docker

## Requisitos Previos
- JDK 17
- Maven
- Base de datos PostgreSQL (local o en la nube como Neon).

## Instrucciones de Uso

1. Descarga o clona el código fuente.
2. Configura las variables de entorno para la conexión a tu base de datos:
   - `DB_URL`: La URL JDBC (ej. `jdbc:postgresql://<host>/<database>`).
   - `DB_USERNAME`: Usuario de BD.
   - `DB_PASSWORD`: Contraseña de BD.

   *(Si no se configuran, el sistema intentará conectarse a `jdbc:postgresql://localhost:5432/pedidos_db` en tu máquina local).*

3. Ejecuta la compilación con Maven:
   ```bash
   mvn clean package -DskipTests
   ```

4. Levanta el proyecto:
   ```bash
   java -jar target/ms-pedidos-0.0.1-SNAPSHOT.jar
   ```

La aplicación arrancará por defecto en el puerto `8081`.

## Docker

Si prefieres ejecutar el microservicio en un contenedor Docker, puedes crear la imagen así:

```bash
docker build -t ms-pedidos .
docker run -p 8081:8081 -e DB_URL="jdbc:postgresql://..." -e DB_USERNAME="tu_usuario" -e DB_PASSWORD="tu_password" ms-pedidos
```

## Endpoints

- `GET /api/pedidos`: Lista todos los pedidos.
- `GET /api/pedidos/{id}`: Obtiene un pedido por su ID.
- `POST /api/pedidos`: Crea un pedido (el estado por defecto es PENDIENTE y el total se calcula automáticamente).
- `PUT /api/pedidos/{id}`: Actualiza todos los datos de un pedido.
- `PATCH /api/pedidos/{id}/estado`: Cambia el estado del pedido.
  - Body de ejemplo: `{ "estado": "COMPLETADO" }`
- `DELETE /api/pedidos/{id}`: Elimina un pedido.
