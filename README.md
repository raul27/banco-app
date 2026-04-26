# Banco API + Frontend

## Tecnologías
- Java Spring Boot
- PostgreSQL
- Angular
- Docker

## Solucion completa con Docker:

- `db`: PostgreSQL con carga inicial desde `BaseDatos.sql`
- `api`: backend Spring Boot
- `frontend`: aplicacion Angular servida con `nginx`

## Despliegue rapido

Desde la raiz del proyecto ejecuta:

```bash
docker compose up --build
```

## URLs

Cuando termine el despliegue:

- Frontend: `http://localhost`
- Backend: `http://localhost:8080`
- Base de datos PostgreSQL: `localhost:5432`

## Coleccion de Postman

Se creo el archivo JSON de Postman `postman/Banco API.postman_collection.json` para que pueda importarse en Postman y validar los endpoints creados en el backend.

## Como detenerlo

```bash
docker compose down
```

Si se require eliminar el volumen de PostgreSQL:

```bash
docker compose down -v
```

## Notas

- El frontend en Docker consume la API por medio de `nginx` usando `/api`, asi que no requiere configurar CORS adicional para ese flujo.
- La base de datos se inicializa automaticamente con `BaseDatos.sql` la primera vez que se crea el volumen.
