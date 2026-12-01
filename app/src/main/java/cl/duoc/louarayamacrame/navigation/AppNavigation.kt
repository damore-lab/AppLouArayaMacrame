package cl.duoc.louarayamacrame.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.LinearProgressIndicator
import androidx.navigation.compose.currentBackStackEntryAsState
import cl.duoc.louarayamacrame.ui.components.BarraInferior
import cl.duoc.louarayamacrame.ui.components.rutasConBarra
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.louarayamacrame.data.*
import cl.duoc.louarayamacrame.ui.screens.*
import cl.duoc.louarayamacrame.viewmodel.*
import cl.duoc.louarayamacrame.network.*
import cl.duoc.louarayamacrame.repository.*

@Composable
fun AppNavigation() {
    val app = LocalContext.current.applicationContext as cl.duoc.louarayamacrame.LouApp
    val store = app.sesiones
    val sesion by store.sesion.collectAsStateWithLifecycle()
    val repo = remember(store) { UsuariosRepository(store) }
    LaunchedEffect(sesion?.token) {
        val actual = sesion ?: return@LaunchedEffect
        kotlinx.coroutines.delay((java.time.Instant.parse(actual.vence).toEpochMilli() - System.currentTimeMillis()).coerceAtLeast(0))
        store.cerrar(actual.token)
    }
    key(sesion?.token) { NavegacionSesion(sesion, store, repo) }
}

