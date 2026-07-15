# Frontend

A dependency-free browser interface for the Spring Boot user API.

1. Start the backend with `./mvnw spring-boot:run`.
2. Open `frontend/index.html` in a browser, or serve this folder with any static file server.

The frontend calls these backend endpoints:

- `GET /api/v1/getusers`
- `POST /api/v1/adduser`
- `PUT /api/v1/updateuser`
- `DELETE /api/v1/deleteuser`
