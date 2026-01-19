package cl.duoc.levelupgamer.di

import android.content.Context
import cl.duoc.levelupgamer.data.remote.network.NetworkModule
import cl.duoc.levelupgamer.data.session.SecureTokenStore
import cl.duoc.levelupgamer.data.session.TokenStore
import cl.duoc.levelupgamer.model.local.AppDatabase
import cl.duoc.levelupgamer.model.repository.CarritoRepository
import cl.duoc.levelupgamer.model.repository.GamificacionRepository
import cl.duoc.levelupgamer.model.repository.PedidoRepository
import cl.duoc.levelupgamer.model.repository.ProductoRepository
import cl.duoc.levelupgamer.model.repository.InAuthRepository
import cl.duoc.levelupgamer.model.repository.MockUsuarioRepository
import cl.duoc.levelupgamer.model.repository.UsuarioRepository

typealias AuthRepository = InAuthRepository

@Suppress("unused", "UNUSED_PARAMETER", "MemberVisibilityCanBePrivate")
class ServiceLocator private constructor(context: Context) {

    private val appContext = context.applicationContext

    private val databaseInternal: AppDatabase by lazy { AppDatabase.get(appContext) }
    private val tokenStoreInternal: TokenStore by lazy { SecureTokenStore(appContext) }

    // URL del backend Java en la nube - Se sobrescribe con BuildConfig.API_BASE_URL o variable de entorno
    // URL actual: EC2 instance (ec2-52-71-241-196.compute-1.amazonaws.com:8081)
    // IMPORTANTE: No incluir /api/v1 aquí, ya está incluido en las rutas de LevelUpApi.kt
    private val apiBaseUrl: String by lazy { readBuildConfigString(appContext, "API_BASE_URL", "http://ec2-52-71-241-196.compute-1.amazonaws.com:8081/") }
    private val isDebug: Boolean by lazy { readBuildConfigBoolean(appContext, "DEBUG", false) }
    private val isOfflineMode: Boolean by lazy { readBuildConfigBoolean(appContext, "OFFLINE_MODE", false) }

    private val networkModule: NetworkModule by lazy { NetworkModule(tokenStoreInternal, apiBaseUrl, isDebug) }

    val database: AppDatabase
        get() = databaseInternal

    val tokenStore: TokenStore
        get() = tokenStoreInternal

    val usuarioRepository: InAuthRepository by lazy {
        if (isOfflineMode) {
            MockUsuarioRepository(tokenStore = tokenStoreInternal)
        } else {
            UsuarioRepository(
                authApi = networkModule.authApi,
                secureApi = networkModule.securedApi,
                tokenStore = tokenStoreInternal
            )
        }
    }

    val productoRepository: ProductoRepository by lazy {
        ProductoRepository(
            dao = databaseInternal.productoDao(),
            securedApi = if (isOfflineMode) null else networkModule.securedApi,
            publicApi = if (isOfflineMode) null else networkModule.authApi,
            isOfflineMode = isOfflineMode
        )
    }

    val carritoRepository: CarritoRepository by lazy {
        CarritoRepository(
            dao = databaseInternal.carritoItemDao(),
            productoDao = databaseInternal.productoDao(),
            api = if (isOfflineMode) null else networkModule.securedApi,
            isOfflineMode = isOfflineMode
        )
    }

    val pedidoRepository: PedidoRepository by lazy {
        PedidoRepository(
            api = if (isOfflineMode) null else networkModule.securedApi,
            isOfflineMode = isOfflineMode
        )
    }

    val gamificacionRepository: GamificacionRepository by lazy {
        GamificacionRepository(api = networkModule.securedApi)
    }

    val blogRepository: cl.duoc.levelupgamer.model.repository.BlogRepository by lazy {
        cl.duoc.levelupgamer.model.repository.BlogRepository(
            api = if (isOfflineMode) null else networkModule.authApi,
            isOfflineMode = isOfflineMode
        )
    }

    companion object {
        @Volatile
        private var instance: ServiceLocator? = null

        fun get(context: Context): ServiceLocator = instance ?: synchronized(this) {
            instance ?: ServiceLocator(context).also { instance = it }
        }

        private fun readBuildConfigString(context: Context, fieldName: String, default: String): String {
            return try {
                val clazz = Class.forName("${context.packageName}.BuildConfig")
                val field = clazz.getDeclaredField(fieldName)
                field.get(null) as? String ?: default
            } catch (_: Throwable) {
                    default
                }
        }

        private fun readBuildConfigBoolean(context: Context, fieldName: String, default: Boolean): Boolean {
            return try {
                val clazz = Class.forName("${context.packageName}.BuildConfig")
                val field = clazz.getDeclaredField(fieldName)
                field.getBoolean(null)
                } catch (_: Throwable) {
                    default
            }
        }
    }
}