@Composable
private fun NavegacionSesion(sesion: Sesion?, store: SesionStore, repo: UsuariosRepository) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val usuario = sesion?.perfil
    var productoSeleccionado by remember { mutableIntStateOf(0) }
    val propietario = remember {
        object : androidx.lifecycle.ViewModelStoreOwner {
            override val viewModelStore = androidx.lifecycle.ViewModelStore()
        }
    }
    DisposableEffect(propietario) { onDispose { propietario.viewModelStore.clear() } }
    val comercio: ComercioViewModel = viewModel(viewModelStoreOwner = propietario)
    LaunchedEffect(sesion?.token) {
        if (sesion != null) {
            val cliente = RedModulo.autenticado(sesion, store)
            val comercioRepo = ComercioRepository(AppDatabase.obtenerBaseDatos(context).comercioDao(),
                RedModulo.crear(ConfiguracionRed.URL_CATALOGO, CatalogoApi::class.java, cliente),
                RedModulo.crear(ConfiguracionRed.URL_SOLICITUDES, SolicitudesApi::class.java, cliente))
            comercio.configurarRepositorio(comercioRepo, sesion.perfil.id, sesion.perfil.rol == "ADMIN")
        }
    }
    val productos by comercio.productos.collectAsStateWithLifecycle()
    val favoritos by comercio.favoritos.collectAsStateWithLifecycle()
    val solicitudes by comercio.solicitudes.collectAsStateWithLifecycle()
    val campanas by comercio.campanas.collectAsStateWithLifecycle()
    val mensaje by comercio.mensaje.collectAsStateWithLifecycle()
    val guardando by comercio.guardando.collectAsStateWithLifecycle()

    fun ir(ruta: String) {
        navController.navigate(ruta) { launchSingleTop = true }
    }

    // Cambio entre secciones desde la barra inferior: vuelve al inicio y abre la sección elegida.
    fun irBarra(ruta: String) {
        navController.navigate(ruta) {
            popUpTo("principal") { inclusive = false }
            launchSingleTop = true
        }
    }
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    /* revisar start
            Puntos 1 y 5: al salir, limpiar sesión y estado del usuario anterior.
            Al restaurar la app, comprobar la sesión y el rol antes de mostrar
            cualquier destino protegido; evitar pantallas vacías si no hay usuario.
     */
    fun salir() { sesion?.let { store.cerrar(it.token) } }

    //revisar end

    /* revisar start
            Puntos 1, 5 y 9: centralizar todas las rutas en Rutas.kt y pasar los ID
            de producto como argumentos restaurables. Compartir la barra de navegación
            entre secciones, indicando el destino seleccionado y respetando el rol.
            Puntos 12, 14, 16 y 17: incorporar destinos locales para colecciones,
            notificaciones, eventos y consultas desde QR; aún no tienen rutas propias.
     */
    val usuarioActual = usuario
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (usuarioActual != null && rutaActual in rutasConBarra) {
                BarraInferior(rutaActual, usuarioActual.rol == "ADMIN") { irBarra(it) }
            }
        }
    ) { relleno ->
    NavHost(
        navController = navController,
        startDestination = if (sesion == null) Rutas.BIENVENIDA else "principal",
        modifier = Modifier.padding(relleno),
        enterTransition = { fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 12 } },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(260)) },
        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(260)) { it / 12 } }
    ) {
        composable(Rutas.BIENVENIDA) {
            InicioScreen(onLogin = { ir(Rutas.LOGIN) }, onRegistro = { ir(Rutas.REGISTRO) })
        }
        composable(Rutas.LOGIN) {
            val vm: LoginViewModel = viewModel()
            LoginScreen(viewModel = vm, onRegistro = { ir(Rutas.REGISTRO) },
                onVolver = { navController.popBackStack() }, iniciarSesion = { vm.iniciarSesion(repo) })
        }
        composable(Rutas.REGISTRO) {
            val vm: RegistroViewModel = viewModel()
            RegistroScreen(viewModel = vm, registrar = { vm.registrarUsuario(repo) }, onVolver = { navController.popBackStack() })
        }
        composable("principal") {
            val actual = usuario
            if (actual == null) {
                LaunchedEffect(Unit) { ir(Rutas.LOGIN) }
            } else DashboardScreen(
                nombre = actual.nombre,
                admin = actual.rol == "ADMIN",
                abrir = { opcion ->
                    when (opcion) {
                        "Catálogo" -> ir("catalogo")
                        "Mis favoritos" -> ir("favoritos")
                        "Solicitar cotización" -> {
                            productoSeleccionado = 0; ir("cotizar")
                        }

                        "Mis solicitudes", "Solicitudes" -> ir("solicitudes")
                        "Ferias y mapa" -> ir("mapa")
                        "Escanear QR" -> ir("qr")
                        "Perfil" -> ir(Rutas.PERFIL)
                        "Productos" -> ir("productos_admin")
                        "Campañas", "Notificaciones" -> ir(if (opcion == "Campañas") "campanas_admin" else "novedades")
                    }
                },
                campanas = campanas,
                productos = productos,
                abrirProducto = { productoSeleccionado = it; ir("detalle") }
            )
        }
        composable(Rutas.PERFIL) {
            val actual = usuario
            val vm: PerfilViewModel = viewModel()
            LaunchedEffect(repo) { vm.refrescar(repo) }
            if (actual != null) PerfilScreen(
                usuario = actual, viewModel = vm,
                onGuardar = { nombre, alias ->
                    vm.actualizarPerfil(nombre, alias, repo)
                },
                onCerrarSesion = { salir() },
                onVolver = { navController.popBackStack() })
            else LaunchedEffect(Unit) { ir(Rutas.LOGIN) }
        }
        composable("catalogo") {
            if (usuario != null) CatalogoScreen(
                productos,
                favoritos,
                { productoSeleccionado = it; ir("detalle") },
                { comercio.favorito(usuario.id, it) },
                { navController.popBackStack() })
        }
        composable("favoritos") {
            if (usuario != null && usuario.rol != "ADMIN") CatalogoScreen(
                productos,
                favoritos,
                { productoSeleccionado = it; ir("detalle") },
                { comercio.favorito(usuario.id, it) },
                { navController.popBackStack() },
                true
            )
        }
        composable("detalle") {
            if (usuario != null) DetalleScreen(
                productos.find { it.id == productoSeleccionado },
                productoSeleccionado in favoritos,
                { comercio.favorito(usuario.id, productoSeleccionado) },
                { if (usuario.rol != "ADMIN") ir("cotizar") },
                { navController.popBackStack() },
                usuario.rol == "ADMIN")
        }
        composable("cotizar") {
            if (usuario != null && usuario.rol != "ADMIN") CotizacionScreen(
                usuario.id,
                productoSeleccionado.takeIf { it > 0 },
                /* revisar start
                        Puntos 2 y 3: navegar solo tras confirmar el guardado en Room.
                        Mientras se guarda, bloquear otro envío; ante error, mantener
                        la cotización abierta con sus datos y permitir reintentar.
                 */
                { solicitud, confirmado -> comercio.solicitar(solicitud, confirmado) },
                //revisar end
                { navController.popBackStack() },
                {
                    // Tras la animación de confirmación se abre el historial de solicitudes.
                    navController.navigate("solicitudes") {
                        popUpTo("cotizar") { inclusive = true }
                        launchSingleTop = true
                    }
                })
        }
        composable("solicitudes") {
            if (usuario != null) SolicitudesScreen(
                solicitudes,
                usuario.rol == "ADMIN",
                { id, estado -> comercio.cambiarEstado(id, estado) },
                { navController.popBackStack() },
                productos)
        }
        composable("productos_admin") {
            if (usuario?.rol == "ADMIN") ProductosAdminScreen(
                productos = productos,
                guardar = { producto, confirmado -> comercio.guardarProducto(producto, confirmado) },
                guardarConFoto = comercio::guardarProductoConFoto,
                eliminar = { id, confirmado -> comercio.eliminarProducto(id, confirmado) },
                volver = { navController.popBackStack() }
            )
        }
        composable("campanas_admin") {
            if (usuario?.rol == "ADMIN") CampanasScreen(
                campanas,
                true,
                { campana, confirmado -> comercio.guardarCampana(campana, confirmado) },
                { navController.popBackStack() })
        }
        composable("novedades") {
            if (usuario != null) NotificacionesScreen(
                campanas,
                { navController.popBackStack() })
        }
        composable("mapa") {
            if (usuario != null) MapaFeriasScreen(volver = { navController.popBackStack() })
        }
        composable("qr") {
            if (usuario != null) EscanerQRScreen({ id ->
                productoSeleccionado = id; ir("detalle")
            }, { navController.popBackStack() })
        }
    }
    }
    //revisar end
    // La confirmación de envío de una cotización ya se muestra con su propia animación.
    LaunchedEffect(mensaje) {
        if (mensaje == "Solicitud enviada correctamente") comercio.limpiarMensaje()
    }
    if (guardando) AlertDialog(
        onDismissRequest = {},
        title = { Text("Guardando cambios…") },
        text = { LinearProgressIndicator() },
        confirmButton = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    )
    if (!guardando && mensaje.isNotBlank() && mensaje != "Solicitud enviada correctamente") AlertDialog(
        onDismissRequest = { comercio.limpiarMensaje() },
        title = { Text("Lou Araya Macramé") },
        text = { Text(mensaje) },
        confirmButton = { TextButton(onClick = { comercio.limpiarMensaje() }) { Text("Aceptar") } }
    )
}
