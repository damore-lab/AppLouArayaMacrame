# Microservicios de Lou Araya Macramé

| Microservicio | Puerto | Entidades | Base de datos |
|---|---|---|---|
| `ms-usuarios` | 8083 | Usuario y rol | H2 en archivo `./data/usuarios-db` |
| eureka-server | 8761 | Registro de instancias | En memoria |
| `ms-catalogo` | 8081 | Producto, Campaña | H2 en archivo `./data/catalogo-db` |
| `ms-solicitudes` | 8082 | Solicitud | H2 en archivo `./data/solicitudes-db` |

Cada uno es un proyecto Gradle independiente (Spring Boot 3.3, código compatible con Java 17). Para ejecutar Gradle 8.13, usa un JDK 17 o 21.
El catálogo se carga solo con 5 productos de demostración la primera vez que se enciende.

## Iniciar con Docker Compose

Desde la raíz del proyecto, con Docker Desktop en modo Linux:

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
# Completa .env antes de levantar los servicios.
docker compose up --build -d --wait
docker compose ps
```

Usa entre 8 y 256 caracteres para `USUARIOS_DEMO_PASSWORD` y al menos 6 para `USUARIOS_KEYSTORE_PASSWORD`. Usuarios genera el almacén JWT al arrancar por primera vez y lo conserva en su volumen. Mantén la contraseña del almacén mientras uses ese volumen. Las tres cuentas del perfil demo se crean en la base nueva con la contraseña de demo inicial.

Eureka queda en http://127.0.0.1:8761. Las APIs se publican en los puertos 8081 a 8083. Compose conserva las bases H2, las fotos y la clave en tres volúmenes. Para iniciar desde un emulador, se mantienen las URLs de Android que apuntan a `10.0.2.2`. El valor de `LOU_BIND_IP` controla la interfaz en la que Docker publica esos puertos.

Para comprobar las APIs y el registro en Eureka desde Windows, ejecuta desde la raíz:

```powershell
$claveDemo = Read-Host 'Contraseña demo que configuraste en .env' -MaskInput
$datos = @{ correo = 'ana@lou.demo'; contrasena = $claveDemo } | ConvertTo-Json
$sesion = Invoke-RestMethod 'http://127.0.0.1:8083/api/auth/login' -Method Post -ContentType 'application/json' -Body $datos
.\microservicios\verificar-eureka.ps1 -Registro http://127.0.0.1:8761/eureka -HostPublicado 127.0.0.1 -TokenCliente $sesion.token
```

Para detener los contenedores y conservar los datos, ejecuta `docker compose down`.

## Iniciar en Windows (PowerShell)

Abre cuatro terminales en la carpeta `microservicios`. En cada una configura `JAVA_HOME` con la carpeta raíz del JDK, **sin `bin` al final**. Ajusta la ruta si tu instalación es distinta. Esta configuración se aplica solo a la terminal actual.

Primero inicia Eureka en una terminal desde la carpeta `microservicios` con JDK 17 o 21:

```powershell
cd .\eureka-server
.\gradlew.bat bootRun
```

Abre el panel en http://localhost:8761. Después de iniciar los tres servicios de negocio, ejecuta `.\verificar-eureka.ps1` desde otra consola en la carpeta `microservicios`. La comprobación espera el registro, verifica el puerto y consulta una API de cada instancia. Puedes repetirla después de reiniciar un cliente. Para usar otro servidor de registro, configura la variable de entorno `EUREKA_URL` en los clientes.

Terminal de catálogo:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd .\ms-catalogo
.\gradlew.bat bootRun
```

Terminal de solicitudes:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd .\ms-solicitudes
.\gradlew.bat bootRun
```

Para la cuarta terminal, sigue la [configuración e inicio de usuarios](ms-usuarios/README.md) para preparar la clave y arrancar el perfil demo.

Mantén las cuatro terminales abiertas; usa `Ctrl+C` para detener cada servicio.

Si aparece `Unsupported class file major version 71`, estás usando Java 27 con Gradle 8.13. Selecciona el JDK 17 o 21 como se indica arriba. Puedes comprobar el JDK que usa Gradle con `.\gradlew.bat --version` dentro de cada microservicio. La compatibilidad del código declarada en `build.gradle` no cambia el Java que ejecuta Gradle.

## Permisos y datos de demostración

Catálogo y solicitudes consultan la clave pública de usuarios. Si usuarios se ejecuta en otro equipo, define `USUARIOS_JWKS_URL` en ambos servicios. Productos y campañas activas tienen lectura pública. Las escrituras del catálogo y el listado completo `GET /api/campanas/admin` requieren rol ADMIN.

Solicitudes admite `POST /api/solicitudes` para clientes y asigna el propietario a partir de la sesión. `GET /api/solicitudes/mias` devuelve las propias. El titular y la administradora pueden leer el detalle; listar todas, cambiar el estado y borrar requieren ADMIN. Usa la cabecera `Authorization: Bearer <token>`.

Con los tres servicios iniciados y el perfil demo de usuarios, desde la carpeta `microservicios`:

```powershell
$env:USUARIOS_DEMO_PASSWORD = Read-Host 'Contraseña del perfil demo' -MaskInput
.\preparar-cotizaciones-demo.ps1
$datos = @{ correo = 'ana@lou.demo'; contrasena = $env:USUARIOS_DEMO_PASSWORD } | ConvertTo-Json
$sesion = Invoke-RestMethod 'http://localhost:8083/api/auth/login' -Method Post -ContentType 'application/json' -Body $datos
.\verificar-eureka.ps1 -TokenCliente $sesion.token
```

La semilla consulta las solicitudes existentes antes de crear una por cliente. Ejecutarla de nuevo en la misma demo conserva las existentes. La verificación de Eureka solo realiza lecturas.

## Fotografías de productos

El alta del producto devuelve su ID. La administradora puede subir un JPEG con `PUT /api/productos/{id}/imagen` y el campo multipart `archivo`. El límite es 5 MiB y 4096 píxeles por lado. `imagenUri` se devuelve en el producto como ruta versionada de descarga pública.

Las fotos se guardan en `./data/imagenes` dentro de `ms-catalogo`. Define `CATALOGO_IMAGENES_DIR` para usar otro directorio persistente. H2 guarda la referencia a cada archivo. Una foto anterior se elimina cuando se confirma el reemplazo o el borrado del producto.
