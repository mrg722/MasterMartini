package cl.duoc.mastermartini.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.ui.components.SeccionPrincipal
import cl.duoc.mastermartini.ui.screens.ajustes.AjustesScreen
import cl.duoc.mastermartini.ui.screens.auth.RegisterScreen
import cl.duoc.mastermartini.ui.screens.catalogo.CatalogScreen
import cl.duoc.mastermartini.ui.screens.cursos.CursosScreen
import cl.duoc.mastermartini.ui.screens.cursos.DetalleCursoScreen
import cl.duoc.mastermartini.ui.screens.detalle.DetalleRecetaScreen
import cl.duoc.mastermartini.ui.screens.detalle.PreparacionScreen
import cl.duoc.mastermartini.ui.screens.inicio.SplashScreen
import cl.duoc.mastermartini.ui.screens.intereses.InterestsScreen
import cl.duoc.mastermartini.ui.screens.perfil.EditarPerfil
import cl.duoc.mastermartini.ui.screens.perfil.PerfilScreen
import cl.duoc.mastermartini.ui.screens.buscador.BuscadorScreen
import cl.duoc.mastermartini.ui.screens.buscador.DetalleRecetaMundoScreen
import cl.duoc.mastermartini.ui.screens.video.ReproductorVideoScreen
import cl.duoc.mastermartini.viewmodel.AppViewModel
import cl.duoc.mastermartini.viewmodel.DetalleCursoViewModel
import cl.duoc.mastermartini.viewmodel.DetalleRecetaViewModel
import cl.duoc.mastermartini.viewmodel.PreparacionViewModel
import cl.duoc.mastermartini.viewmodel.ReproductorVideoViewModel

/**
 * Conecto las pantallas entre sí y nada más.
 *
 * No leo ni escribo datos: el estado de sesión me lo da [AppViewModel] y cada
 * destino que necesita un dato de la ruta se lo pide a su propio ViewModel.
 *
 * La pantalla de inicio nunca salta sola al catálogo: siempre hay que pulsar
 * "Comenzar". Lo único que cambia según el estado guardado es el destino de ese
 * botón (catálogo si la sesión sigue abierta, registro si no).
 */
