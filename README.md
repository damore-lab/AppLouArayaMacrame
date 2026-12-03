# Lou Araya Macramé

Aplicación móvil Android (Kotlin + Jetpack Compose) para un emprendimiento de macramé: catálogo, favoritos, cotizaciones, campañas, mapa de ferias y lector QR. Para la **Evaluación Parcial 4 (DSY1105)** se conectó a **tres microservicios propios en Spring Boot** y a una **API externa** (clima) mediante Retrofit.

La app utiliza el registro y el login de `ms-usuarios` (puerto 8083). Las operaciones de comercio usan el token de la sesión. Para iniciar los servicios y crear las cuentas demo, consulta [Microservicios](microservicios/README.md).

## 1. Nombre del proyecto

**Lou Araya Macramé** – app móvil + microservicios `ms-usuarios`, `ms-catalogo` y `ms-solicitudes`.

## 2. Integrantes

| Integrante | Rol / partes desarrolladas |
|---|---|
| Ignacio Alvarez | Pruebas y desarrollo de correcciones de errores. |
| Daniel More | Desarrollo de la estructura y del frontend. |
| Roberto Varela | Desarrollo del backend. |

## 3. Funcionalidades

**Cliente**
- Registro e inicio de sesión con validaciones (verificación de contraseña en el servidor).
- Catálogo con búsqueda y filtros, detalle de producto y favoritos por usuario.
- Solicitud de cotización e historial de solicitudes con su estado.
- Novedades/campañas publicadas por la administradora.
- Mapa de ferias dentro de la app (OpenStreetMap) con **clima actual del lugar** (API externa).
- Lector de códigos QR para abrir un producto.

**Administradora**
- CRUD completo de productos (crear, editar, eliminar, disponibilidad, foto).
- Revisión de todas las solicitudes y cambio de estado (Pendiente → Confirmado → Entregado).
- Crear y editar campañas.

**Integración (Parcial 4)**
- Productos, campañas y solicitudes se guardan en los microservicios (base de datos H2 en archivo).
- Room funciona como copia local: si no hay conexión se siguen viendo los últimos datos y la app avisa.
- Los favoritos se guardan por cuenta en Room. El backend asigna la identidad global; el teléfono guarda la sesión cifrada.

## 4. Endpoints utilizados

### Microservicio `ms-catalogo` – `http://localhost:8081` (desde el emulador: `http://10.0.2.2:8081`)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/productos` | Lista de productos |
| GET | `/api/productos/{id}` | Un producto |
| POST | `/api/productos` | Crear producto (201) |
| PUT | `/api/productos/{id}` | Editar producto |
| DELETE | `/api/productos/{id}` | Eliminar producto (204) |
| PUT | `/api/productos/{id}/imagen` | Subir o reemplazar un JPEG con la sesión de administradora |
| GET | `/api/productos/{id}/imagen` | Descargar la foto del producto |
| GET / POST | `/api/campanas` | Listar activas / crear campaña como ADMIN |
| GET / PUT / DELETE | `/api/campanas/{id}` | Ver / editar / eliminar campaña |

### Microservicio `ms-solicitudes` – `http://localhost:8082` (desde el emulador: `http://10.0.2.2:8082`)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/solicitudes` | Todas las solicitudes (administradora) |
| GET | `/api/solicitudes/mias` | Solicitudes de la cuenta autenticada |
| GET | `/api/solicitudes/{id}` | Una solicitud |
| POST | `/api/solicitudes` | Crear cotización (queda en estado `Pendiente`) |
| PATCH | `/api/solicitudes/{id}/estado` | Cambiar estado (`Pendiente`, `Confirmado`, `Entregado`) |
| DELETE | `/api/solicitudes/{id}` | Eliminar solicitud |

Errores: `400` con el detalle por campo si los datos no son válidos, `404` si el registro no existe.

### API externa – Open-Meteo (gratuita, sin clave)

`GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lng}&current=temperature_2m,weather_code,wind_speed_10m&timezone=auto`

