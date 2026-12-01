# Plan de desarrollo de Lou Araya Macramé

**Objetivo de aceptación.** Ana crea una cotización en su teléfono y la ve al entrar desde una tablet. Pedro solo ve sus propias cotizaciones. La administradora puede gestionar ambas y subir una foto que los dos clientes pueden ver. Cambiar de cuenta, quedarse sin conexión o cerrar la app conserva el aislamiento entre clientes.

**Alcance.** Se conserva Kotlin, Compose, Retrofit y Room en Android y Java 17, Spring Boot y H2 en archivo para los microservicios. Se propone el puerto 8083 para usuarios. En esta entrega los favoritos siguen siendo locales por cuenta y dispositivo. Hacerlos portables entre equipos sería una ampliación posterior. Los nombres de archivos nuevos y las rutas de API siguientes son propuestas de implementación.

**Datos de demostración.** Preparar perfiles o directorios de datos nuevos para H2 y una instalación limpia de Android. Sembrar dos clientes, una administradora, un producto y cotizaciones de muestra. Reutilizar esa semilla en el ensayo y en la defensa. No se requiere respaldar, convertir ni recuperar información histórica. Este documento planifica el trabajo futuro.

## Secuencia de entregas

| Entrega | Depende de | Resultado que permite avanzar |
|---|---|---|
| 0. Preparar demo y Eureka | Proyecto actual | Semilla repetible y registro operativo en el PC |
| 1. Identidad | 0 | Dos dispositivos reciben el mismo ID al entrar con la misma cuenta |
| 2. Permisos en los servicios | 1 | Cada servicio comprueba identidad, rol y propiedad en sus operaciones |
| 3. Sesión Android | 1 y contrato de 2 | Registro, login, perfil y cierre de sesión usan la identidad global |
| 4. Caché por cuenta | 2 y 3 | Una sincronización o respuesta tardía jamás mezcla dos cuentas |
| 5. Imágenes compartidas | 2 para subir, 3 para integrar en Android | Una foto subida en un equipo se descarga desde otro |
| 6. Red y aceptación | 3–5 | Se completa el recorrido desde un teléfono físico y un segundo dispositivo |
| 7. Entrega académica | 0–6 | APK firmado probado, cobertura verificada y evidencias listas en GitHub, Trello y AVA |

Los cambios de servidor y app de las etapas 2–4 se pueden preparar por separado. Publicarlos como una versión coordinada en la demo: la app anterior depende de endpoints sin sesión y de IDs locales. La configuración de red de la etapa 6 puede adelantarse para probar cada entrega en un teléfono.

## 0. Preparar la demo y el registro Eureka

- **Crear** `microservicios/eureka-server/` con `settings.gradle`, `build.gradle`, wrapper, `EurekaServerApplication.java` y `application.properties`. Usar el starter de servidor y `@EnableEurekaServer`. Proponer puerto 8761 y modo de instancia única con `register-with-eureka=false` y `fetch-registry=false`. Eureka mantiene el registro de instancias; las bases H2 pertenecen a los tres servicios de negocio.
- **Modificar** los `build.gradle` de catálogo, solicitudes y usuarios para importar un BOM Spring Cloud compatible con el Spring Boot del proyecto y añadir `spring-cloud-starter-netflix-eureka-client`. Fijar la misma combinación probada en los cuatro módulos. En cada `application.properties`, definir un `spring.application.name` único y `eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/` para la demo en un PC.
- **Arranque y prueba.** Iniciar Eureka, catálogo (8081), solicitudes (8082) y usuarios (8083, al completar la etapa 1). Esperar el registro y comprobar en el panel del PC que las tres instancias aparecen UP. Consultar el registro por nombre, comprobar que el puerto anunciado corresponde al servicio y realizar una lectura funcional de su API. Detener y volver a arrancar un cliente; verificar su reincorporación considerando el intervalo del registro. Desactivar descubrimiento en el perfil de pruebas unitarias para poder correrlas por separado.
- **Android** sigue llamando a las direcciones Retrofit previstas en la etapa 6. No necesita apuntar al puerto 8761. El registro de servicios y la conectividad desde el teléfono se verifican por separado. No hace falta introducir un gateway para esta demo.
- **Semilla.** Preparar un inicializador del perfil demo con datos reconocibles y repetibles, sin duplicarlos al reiniciar. Registrar los resultados iniciales de las suites; los informes previos contabilizan 99 pruebas Android y 16 de backend.