@Composable
fun MartiniNavGraph(
    navController: NavHostController = rememberNavController(),
    modeloApp: AppViewModel = viewModel()
) {
    val estadoApp by modeloApp.estado.collectAsState()

    /** Llevo a una de las secciones principales sin apilar pantallas repetidas. */
    fun navegarASeccion(seccion: SeccionPrincipal) {
        val destino = when (seccion) {
            SeccionPrincipal.RECETAS -> MartiniRoutes.CATALOG
            SeccionPrincipal.CURSOS -> MartiniRoutes.CURSOS
            SeccionPrincipal.PERFIL -> MartiniRoutes.PERFIL
            SeccionPrincipal.AJUSTES -> MartiniRoutes.AJUSTES
        }
        navController.navigate(destino) {
            popUpTo(MartiniRoutes.CATALOG) { inclusive = false }
            launchSingleTop = true
        }
    }

    /** Vuelvo al inicio dejando la pila limpia (tras cerrar sesión o eliminar la cuenta). */
    fun volverAlInicio() {
        navController.navigate(MartiniRoutes.SPLASH) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = MartiniRoutes.SPLASH,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { anchoCompleto -> anchoCompleto / 12 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160)) { anchoCompleto -> -anchoCompleto / 12 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { anchoCompleto -> -anchoCompleto / 12 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160)) { anchoCompleto -> anchoCompleto / 12 }
        }
    ) {
        composable(MartiniRoutes.SPLASH) {
            SplashScreen(
                sesionIniciada = estadoApp.puedeEntrarDirecto,
                onComenzar = {
                    val destino = if (estadoApp.puedeEntrarDirecto) {
                        MartiniRoutes.CATALOG
                    } else {
                        MartiniRoutes.REGISTER
                    }
                    navController.navigate(destino) {
                        popUpTo(MartiniRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(MartiniRoutes.REGISTER) {
            RegisterScreen(
                onCuentaCreada = {
                    navController.navigate(MartiniRoutes.INTERESTS) {
                        popUpTo(MartiniRoutes.REGISTER) { inclusive = true }
                    }
                },
                onIniciarSesion = {
                    modeloApp.iniciarSesion()
                    navController.navigate(MartiniRoutes.CATALOG) {
                        popUpTo(MartiniRoutes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        composable(MartiniRoutes.INTERESTS) {
            InterestsScreen(
                onContinuar = {
                    navController.navigate(MartiniRoutes.CATALOG) {
                        popUpTo(MartiniRoutes.INTERESTS) { inclusive = true }
                    }
                }
            )
        }

        composable(MartiniRoutes.CATALOG) {
            CatalogScreen(
                alAbrirReceta = { recetaId -> navController.navigate(MartiniRoutes.detalle(recetaId)) },
                alBuscar = { navController.navigate(MartiniRoutes.BUSCADOR) },
                alNavegar = { seccion -> navegarASeccion(seccion) }
            )
        }

        composable(MartiniRoutes.BUSCADOR) {
            BuscadorScreen(
                alVolver = { navController.popBackStack() },
                alAbrirReceta = { recetaId -> navController.navigate(MartiniRoutes.detalle(recetaId)) },
                alAbrirRecetaDelMundo = { recetaId ->
                    navController.navigate(MartiniRoutes.recetaDelMundo(recetaId))
                }
            )
        }

        composable(MartiniRoutes.DETALLE_RECETA_MUNDO) {
            // El identificador de la ruta lo lee el propio ViewModel con SavedStateHandle.
            DetalleRecetaMundoScreen(alVolver = { navController.popBackStack() })
        }

        composable(MartiniRoutes.CURSOS) {
            CursosScreen(
                alAbrirCurso = { cursoId -> navController.navigate(MartiniRoutes.curso(cursoId)) },
                alNavegar = { seccion -> navegarASeccion(seccion) }
            )
        }


        composable(MartiniRoutes.DETALLE_CURSO) {
            // El cursoId de la ruta lo lee el propio ViewModel con SavedStateHandle.
            val modelo: DetalleCursoViewModel = viewModel()
            val estado by modelo.estado.collectAsState()
            val curso = estado.curso
            if (curso == null) {
                // Salgo del destino inválido como efecto, no durante la composición.
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                DetalleCursoScreen(
                    curso = curso,
                    alVolver = { navController.popBackStack() },
                    alReproducirVideo = { video ->
                        navController.navigate(MartiniRoutes.video(video.youtubeId))
                    },
                    alAbrirReceta = { recetaId ->
                        navController.navigate(MartiniRoutes.detalle(recetaId))
                    }
                )
            }
        }

        composable(MartiniRoutes.PERFIL) {
            PerfilScreen(
                alEditar = { navController.navigate(MartiniRoutes.EDITAR_PERFIL) },
                alAbrirAjustes = { navController.navigate(MartiniRoutes.AJUSTES) },
                alAbrirFavoritas = { navegarASeccion(SeccionPrincipal.RECETAS) },
                alAbrirIntereses = { navController.navigate(MartiniRoutes.INTERESTS) },
                alNavegar = { seccion -> navegarASeccion(seccion) }
            )
        }

        composable(MartiniRoutes.EDITAR_PERFIL) {
            EditarPerfil(alVolver = { navController.popBackStack() })
        }

        composable(MartiniRoutes.AJUSTES) {
            AjustesScreen(
                alVolver = { navController.popBackStack() },
                alEditarPerfil = { navController.navigate(MartiniRoutes.EDITAR_PERFIL) },
                alCrearCuenta = { navController.navigate(MartiniRoutes.REGISTER) },
                alSalirDeLaSesion = { volverAlInicio() },
                alNavegar = { seccion -> navegarASeccion(seccion) }
            )
        }

        composable(MartiniRoutes.DETALLE) {
            // Igual que en el curso: el recetaId viaja en la ruta y lo resuelve el ViewModel.
            val modelo: DetalleRecetaViewModel = viewModel()
            val estado by modelo.estado.collectAsState()
            val receta = estado.receta
            if (receta == null) {
                // Si la receta no existe, me salgo del destino como efecto.
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                DetalleRecetaScreen(
                    receta = receta,
                    esFavorita = estado.esFavorita,
                    alVolver = { navController.popBackStack() },
                    alPreparar = { navController.navigate(MartiniRoutes.preparacion(receta.id)) },
                    alAlternarFavorita = modelo::alternarFavorita,
                    alReproducirVideo = { video ->
                        navController.navigate(MartiniRoutes.video(video.youtubeId))
                    }
                )
            }
        }

        composable(MartiniRoutes.PREPARACION) {
            // El avance entre pasos lo lleva el ViewModel; yo solo le paso los avisos.
            val modelo: PreparacionViewModel = viewModel()
            val estado by modelo.estado.collectAsState()
            if (estado.receta == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                PreparacionScreen(
                    estado = estado,
                    alVolver = { navController.popBackStack() },
                    alPasoSiguiente = modelo::pasoSiguiente,
                    alPasoAnterior = modelo::pasoAnterior,
                    alReproducirVideo = { video ->
                        navController.navigate(MartiniRoutes.video(video.youtubeId))
                    }
                )
            }
        }

        composable(MartiniRoutes.VIDEO) {
            // El videoId de la ruta también lo resuelve su ViewModel, no yo.
            val modelo: ReproductorVideoViewModel = viewModel()
            val estado by modelo.estado.collectAsState()
            val video = estado.video
            if (video == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                ReproductorVideoScreen(
                    video = video,
                    contextoReceta = estado.tituloReceta,
                    alVolver = { navController.popBackStack() }
                )
            }
        }
    }
}
