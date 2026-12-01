# Guía de estudio para la defensa individual (Parcial 5)

La defensa es **individual, 15 minutos, sin IA**. Cada integrante debe poder explicar y modificar TODO el proyecto, no solo su parte. Practiquen ejecutando todo desde cero en el PC del laboratorio.

## Antes de entrar
- JDK 17, Android Studio y el emulador funcionando; abrir el proyecto con JDK 17 (Settings → Build Tools → Gradle).
- Probar `gradlew bootRun` en `ms-catalogo` y `ms-solicitudes` y tener la app compilada.
- Tener a mano: el APK firmado, la llave `.jks`, GitHub (commits propios y ramas) y Trello (tarjetas propias).

## Los 9 pasos de la pauta y qué decir
1. **Inicio y entorno** – Mostrar la app en el emulador y los dos microservicios corriendo. Explicar: la app usa `10.0.2.2` porque el emulador ve el PC con esa dirección; `network_security_config.xml` permite http solo hacia ahí.
2. **Arquitectura** – MVVM: UI (Compose) observa `StateFlow` del ViewModel; el ViewModel usa el repositorio; el repositorio decide si habla con Retrofit o Room. Microservicios: controller (recibe HTTP) → service (reglas) → repository (JPA/H2) → entity.
3. **Microservicios** – `ms-catalogo` (productos y campañas) y `ms-solicitudes` (cotizaciones y estados). Justificar la separación: el catálogo cambia poco y se lee mucho; las solicitudes tienen otro ciclo de vida y estados. Mostrar en vivo crear un producto desde la app y verlo en `http://localhost:8081/api/productos` y en `/h2-console`.
4. **API externa** – `ClimaApi` (interfaz Retrofit) → `ClimaRepository` → `ClimaViewModel` → tarjeta en la pantalla de ferias. **Diferencia**: la API externa es de terceros (no controlamos datos ni disponibilidad, solo lectura, https); el microservicio es nuestro (controlamos entidades, base de datos y endpoints, hacemos CRUD, http local).
5. **Persistencia remota** – Flujo: botón guardar → `ComercioViewModel.guardarProducto` → `ComercioRepository.guardarProducto` → `CatalogoApi.crearProducto` (POST) → servicio → H2 → respuesta con id → se guarda en Room → la lista se actualiza. Si el servidor falla no se guarda nada local y se avisa.
6. **Pruebas unitarias** – Ejecutar `gradlew testDebugUnitTest` en vivo. Qué se prueba: lógica de repositorios, ViewModels y validaciones. Qué se simula (mock con MockK): el DAO de Room y las APIs de Retrofit, para no depender de servidores ni base de datos. Para qué sirven: detectan errores al cambiar código, aseguran que los errores de red se manejan y que no se guarda basura.
7. **APK firmado** – `signingConfigs` en `app/build.gradle.kts` lee `keystore.properties`; la llave se creó con `keytool -genkeypair`; se genera con `gradlew assembleRelease` (o Build → Generate Signed Bundle/APK); se verifica con `apksigner verify`.
8. **Colaboración** – Mostrar SUS commits y ramas y SUS tarjetas de Trello. Solo contar lo que realmente hizo.
9. **Modificación en vivo** – Ver abajo.

## Ejercicios de práctica (modificación en vivo)
- **Nuevo endpoint**: en `ms-catalogo` agregar `GET /api/productos/categoria/{categoria}` → método en `ProductoRepository` (`List<Producto> findByCategoria(String categoria)`), método en `ProductoService`, método en `ProductoController`. Probar en el navegador.
- **Nuevo campo**: agregar `stock` a `Producto` (entidad Java, DTO Kotlin `ProductoDto`, entidad Room `ProductoEntity` → ojo: cambia el esquema de Room y requiere migración o borrar datos de la app).
- **Nueva llamada en la app**: agregar a `CatalogoApi` un `@GET` nuevo y usarlo desde `ComercioRepository`.
- **Nueva prueba**: copiar una prueba de `ComercioRepositoryTest` y cambiar el caso (por ejemplo, que eliminar un producto inexistente lance error).
- **Cambiar el estado permitido**: agregar `"Cancelado"` al `Set` `ESTADOS` en `SolicitudService` y a los chips de `CotizacionScreens`.
- **Cambiar la API externa**: agregar `relative_humidity_2m` a `current` y mostrar la humedad.

## Preguntas típicas
- ¿Por qué `suspend`? Porque la llamada de red/BD no debe bloquear la interfaz; corre en una corrutina.
- ¿Qué hace `viewModelScope`? Lanza corrutinas que se cancelan solas cuando el ViewModel muere.
- ¿Qué hace Gson? Convierte JSON ↔ objetos Kotlin (los DTO).
- ¿Qué es un DTO? Clase que representa los datos tal como viajan por la red, separada de la entidad de Room.
- ¿Qué hace `@Valid`? Activa las validaciones (`@NotBlank`, `@Min`) del cuerpo recibido; si fallan, responde 400.
- ¿Qué hace `ddl-auto=update`? Hibernate crea o ajusta las tablas H2 según las entidades.
- ¿Por qué Room si ya hay servidor? Para mostrar datos sin conexión y para favoritos/usuarios locales.