Se consume con Retrofit (`ClimaApi`) y se muestra en la pantalla **Ferias y showrooms**. No se mezcla con los datos propios.

## 5. Pasos para ejecutar

**Requisitos:** JDK 17, Android Studio con SDK 36, emulador API 26+ (probado en "Medium Phone").

1. Iniciar Eureka, catálogo, solicitudes y usuarios con [Docker Compose](microservicios/README.md#iniciar-con-docker-compose) o con las instrucciones de arranque manual del backend.
2. **Abrir la app** (carpeta raíz) en Android Studio, esperar el Sync de Gradle (JDK 17) y ejecutar el módulo `app` en el emulador.
3. En el perfil demo, iniciar sesión como `admin@lou.demo`, `ana@lou.demo` o `pedro@lou.demo` con la contraseña configurada en `USUARIOS_DEMO_PASSWORD`. También se puede registrar un cliente desde la app.
4. Con un **teléfono real**: cambiar `10.0.2.2` por la IP del PC en `network/RedModulo.kt` y en `res/xml/network_security_config.xml` (PC y teléfono en la misma red).

**Pruebas unitarias**
```
gradlew testDebugUnitTest          # pruebas de la app
gradlew jacocoTestReport           # cobertura: app/build/reports/jacoco/jacocoTestReport/html/index.html
cd microservicios/ms-catalogo   && gradlew test
cd microservicios/ms-solicitudes && gradlew test
```

**APK firmado (release)**
```
gradlew assembleRelease
```
Resultado: `app/build/outputs/apk/release/app-release.apk`. La firma se configura en `app/build.gradle.kts` (bloque `signingConfigs`) leyendo `keystore.properties`; la llave está en `keystore/louaraya-release.jks`.
Verificar la firma: `apksigner verify --print-certs app-release.apk` (herramienta en `Android/Sdk/build-tools/<versión>/`).

## 6. Captura del APK firmado y .jks

> Agregar las capturas reales en `docs/capturas/` y enlazarlas aquí (ver lista en `docs/PLAN_TRELLO_Y_GITHUB.md`).

- APK generado y verificación de firma: `.apk%20foto.png`
- Archivo `.jks` en el repositorio: `keystore/louaraya-release.jks` (alias `louaraya`)

![APK firmado](.signin%20app.png)


## 7. Trello
![trello](trello.png)



## Arquitectura

```
app (Android)                                   microservicios (Spring Boot, Java 17)
├─ ui/            pantallas Compose              ms-catalogo   :8081  controller → service → repository → H2
├─ navigation/    rutas                          ms-solicitudes :8082  controller → service → repository → H2
├─ viewmodel/     MVVM (StateFlow)
├─ repository/    ComercioRepository, ClimaRepository
├─ network/       Retrofit (APIs, DTOs, errores)
├─ data/          Room (copia local y favoritos por cuenta)
└─ validation/    reglas de formularios
```

Flujo de datos: pantalla → ViewModel → `ComercioRepository` → Retrofit → microservicio → H2; la respuesta se copia a Room y la pantalla se actualiza sola porque observa Room con `StateFlow`.

## Pruebas unitarias

JUnit 4 + MockK + kotlinx-coroutines-test. Se prueban `ComercioRepository`, `ClimaRepository`, `ComercioViewModel`, `ClimaViewModel`, `LoginViewModel`, `RegistroViewModel`, `PerfilViewModel`, validaciones y conversión DTO↔entidad; en los microservicios, servicios (Mockito) y controladores (MockMvc). La cobertura se mide con JaCoCo sobre la lógica (se excluyen la interfaz Compose, la navegación y el código generado por Room).

> Completar con el porcentaje real que entregue `jacocoTestReport` en su equipo: **___ %**.

## Notas

- Los lugares del mapa son espacios artesanales reales de referencia, no tiendas oficiales de Lou Araya Macramé.
- Las credenciales de administradora y la llave `.jks` se incluyen solo porque la evaluación lo exige; en un proyecto real no se publican.
