package cl.duoc.levelupgamer.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.navigation.compose.NavHost
import androidx.compose.material3.*
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.levelupgamer.model.repository.CarritoRepository
import cl.duoc.levelupgamer.model.repository.InAuthRepository
import cl.duoc.levelupgamer.model.repository.MockUsuarioRepository
import cl.duoc.levelupgamer.model.repository.PedidoRepository
import cl.duoc.levelupgamer.model.repository.UsuarioRepository
import cl.duoc.levelupgamer.ui.CatalogScreen
import cl.duoc.levelupgamer.ui.HomeScreen
import cl.duoc.levelupgamer.ui.BlogsScreen
import cl.duoc.levelupgamer.ui.BlogDetailScreen
import cl.duoc.levelupgamer.ui.ChangePasswordScreen
import cl.duoc.levelupgamer.ui.EditProfileScreen
import cl.duoc.levelupgamer.ui.LoginScreen
import cl.duoc.levelupgamer.ui.ProductDetailScreen
import cl.duoc.levelupgamer.ui.ProfileScreen
import cl.duoc.levelupgamer.ui.RegistrationScreen
import cl.duoc.levelupgamer.ui.ShoppingCartScreen
import cl.duoc.levelupgamer.ui.PaymentScreen
import cl.duoc.levelupgamer.viewmodel.CarritoViewModel
import cl.duoc.levelupgamer.viewmodel.CarritoViewModelFactory
import cl.duoc.levelupgamer.viewmodel.ChangePasswordViewModel
import cl.duoc.levelupgamer.viewmodel.ChangePasswordViewModelFactory
import cl.duoc.levelupgamer.viewmodel.LoginViewModel
import cl.duoc.levelupgamer.viewmodel.LoginViewModelFactory
import cl.duoc.levelupgamer.viewmodel.ProductoViewModel
import cl.duoc.levelupgamer.viewmodel.BlogViewModel
import cl.duoc.levelupgamer.viewmodel.RegistrationViewModel
import cl.duoc.levelupgamer.viewmodel.RegistrationViewModelFactory
import cl.duoc.levelupgamer.util.NetworkErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import android.app.Activity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelUpNavHost(
    productosVm: ProductoViewModel,
    usuarioRepository: InAuthRepository,
    carritoRepository: CarritoRepository,
    pedidoRepository: PedidoRepository,
    blogRepository: cl.duoc.levelupgamer.model.repository.BlogRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val usuarioActual by usuarioRepository.usuarioActual.collectAsState(initial = null)
    val defaultSessionFlow = remember { MutableStateFlow(false) }
    val sesionActivaFlow: StateFlow<Boolean> = when (usuarioRepository) {
        is UsuarioRepository -> usuarioRepository.sesionActiva
        is MockUsuarioRepository -> usuarioRepository.sesionActiva
        else -> defaultSessionFlow
    }
    val isSessionActive by sesionActivaFlow.collectAsState()
    val carritoVm: CarritoViewModel? = usuarioActual?.let { usuario ->
        viewModel(
            key = "carrito_vm_${usuario.id}",
            factory = CarritoViewModelFactory(
                repo = carritoRepository,
                pedidoRepository = pedidoRepository,
                usuarioRepository = usuarioRepository,
                usuarioId = usuario.id
            )
        )
    }
    var profileImageUri by remember(usuarioActual?.id) {
        mutableStateOf(usuarioActual?.fotoPerfilUrl?.let { Uri.parse(it) })
    }
    var profileUpdateError by remember(usuarioActual?.id) { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val productosLoading by productosVm.isSyncing.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val cartItems = carritoVm?.let { vm ->
        val items by vm.items.collectAsState()
        items
    } ?: emptyList()
    val cartItemCount = cartItems.sumOf { it.cantidad }

    Scaffold(
        bottomBar = {


            val show = currentRoute == AppScreen.Catalog.route || currentRoute == AppScreen.Home.route || currentRoute == AppScreen.Blogs.route || currentRoute == AppScreen.Cart.route
            if (show) {
                NavigationBar {
                    val items = listOf(
                        AppScreen.Home to Pair(Icons.Default.Home, "Inicio"),
                        AppScreen.Catalog to Pair(Icons.Default.Store, "Tienda"),
                        AppScreen.Blogs to Pair(Icons.AutoMirrored.Filled.Article, "Blogs"),
                        AppScreen.Cart to Pair(Icons.Default.ShoppingCart, "Carrito")
                    )
                    items.forEach { (screen, iconAndLabel) ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                if (screen == AppScreen.Cart && cartItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(
                                                    text = if (cartItemCount > 99) "99+" else cartItemCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(iconAndLabel.first, contentDescription = iconAndLabel.second)
                                    }
                                } else {
                                    Icon(iconAndLabel.first, contentDescription = iconAndLabel.second)
                                }
                            },
                            label = { Text(iconAndLabel.second) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Splash.route,
            modifier = modifier.padding(innerPadding)
        ) {
        composable(AppScreen.Splash.route) {


            SplashScreen(
                onTimeout = {
                    coroutineScope.launch {
                        try {
                            (usuarioRepository as? UsuarioRepository)?.refreshPerfil()
                                ?: (usuarioRepository as? MockUsuarioRepository)?.refreshPerfil()
                        } catch (_: Exception) {

                        }
                        val destination = if (usuarioRepository.usuarioActual.value != null) {
                            AppScreen.Home.route
                        } else {
                            AppScreen.Login.route
                        }
                        navController.navigate(destination) {
                            popUpTo(AppScreen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(AppScreen.Login.route) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModelFactory(usuarioRepository))
            LoginScreen(
                vm = vm,
                onRegisterClick = { navController.navigate(AppScreen.Register.route) },
                onLoggedIn = {
                    navController.navigate(AppScreen.Home.route) {
                        popUpTo(AppScreen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppScreen.Register.route) {
            val vm: RegistrationViewModel = viewModel(factory = RegistrationViewModelFactory(usuarioRepository))
            RegistrationScreen(
                vm = vm,
                onRegistered = { navController.popBackStack() },
                onGoToLogin = { navController.popBackStack() }
            )
        }
        composable(AppScreen.Catalog.route) {
            val productos by productosVm.productos.collectAsState()
            val context = LocalContext.current


            BackHandler(enabled = isSessionActive) {
                (context as? Activity)?.finish()
            }
            CatalogScreen(
                products = productos,
                isLoading = productosLoading,
                onProductClick = { producto -> navController.navigate(AppScreen.ProductDetail.createRoute(producto.id)) },
                onAddToCart = { producto ->
                    val vm = carritoVm
                    if (vm != null) {
                        vm.agregar(productoId = producto.id)
                    } else {
                        navController.navigate(AppScreen.Login.route) {
                            popUpTo(AppScreen.Login.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(AppScreen.Home.route) {
            val productos by productosVm.productos.collectAsState()
            val blogVm: BlogViewModel = viewModel(factory = BlogViewModel.Factory(blogRepository))
            val blogs by blogVm.blogs.collectAsState()
            val featuredBlogs = remember(blogs) {
                val prioritized = blogs.filter { it.featured }
                (if (prioritized.isNotEmpty()) prioritized else blogs).take(4)
            }
            // Códigos válidos del backend según ProductDataInitializer
            val codigosValidosBackend = remember {
                setOf(
                    "JM001", "JM002", // Juegos de Mesa
                    "AC001", "AC002", // Accesorios
                    "CO001", // Consolas
                    "CG001", // Computadores Gamers
                    "SG001", // Sillas Gamers
                    "MS001", // Mouse
                    "MP001", // Mousepad
                    "PP001", // Poleras Personalizadas
                    "KB-RGB-001", "HS-7.1-002", "PS5-CTRL-005", "KIT-STREAM-008", "MON-144-004", // Accesorios adicionales
                    "CH-PRO-003", // Sillas Gamers adicionales
                    "PC-RTX-006", // Computadores Gamers adicionales
                    "MOU-RGB-007", // Mouse adicionales
                    "PG001" // Polerones Gamers Personalizados
                )
            }
            val productosDestacadosFiltrados = remember(productos) {
                productos.filter { it.codigo in codigosValidosBackend }.take(6)
            }
            HomeScreen(
                productosDestacados = productosDestacadosFiltrados,
                blogsDestacados = featuredBlogs,
                totalProductos = productos.size,
                puntosUsuario = usuarioActual?.puntos ?: 0,
                productosEnCarrito = cartItemCount,
                onProductClick = { producto -> navController.navigate(AppScreen.ProductDetail.createRoute(producto.id)) },
                onBlogClick = { blog -> navController.navigate(AppScreen.BlogDetail.createRoute(blog.id)) },
                onProfileClick = {
                    profileUpdateError = null
                    navController.navigate(AppScreen.Profile.route)
                },
                onAddToCart = { producto ->
                    val vm = carritoVm
                    if (vm != null) {
                        vm.agregar(productoId = producto.id)
                    } else {
                        navController.navigate(AppScreen.Login.route) {
                            popUpTo(AppScreen.Login.route) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(AppScreen.Profile.route) {
            val usuario = usuarioActual
            if (usuario == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppScreen.Login.route) {
                        popUpTo(AppScreen.Home.route) { inclusive = true }
                    }
                }
            } else {
                ProfileScreen(
                    user = usuario,
                    imageUri = profileImageUri,
                    onImageUriChange = { profileImageUri = it },
                    onEditClick = {
                        profileUpdateError = null
                        navController.navigate(AppScreen.EditProfile.route)
                    },
                    onLogoutClick = {
                        coroutineScope.launch {
                            usuarioRepository.cerrarSesion()
                            profileImageUri = null
                            profileUpdateError = null
                            navController.navigate(AppScreen.Login.route) {
                                popUpTo(AppScreen.Home.route) { inclusive = true }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
        composable(AppScreen.Blogs.route) {
            val blogVm: BlogViewModel = viewModel(factory = BlogViewModel.Factory(blogRepository))
            val blogs by blogVm.blogs.collectAsState()
            BlogsScreen(blogs = blogs, onBlogClick = { b -> navController.navigate(AppScreen.BlogDetail.createRoute(b.id)) })
        }
        composable(
            route = AppScreen.BlogDetail.route,
            arguments = listOf(navArgument("blogId") { type = NavType.LongType })
        ) { entry ->
            val blogVm: BlogViewModel = viewModel(factory = BlogViewModel.Factory(blogRepository))
            val blogs by blogVm.blogs.collectAsState()
            val loadingBlogs by blogVm.loading.collectAsState()
            val blogError by blogVm.error.collectAsState()
            val blogId = entry.arguments?.getLong("blogId")
            val blog = blogs.firstOrNull { it.id == blogId }
            when {
                blog != null -> {
                val detailVm: cl.duoc.levelupgamer.viewmodel.BlogDetailViewModel = viewModel(
                    factory = cl.duoc.levelupgamer.viewmodel.BlogDetailViewModel.Factory(
                        repo = blogRepository,
                        blogId = blog.id
                    )
                )
                BlogDetailScreen(blog = blog, detailVm = detailVm, onBack = { navController.popBackStack() })
                }
                loadingBlogs -> {
                    BlogDetailLoadingState(onBack = { navController.popBackStack() })
                }
                blogError != null || blogs.isEmpty() -> {
                    BlogDetailErrorState(
                        message = blogError ?: "No se encontró el blog solicitado",
                        onBack = { navController.popBackStack() }
                    )
                }
                else -> {
                    BlogDetailLoadingState(onBack = { navController.popBackStack() })
                }
            }
        }
        composable(AppScreen.EditProfile.route) {
            val usuario = usuarioActual
            if (usuario == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppScreen.Login.route) {
                        popUpTo(AppScreen.Login.route) { inclusive = true }
                    }
                }
            } else {
                EditProfileScreen(
                    user = usuario,
                    onBackClick = { navController.popBackStack() },
                    onChangePasswordClick = { navController.navigate(AppScreen.ChangePassword.route) },
                    onSaveChanges = { newName, newEmail ->
                        profileUpdateError = null
                        coroutineScope.launch {
                            try {
                                usuarioRepository.actualizarPerfil(newName, newEmail)
                                navController.popBackStack()
                            } catch (t: IllegalArgumentException) {
                                    profileUpdateError = NetworkErrorMapper.map(t)
                                } catch (t: IllegalStateException) {
                                    profileUpdateError = NetworkErrorMapper.map(t)
                                }
                        }
                    },
                    errorMessage = profileUpdateError
                )
            }
        }
        composable(AppScreen.ChangePassword.route) {
            if (usuarioActual == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppScreen.Login.route) {
                        popUpTo(AppScreen.Login.route) { inclusive = true }
                    }
                }
            } else {
                val vm: ChangePasswordViewModel = viewModel(factory = ChangePasswordViewModelFactory(usuarioRepository))
                ChangePasswordScreen(
                    vm = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = AppScreen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { entry ->
            val productos by productosVm.productos.collectAsState()
            val productId = entry.arguments?.getLong("productId")
            val product = productos.firstOrNull { it.id == productId }
            if (product != null) {
                ProductDetailScreen(
                    producto = product,
                    onBackClick = { navController.popBackStack() },
                    onAddToCart = {
                        if (carritoVm != null) {
                            carritoVm.agregar(productoId = it.id)
                            true
                        } else {
                            navController.navigate(AppScreen.Login.route) {
                                popUpTo(AppScreen.Login.route) { inclusive = true }
                            }
                            false
                        }
                    },
                    onGoToCart = { navController.navigate(AppScreen.Cart.route) }
                )
            } else {
                navController.popBackStack()
            }
        }
        composable(AppScreen.Cart.route) {
            val vm = carritoVm
            if (vm == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppScreen.Login.route) {
                        popUpTo(AppScreen.Login.route) { inclusive = true }
                    }
                }
            } else {
                val usuario = usuarioActual
                val items by vm.items.collectAsState()
                val checkoutState by vm.checkoutState.collectAsState()
                val readOnly by vm.readOnly.collectAsState()
                val error by vm.error.collectAsState()
                ShoppingCartScreen(
                    items = items,
                    initialAddress = usuario?.direccion,
                    checkoutState = checkoutState,
                    readOnly = readOnly,
                    errorMessage = error,
                    onChangeQuantity = { itemId, newQuantity ->
                        if (newQuantity >= 1) {
                            vm.actualizarCantidad(itemId, newQuantity)
                        }
                    },
                    onRemoveItem = vm::eliminar,
                    onCheckout = { total, direccion, notas ->
                        vm.realizarCheckout(total, direccion, notas)
                    },
                    onCheckoutStateConsumed = vm::consumirResultadoCheckout,
                    onCheckoutSuccess = {
                        navController.popBackStack()
                    },
                    onGoToPayment = { navController.navigate(AppScreen.Payment.route) },
                    onExploreCatalog = {
                        navController.navigate(AppScreen.Catalog.route) {
                            launchSingleTop = true
                        }
                    },
                    onRetrySync = { vm.sincronizarCarrito() }
                )
            }
        }
        composable(AppScreen.Payment.route) {
            val vm = carritoVm
            if (vm == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppScreen.Login.route) {
                        popUpTo(AppScreen.Login.route) { inclusive = true }
                    }
                }
            } else {
                val usuario = usuarioActual
                val items by vm.items.collectAsState()
                val checkoutState by vm.checkoutState.collectAsState()
                PaymentScreen(
                    items = items,
                    initialAddress = usuario?.direccion,
                    checkoutState = checkoutState,
                    onBack = { navController.popBackStack() },
                    onCheckout = { total, direccion, notas ->
                        vm.realizarCheckout(total, direccion, notas)
                    },
                    onCheckoutStateConsumed = vm::consumirResultadoCheckout,
                    onCheckoutSuccess = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
    }
}

@Composable
private fun BlogDetailLoadingState(onBack: () -> Unit) {
    BlogDetailScaffoldWrapper(onBack = onBack) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun BlogDetailErrorState(message: String, onBack: () -> Unit) {
    BlogDetailScaffoldWrapper(onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack) {
                Text("Volver")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlogDetailScaffoldWrapper(
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Blog") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        content = content
    )
}

