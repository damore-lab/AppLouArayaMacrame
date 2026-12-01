# Microservicios de Lou Araya Macramé

| Microservicio | Puerto | Entidades | Base de datos |
|---|---|---|---|
| `ms-catalogo` | 8081 | Producto, Campaña | H2 en archivo `./data/catalogo-db` |
| `ms-solicitudes` | 8082 | Solicitud | H2 en archivo `./data/solicitudes-db` |

Cada uno es un proyecto Gradle independiente (Spring Boot 3.3, Java 17). Ejecutar con `gradlew bootRun` dentro de su carpeta.
El catálogo se carga solo con 5 productos de demostración la primera vez que se enciende.

Ejemplos rápidos (PowerShell o terminal con curl):

```
curl http://localhost:8081/api/productos
curl -X POST http://localhost:8081/api/productos -H "Content-Type: application/json" -d "{\"nombre\":\"Tapiz\",\"descripcion\":\"Prueba\",\"categoria\":\"Interiores\",\"material\":\"Algodón\",\"dimensiones\":\"90 x 70 cm\",\"precio\":50000}"
curl -X PATCH http://localhost:8082/api/solicitudes/1/estado -H "Content-Type: application/json" -d "{\"estado\":\"Confirmado\"}"
```
