# Devsu - Prueba Técnica 
## Descripción
Solución de microservicios con Java 17 + Spring Boot 3.5.12.
Arquitectura de dos microservicios con comunicación asíncrona via RabbitMQ.

## Tecnologías
- Java 17
- Spring Boot 3.5.12
- Spring Data JPA
- PostgreSQL 15
- RabbitMQ 3
- Docker + Docker Compose
- Maven

## Arquitectura
- **ms-clientes** (puerto 8080): gestiona Persona y Cliente
- **ms-cuentas** (puerto 8081): gestiona Cuenta, Movimiento y Reportes
- **RabbitMQ**: comunicación asíncrona entre microservicios
- **PostgreSQL**: base de datos independiente por microservicio

## Requisitos previos
- Docker Desktop instalado y corriendo
- Java 17 (desarrollo local)

## Levantar con Docker Compose
```bash
docker-compose up --build
```

Esperar hasta ver en los logs:
```
msclientes | Started MsclientesApplication
mscuentas  | Started MscuentasApplication
```

## Endpoints disponibles

### ms-clientes (http://localhost:8080)
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST   | /clientes | Crear cliente |
| GET    | /clientes | Listar clientes |
| GET    | /clientes/{clienteId} | Buscar cliente |
| PUT    | /clientes/{clienteId} | Actualizar cliente |
| PATCH  | /clientes/{clienteId} | Actualizar parcial |
| DELETE | /clientes/{clienteId} | Eliminar cliente |

### ms-cuentas (http://localhost:8081)
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST   | /cuentas | Crear cuenta |
| GET    | /cuentas | Listar cuentas |
| GET    | /cuentas/{numeroCuenta} | Buscar cuenta |
| PUT    | /cuentas/{numeroCuenta} | Actualizar cuenta |
| PATCH  | /cuentas/{numeroCuenta} | Actualizar parcial |
| DELETE | /cuentas/{numeroCuenta} | Eliminar cuenta |
| POST   | /movimientos | Registrar movimiento |
| GET    | /movimientos | Listar movimientos |
| GET    | /movimientos/{id} | Buscar movimiento |
| GET    | /reportes?fechaInicio=&fechaFin=&clienteId= | Reporte estado de cuenta |

## Ejecutar tests
```bash
# ms-clientes
cd msclientes
mvn test

# ms-cuentas
cd mscuentas
mvn test
```

## Importar colección Postman
Importar el archivo `Devsu-API-Collection.json` en Postman.
```

---

## Estructura final del proyecto

Tu carpeta `devsu-test` debe verse así:
```
devsu-test/
├── msclientes/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── mscuentas/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── docker-compose.yml
├── BaseDatos.sql
├── Devsu-API-Collection.json
└── README.md