Referencia técnica: [Spring Cloud Netflix Eureka](https://docs.spring.io/spring-cloud-netflix/reference/spring-cloud-netflix.html).

## 1. Crear el microservicio de usuarios

| Acción | Archivos en `microservicios/ms-usuarios/` | Motivo |
|---|---|---|
| Crear proyecto | `build.gradle`, `settings.gradle`, wrapper, `UsuariosApplication.java`, `src/main/resources/application.properties` | Repetir la estructura de los otros servicios y dar a identidad una base H2 propia. |
| Crear dominio y acceso a datos | `Usuario.java`, `Rol.java`, `UsuarioRepository.java`, `UsuarioService.java` | Generar el ID global en el servidor. Garantizar correo y alias únicos en la BD incluso con registros simultáneos. Conservar reglas de formulario y normalización compatibles con la app. |
| Crear API y contratos | `AuthController.java`, `PerfilController.java`, DTO de registro, login, perfil y respuesta de sesión | Registrar siempre como cliente. Permitir consultar y editar el perfil propio. Las respuestas solo incluyen datos públicos de cuenta. |
| Crear seguridad e inicialización | `SecurityConfig.java`, `TokenService.java`, inicializador de administración para desarrollo | Hash de contraseñas con un codificador de Spring Security. Firmar tokens con clave privada configurada fuera del código. Catálogo y solicitudes reciben la clave pública. Crear el administrador en el servidor mediante configuración de desarrollo. |

**Contrato propuesto.** `POST /api/auth/registro` crea una cuenta, `POST /api/auth/login` entrega token, vencimiento y perfil, y `GET/PATCH /api/usuarios/me` consulta o edita el perfil del titular. Usar el ID global como sujeto del token y definir emisor, audiencia de los servicios propios, roles y vencimiento. Para esta versión se vuelve a iniciar sesión al vencer el token. El cierre de sesión borra el token del dispositivo; el token emitido conserva su validez hasta el vencimiento.

**Pruebas.** Crear `UsuarioServiceTest`, `AuthControllerTest` y una prueba de integración con H2 y la cadena de seguridad real. Cubrir registro válido, duplicados, credenciales incorrectas, rol inicial, ausencia de hashes en respuestas, actualización de perfil y mismo ID tras dos inicios de sesión. Comprobar que reiniciar el servicio conserva usuarios y claves de validación configuradas.

## 2. Aplicar permisos en catálogo y solicitudes

| Lugar | Crear o modificar | Cambio |
|---|---|---|
| Ambos servicios | Modificar `build.gradle` y `application.properties`. Crear un `SecurityConfig.java` por servicio. | Validar firma, vencimiento, emisor y audiencia. Mapear el rol del token al permiso de Spring. Distinguir sesión inválida (401) de permiso insuficiente (403). |
| `ms-solicitudes` | Modificar `SolicitudController.java`, `SolicitudService.java`, `SolicitudRepository.java` y `Solicitud.java`. Crear DTO de alta y respuesta. | Tomar el propietario de la identidad autenticada. Usar identificador de usuario de 64 bits en Java y Kotlin si la cuenta usa Long. Separar consultas del cliente y administración. |
| `ms-catalogo` | Revisar `ProductoController.java` y `CampanaController.java`, incluidos todos sus métodos actuales. | Mantener lectura pública del catálogo visible. Restringir alta, edición, eliminación y gestión de campañas al administrador. Si el público solo debe ver campañas activas, aplicar ese filtro en el servidor y dar al administrador una consulta completa. |

| Operación | Acceso propuesto |
|---|---|
| Crear solicitud y consultar `GET /api/solicitudes/mias` | Cliente autenticado. El servidor asigna el propietario al crearla. |
| Consultar una solicitud individual | Propietario o administrador. Para otro cliente, devolver un resultado que no revele el contenido. |
| Listar todas, cambiar estado o eliminar una solicitud | Administrador. Mantener la validación de estados existente. |
| Descargar imagen de producto visible | Mismo acceso que la lectura del catálogo. Subir y reemplazar requieren rol administrador. |

**Retirar** del contrato público el selector opcional `usuarioId` que actualmente convierte una consulta sin filtro en listado global. Retirar el propietario, estado inicial e ID de la entrada de alta cuando corresponda; los asigna el servidor. Revisar también las rutas individuales de lectura y borrado.

**Pruebas.** Ampliar `SolicitudControllerTest`, `SolicitudServiceTest`, `ProductoControllerTest` y agregar `CampanaControllerTest`. Probar la matriz con sesión ausente, vencida, cliente A, cliente B y administrador. Añadir al menos una integración de un token de prueba firmado con las mismas reglas de validación entre servicios. Criterio de salida: solo la administración lista todas las solicitudes y solo el propietario o la administración lee una solicitud individual.

## 3. Pasar registro, perfil y sesión Android al backend

Las rutas Android siguientes son relativas a `app/src/main/java/cl/duoc/louarayamacrame/`.

| Acción | Archivos | Motivo |
|---|---|---|
| Crear | `network/UsuariosApi.kt`, DTO de autenticación y perfil, `repository/UsuariosRepository.kt`, `data/SesionStore.kt` | Concentrar registro, login, perfil y sesión. Guardar el token de manera privada con protección de Android Keystore. Exponer la cuenta activa como flujo observable. |
| Modificar | `network/RedModulo.kt`, `network/ErroresRed.kt` | Configurar el cliente propio autenticado y adjuntar el token solo a los servicios propios. Mantener Open-Meteo en cliente separado. Tratar 401, 403 y desconexión de forma distinta. |
| Modificar | `viewmodel/LoginViewModel.kt`, `RegistroViewModel.kt`, `PerfilViewModel.kt`; pantallas `LoginScreen.kt`, `RegistroScreen.kt`, `PerfilScreen.kt` según sus firmas | Sustituir llamadas a UsuarioDao por el repositorio. Mostrar carga, errores de campo, correo duplicado y reintento. Preservar validaciones de formulario y edición del perfil. |
| Modificar | `navigation/AppNavigation.kt`, `viewmodel/ComercioViewModel.kt` | Restaurar la sesión válida al recrear la app, derivar navegación y cuenta del flujo, limpiar pantalla y tareas privadas al salir. Retirar el administrador sembrado en el teléfono y los estados de login en remember. |
| Retirar al terminar la transición | `data/SeguridadContrasena.kt` y `SeguridadContrasenaTest.kt`; sustituir o eliminar `UsuarioDao.kt` y `UsuarioEntity.kt` al configurar el esquema limpio de la etapa 4 | Quitar la comprobación de contraseñas y la asignación local de IDs. Si hace falta un perfil offline, crear una proyección con ID remoto y datos de presentación. |

**Pruebas.** Adaptar `LoginViewModelTest.kt`, `RegistroViewModelTest.kt` y `PerfilEInicioViewModelTest.kt` para usar el repositorio. Añadir pruebas del cliente HTTP y del almacén de sesión. Verificar proceso recreado, logout, sesión vencida y ausencia del token en llamadas a Open-Meteo. Una desconexión conserva la caché de la cuenta activa; un 403 muestra falta de permiso; un 401 de una petición antigua jamás cierra la sesión nueva.

## 4. Configurar Room y separar las sincronizaciones

- **Modificar `data/AppDatabase.kt` y `data/ComercioEntity.kt`.** Crear el esquema v3 y usar una instalación limpia para la demo. Exportar el esquema para pruebas. Compartir productos y campañas. Indexar solicitudes por propietario global y mantener la clave compuesta de favoritos por cuenta/producto. Eliminar las columnas locales de credenciales del nuevo esquema.
- **Modificar `data/ComercioDao.kt`.** Crear una transacción que elimine únicamente las solicitudes del usuario activo e inserte el resultado de ese usuario. Una respuesta vacía limpia solo sus filas. Reservar el reemplazo global para una respuesta administrativa completa. Si las campañas visibles dependen del rol, mantener separada también la consulta/caché administrativa de campañas inactivas.
- **Modificar `repository/ComercioRepository.kt`, `network/Apis.kt`, `network/Dtos.kt` y `viewmodel/ComercioViewModel.kt`.** Separar las funciones de cliente y administrador. Capturar el ID de sesión al iniciar la operación, cancelar al cambiar de cuenta y comprobar vigencia antes de aplicar resultados. Limpiar el estado visual antes de exponer la siguiente cuenta. Resolver y persistir en una transacción los reemplazos que podrían competir entre sí.
- **Cargar los datos de la cuenta** desde el backend y crear favoritos de muestra en el dispositivo. Una falla de red conserva la última copia válida. Al cambiar de cuenta, limpiar la lista visible antes de publicar el nuevo resultado.

**Pruebas.** Crear `ComercioDaoInstrumentedTest.kt` con Room real en `app/src/androidTest/`. Probar instalación limpia, cierre y reapertura. Adaptar `ComercioRepositoryTest.kt`, `ComercioViewModelTest.kt` y `MapeadoresYErroresTest.kt`. Casos obligatorios: A y B en el mismo teléfono, sincronización vacía de A, respuesta fallida, logout con respuesta pendiente, consulta administrativa seguida de login cliente, favoritos separados y lectura offline de datos previamente sincronizados.

## 5. Guardar y distribuir imágenes desde ms-catalogo

| Acción | Archivos | Implementación |
|---|---|---|
| Crear en catálogo | `ImagenProductoController.java`, `ImagenProductoService.java` | `PUT /api/productos/{id}/imagen` recibe el archivo multipart. `GET` sobre la misma ruta entrega bytes y el tipo de imagen. Validar producto, tamaño y contenido de un formato admitido. Generar el nombre de almacenamiento. |
| Modificar en catálogo | `Producto.java`, `ProductoService.java`, respuesta del producto, `application.properties`, `.gitignore` del servicio | Guardar una clave en H2 y los bytes en una carpeta persistente configurable. Entregar una ruta de API relativa y versión de imagen. Comprobar que el directorio persiste al reiniciar el servicio. |
| Modificar en Android | `ui/screens/AdminScreens.kt`, `network/Apis.kt`, `network/Dtos.kt`, `repository/ComercioRepository.kt`, `viewmodel/ComercioViewModel.kt` | Mantener el archivo local mientras se sube. Crear el producto una vez y reintentar la foto por ID si falla. Distinguir «producto guardado, foto pendiente» de un fallo del alta. |
| Modificar la lectura | `ui/components/Componentes.kt`, `data/ComercioEntity.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml` | Reemplazar la lectura exclusiva con BitmapFactory.decodeFile por carga de URL, por ejemplo con Coil. Resolver la ruta contra catálogo y usar versión de imagen para actualizar la caché. Conservar el marcador visual para productos sin foto. |

**Reemplazo de foto.** Escribir primero el archivo nuevo, actualizar la referencia en H2 y retirar el anterior solo tras confirmar el cambio. Limpiar los archivos que queden huérfanos tras errores. Al borrar un producto aplicar la misma política. Retirar el envío de rutas privadas y cargar una foto de muestra desde la app.

**Pruebas.** Crear pruebas de servicio con carpeta temporal y pruebas HTTP multipart. Incluir alta, descarga con los mismos bytes, reemplazo visible tras la caché, archivo inválido o demasiado grande, fallo de escritura y permisos. Verificar que un reinicio del backend conserva la imagen. En Android, comprobar que un fallo de subida permite reintentar sin duplicar producto y que un segundo dispositivo muestra la foto.

## 6. Configurar la red, ejecutar aceptación y documentar

**Modificar** `app/build.gradle.kts` y `network/RedModulo.kt` para leer las URLs según el entorno, y revisar `app/src/main/AndroidManifest.xml` y `app/src/main/res/xml/network_security_config.xml`. Pasar las excepciones HTTP a una configuración de debug. Habilitar HTTPS para el entorno desplegado. Una sola configuración de origen por servicio debe valer tanto para Retrofit como para construir las URLs de imágenes.

| Entorno | Servidor que configura la app | Verificación |
|---|---|---|
| Emulador | `10.0.2.2`, puertos 8081/8082/8083 | Cargar catálogo, entrar y crear cotización. |
| Teléfono USB | `127.0.0.1`, mismos puertos | Con depuración autorizada, ejecutar `adb reverse tcp:8081 tcp:8081` y repetir para 8082 y 8083. Verificar cada servicio. |
| Teléfono Wi-Fi | IP LAN del PC, mismos puertos | Ambos equipos en la misma red. Comprobar escucha del servicio, firewall privado y permiso HTTP de debug para esa IP. |
| Backend desplegado | Orígenes HTTPS accesibles desde ambos dispositivos | Probar login, foto y cotización desde una red distinta. Aplica cuando haya un despliegue disponible. |

**Ejecución prevista en Windows.** Desde cada carpeta de microservicio ejecutar `.\gradlew.bat test`. Desde la raíz Android ejecutar `.\gradlew.bat :app:testDebugUnitTest` y, con un dispositivo conectado, `.\gradlew.bat :app:connectedDebugAndroidTest`. Generar el informe de lógica con `.\gradlew.bat :app:jacocoTestReport`. Registrar resultados por módulo y los casos manuales con el entorno usado.

**Guion final de aceptación.**

1. Ana y Pedro crean cuentas distintas. Ana inicia sesión también en una segunda instalación y obtiene su mismo perfil y cotizaciones.
2. Ambos crean cotizaciones. Cada cliente ve solo las propias y la administradora ve ambas. El cambio de estado aparece en el equipo del propietario.
3. Alternar Ana y Pedro en un teléfono. Sin conexión y con una petición anterior demorada, verificar que nunca aparecen filas de la otra cuenta.
4. La administradora sube y reemplaza una foto. Ambos clientes ven la versión nueva. Reintentar una subida interrumpida y comprobar que sigue habiendo un solo producto.
5. Entrar desde una instalación limpia y completar el CRUD de un producto temporal desde la interfaz. Verificar la eliminación al actualizar desde el segundo equipo.
6. Cerrar y abrir la app, reiniciar servicios y comprobar perfil, sesión vigente, permisos y persistencia. Guardar evidencia del recorrido en emulador y teléfono físico.

## 7. Cerrar la entrega según la pauta DSY1105

La pauta contempla dos semanas de trabajo, asignación en semana 13 y entrega en semana 15 antes de la primera sesión del parcial 5. Confirmar el plazo concreto en AVA. En la semana 1 distribuir tarjetas, preparar la semilla y Eureka, y completar identidad, permisos y sesión. En la semana 2 terminar caché e imágenes, medir cobertura, probar el APK firmado en el equipo de presentación y entregar. Reservar el último tramo para el ensayo y la entrega. Eureka es un requisito adicional del proyecto indicado por el equipo.

| Indicador y peso | Evidencia actual en esta copia | Tarea y prueba de aceptación |
|---|---|---|
| IE 3.1.1 · Pantallas y formularios · 15 % | Compose y navegación en `AppNavigation.kt` | Inventariar las rutas y recorrerlas por rol en el APK firmado. Incluir registro, login, perfil, catálogo/detalle, favoritos, cotización, paneles de administración, campañas, avisos, mapa y QR. Probar campos vacíos, entrada inválida, corrección, volver y permisos del dispositivo. Registrar resultados en `docs/GUIA_DEFENSA.md`. |
| IE 3.1.2 · Microservicios y BD · 15 % | Catálogo y solicitudes con H2; usuarios y registro pendientes en el plan | Arrancar los tres servicios de negocio con su BD, verificar endpoints y persistencia tras reiniciar. Mostrar aparte los tres registros en Eureka. |
| IE 3.1.3 · Integración y CRUD · 15 % | Retrofit y flujo de productos en la app | Desde la UI administrativa crear un producto, leer el detalle, editar el precio y eliminarlo. Verificar cada cambio en el cliente tras actualizar y la persistencia en el backend. Mostrar también crear cotización y cambiar su estado entre roles. |
| IE 3.1.4 · API externa · 15 % | Open-Meteo, `ClimaApi`, `ClimaRepository.kt` y `ClimaViewModel.kt` | Mostrar clima real en su pantalla con conexión. Simular fallo del cliente meteorológico en una prueba y comprobar en el ensayo que el catálogo y las cotizaciones siguen funcionando. Documentar endpoint y parámetros de Open-Meteo. |
| IE 3.2.1 · Pruebas unitarias · 15 % | XML JaCoCo anterior con 439 de 454 líneas (96,7 %) bajo las exclusiones configuradas | Ejecutar JUnit + MockK y JaCoCo sobre la lógica Android de la entrega. Usar cobertura de líneas como métrica declarada, informar alcance y verificar **al menos 80 %** incluyendo los nuevos ViewModels, repositorios y lógica de sesión. Revisar exclusiones en `app/build.gradle.kts`; conservar XML/HTML y resumir resultado en README. Las pruebas de backend se informan aparte. |
| IE 3.3.1 · APK firmado · 10 % | Hay archivo .jks y configuración de firma. En esta copia se encontró solo el APK de debug | Generar `.\gradlew.bat :app:assembleRelease`, verificar el release con `apksigner verify --verbose --print-certs`, instalar ese mismo archivo y recorrer la demo. Incluir el APK fuera de la carpeta build ignorada, la llave académica .jks y la configuración Gradle funcional en el repositorio. Añadir a `docs/capturas/` capturas reales del APK firmado y la llave, sin mostrar contraseñas. |
| IE 3.3.2 · GitHub y Trello · 15 % | Existe `docs/PLAN_TRELLO_Y_GITHUB.md`. Esta carpeta carece de historial Git verificable | Vincular el repositorio público correcto y comprobar acceso del docente. Crear tarjetas asignadas desde el inicio, registrar avances y revisión, y enlazar commits técnicos reales de cada integrante con sus tareas. Verificar el historial del código Android y de los microservicios. Adjuntar enlace y captura real del tablero con distribución del trabajo. |

**Prueba de la versión de entrega.** La excepción de HTTP solo en debug de la etapa 6 necesita una decisión para el APK firmado. Para la demo local por USB, preparar una variante release de demo con excepción HTTP limitada a loopback y usar los tres túneles ADB. Alternativamente, usar un backend HTTPS accesible. Probar la opción elegida en el APK exacto que se adjuntará. Revisar conexión a internet para Open-Meteo, cámara/QR y arranque de los servicios antes de la presentación. La pauta advierte que si la ejecución se interrumpe, los ítems posteriores al error pueden quedar con cero.

**Entrega formal y responsables.**

- **Equipo.** La pauta indica parejas y el README actual lista tres integrantes. Confirmar la conformación autorizada con el docente antes de cerrar el reparto y reflejar la composición real en README, Trello y AVA.
- **Documentación.** Actualizar `README.md` con nombre del proyecto, integrantes, funcionalidades, endpoints internos y externos, pasos de ejecución y capturas reales del APK firmado y .jks. Actualizar `microservicios/README.md` con el orden de arranque y `docs/GUIA_DEFENSA.md` con el recorrido. Comprobar desde el repositorio público que los enlaces y archivos abren.
- **Entrega grupal.** Un integrante sube en el enlace grupal de AVA el código y los mismos elementos que en el repositorio. Comprobar la recepción antes del plazo. La pauta asigna 1,0 grupal e individual si se omite esa entrega o si se modifica el repositorio después de la fecha límite. Anotar el commit final y congelar la versión entregada.
- **Entrega individual.** Cada integrante activa su enlace en AVA dentro del plazo con nombre y apellido, número de equipo y nombre de la app o contexto. La omisión implica perder el derecho a defensa y recibir 1,0 individual.
- **Cierre técnico.** Retirar los endpoints y modelos locales sustituidos, repetir el ensayo desde instalación limpia y registrar los resultados con la versión entregada.

Fuente de requisitos y ponderaciones: [Evaluación Parcial 4 DSY1105, páginas 2 a 6](https://chatgpt.com/library?file_id=libfile_e34f3e88e7388191a178996f65a398f3&account_id=personal).
