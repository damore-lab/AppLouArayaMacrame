# Pendientes de las fases desarrolladas

## Fase 0 · Eureka

- [x] Ejecutar 25 pruebas de backend con Spring Boot 3.5.14 y Spring Cloud 2025.0.0 disponibles en caché. Pasaron las suites de Eureka (1), usuarios (2), catálogo (11) y solicitudes (11).
- [x] Ejecutar `microservicios/verificar-eureka.ps1` en vivo. Los tres clientes anunciaron estado UP y respondió cada API en su puerto. Catálogo y usuarios volvieron a registrarse tras reiniciar.
- [x] Ejecutar `microservicios/preparar-cotizaciones-demo.ps1` dos veces en el ensayo integrado. Quedó una cotización por cliente. Repetir con las versiones de entrega está cubierto por la verificación pendiente de fase 2.

## Fase 1 · Usuarios

- [x] Ejecutar `gradlew.bat test` en `microservicios/ms-usuarios` con las versiones declaradas (Spring Boot 3.3.5 y Spring Cloud 2023.0.3). Faltan dependencias en la caché offline. Las dos pruebas de integración pasaron por separado con Spring Boot 3.5.14, H2 en memoria y descubrimiento desactivado.
- [x] Comprobar ID y token vigente tras reiniciar usuarios con H2 en archivo y el mismo almacén JWT. Verificado por HTTP en el ensayo local con Spring Boot 3.5.14.
- [x] Confirmar mediante SQL que, tras reiniciar usuarios con el perfil demo y el mismo H2, siguen existiendo exactamente tres cuentas. Los IDs y tokens vigentes se conservaron en el ensayo con Spring Boot 3.5.14.


## Fase 2 · Permisos en las APIs

- [x] Verificar con tres servicios reales el flujo de login, alta de cotización, aislamiento por propietario, cambio de estado por la administradora y acceso a campañas administrativas. Ensayo con Spring Boot 3.5.14, H2 y descubrimiento desactivado.
- [ ] Repetir las suites y el recorrido HTTP con Gradle, Spring Boot 3.3.5 y Spring Cloud 2023.0.3. Los cuatro módulos se detuvieron antes de compilar porque el proceso Gradle recibió `Permission denied: getsockopt` al resolver sus dependencias.
- [ ] Confirmar la edición de un producto tras reiniciar con H2 en archivo en el entorno de entrega. El CRUD funcionó antes de reiniciar y la foto permaneció accesible después. En este entorno H2 reabrió el archivo en modo de solo lectura. El mismo fallo apareció con la consola de H2 sin Spring, donde la comprobación `Files.isWritable` devolvió `false` aunque Java pudo abrir el archivo para escritura.
- [x] Adaptar los DTO de alta, los IDs globales y las rutas de Android por rol. El recorrido desde la interfaz queda en la fase 3.

## Fase 3 · Sesión Android

- [x] Conectar registro, login y edición de perfil a usuarios. Usar un cliente autenticado asociado al token de cada sesión para las APIs propias; Open-Meteo usa otro cliente.
- [x] Probar en JVM el envío del token, la distinción entre 401 y 403 y el rechazo de peticiones de una sesión sustituida.
- [x] Probar desde el emulador el rechazo de credenciales incorrectas, login, lectura del perfil, cierre de sesión y restauración tras cerrar el proceso. Ana pudo crear una cotización, Pedro no la vio y la administradora cambió su estado a Confirmado.
- [ ] Completar el recorrido desde dos instalaciones Android. Verificar registro, edición de perfil y vencimiento de sesión desde la interfaz.

## Fase 4 · Caché por cuenta

- [x] Exportar el esquema Room v3, retirar la autenticación local y comprobar en SQLite el borrado filtrado usando dos cuentas, incluida una con ID superior al máximo de Int.
- [x] Ejecutar en el emulador las tres pruebas instrumentadas. Pasaron el aislamiento de solicitudes en Room, la restauración de sesión con Android Keystore y el rechazo del cierre solicitado por un token anterior. La prueba de sesión usa un directorio temporal dentro de la app.
- [ ] Ensayar el cambio de cuenta con una petición en curso y la consulta offline posterior desde la interfaz.

**Resultado de la compilación de fases 3 y 4.** Se generó el APK debug, compilaron las pruebas instrumentadas y pasaron 90 pruebas JVM. JaCoCo registró 371/460 líneas (80,65 %) en el alcance configurado. Gradle completó las tareas y luego devolvió código 1 al cerrar Groovy por acceso denegado a JavaSoft/Prefs en el registro de Windows.

## Fase 5 · Fotos de productos

- [x] Confirmar la generación del APK debug y la ejecución de 97 pruebas JVM de Android. Sin fallos ni omisiones. JaCoCo registró 413/512 líneas (80,66 %) en el alcance configurado. Gradle informó un error de acceso al registro de Windows al cerrar Groovy, después de generar los resultados.
- [x] Verificar las 11 pruebas de catálogo y comprobar por HTTP, con los servicios de usuarios y catálogo en ejecución, que solo la administradora puede subir o reemplazar fotos y que el público puede descargar el JPEG vigente. El ensayo con Spring Boot 3.5.14 y H2 en archivo confirmó que la referencia y los bytes se conservan tras reiniciar catálogo.
- [x] Verificar desde Android el alta, la edición, la visualización en el detalle y el borrado de un producto temporal. Ana vio la foto cargada como dato de prueba por HTTP y pudo añadir y quitar el producto de favoritos.
- [ ] Verificar la captura, subida, reemplazo y reintento desde la interfaz. El obturador de la cámara trasera del AVD no completó la captura y la aplicación de cámara devolvió «Can't connect to the camera» al probar la frontal. Falta comprobar esos flujos con una cámara operativa y la actualización de la foto entre dos instalaciones.

## Arranque del backend con Docker Compose

- [x] Validar la configuración de Compose para los cuatro servicios, sus puertos, dependencias y volúmenes.
- [x] Construir las imágenes y comprobar el arranque, Eureka y la persistencia al recrear los contenedores. La sesión de Windows recibió acceso denegado al conectarse al motor Linux de Docker Desktop.
