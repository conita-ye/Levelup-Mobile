package cl.duoc.levelupgamer.model.repository

import cl.duoc.levelupgamer.data.session.TokenSession
import cl.duoc.levelupgamer.data.session.TokenStore
import cl.duoc.levelupgamer.model.Usuario
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun TokenSession.hasValidTokens(): Boolean =
    !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()

class MockUsuarioRepository(
    private val tokenStore: TokenStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : InAuthRepository {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    override val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()
    val sesionActiva: StateFlow<Boolean> = tokenStore.sessionFlow
        .map { it.hasValidTokens() }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = tokenStore.currentSession().hasValidTokens()
        )

    private val usuariosMock = mapOf(
        "admin@gmail.com" to Pair("admin123", Usuario(
            id = 1,
            run = "111111111",
            nombre = "Admin",
            apellido = "User",
            email = "admin@gmail.com",
            rol = "ADMINISTRADOR",
            fechaNacimiento = "1990-01-01",
            region = "Metropolitana",
            comuna = "Santiago",
            direccion = "Av. Principal 100",
            puntos = 1000
        )),
        "cliente@gmail.com" to Pair("cliente123", Usuario(
            id = 2,
            run = "222222222",
            nombre = "Cliente",
            apellido = "Leal",
            email = "cliente@gmail.com",
            rol = "CLIENTE",
            fechaNacimiento = "1995-05-10",
            region = "Valparaíso",
            comuna = "Valparaíso",
            direccion = "Calle Comercial 456",
            puntos = 50
        )),
        "coni123@gmail.com" to Pair("Coni123", Usuario(
            id = 3,
            run = "333333333",
            nombre = "Coni",
            apellido = "Ye",
            email = "coni123@gmail.com",
            rol = "CLIENTE",
            fechaNacimiento = "2000-10-20",
            region = "Metropolitana",
            comuna = "Santiago",
            direccion = "Av. Principal 123",
            puntos = 150
        )),
        "vendedor@gmail.com" to Pair("vendedor123", Usuario(
            id = 4,
            run = "444444444",
            nombre = "Vendedor",
            apellido = "Demo",
            email = "vendedor@gmail.com",
            rol = "VENDEDOR",
            fechaNacimiento = "1992-03-15",
            region = "Biobío",
            comuna = "Concepción",
            direccion = "Calle Comercio 123",
            puntos = 0
        ))
    )

    private var nextUserId = 5L
    private val usuariosRegistrados = usuariosMock.toMutableMap()

    init {
        scope.launch { restoreSessionIfPossible() }
    }

    override suspend fun iniciarSesion(email: String, contrasena: String): Usuario = withContext(ioDispatcher) {
        delay(300)
        
        val usuarioData = usuariosRegistrados[email.lowercase()]
        
        if (usuarioData == null || usuarioData.first != contrasena) {
            throw IllegalArgumentException("Credenciales inválidas")
        }

        val usuario = usuarioData.second

        val tokenSession = TokenSession(
            accessToken = "mock_access_token_${usuario.id}",
            refreshToken = "mock_refresh_token_${usuario.id}",
            userId = usuario.id,
            email = usuario.email,
            role = usuario.rol
        )

        tokenStore.persistSession(tokenSession)
        _usuarioActual.value = usuario
        usuario
    }

    override suspend fun registrar(
        run: String,
        nombre: String,
        apellidos: String,
        correo: String,
        contrasena: String,
        fechaNacimiento: String,
        region: String,
        comuna: String,
        direccion: String,
        codigoReferido: String?
    ): Usuario = withContext(ioDispatcher) {
        delay(300)

        val emailLower = correo.lowercase()
        if (usuariosRegistrados.containsKey(emailLower)) {
            throw IllegalArgumentException("El correo ya está registrado")
        }

        val nuevoUsuario = Usuario(
            id = nextUserId++,
            run = run,
            nombre = nombre,
            apellido = apellidos,
            email = correo,
            rol = "CLIENTE",
            fechaNacimiento = fechaNacimiento,
            region = region,
            comuna = comuna,
            direccion = direccion,
            puntos = 0
        )

        usuariosRegistrados[emailLower] = Pair(contrasena, nuevoUsuario)

        val tokenSession = TokenSession(
            accessToken = "mock_access_token_${nuevoUsuario.id}",
            refreshToken = "mock_refresh_token_${nuevoUsuario.id}",
            userId = nuevoUsuario.id,
            email = nuevoUsuario.email,
            role = nuevoUsuario.rol
        )

        tokenStore.persistSession(tokenSession)
        _usuarioActual.value = nuevoUsuario
        nuevoUsuario
    }

    override suspend fun cerrarSesion() {
        tokenStore.clear()
        _usuarioActual.value = null
    }

    override suspend fun actualizarPerfil(nombre: String, email: String) = withContext(ioDispatcher) {
        delay(200)
        val actual = _usuarioActual.value ?: throw IllegalStateException("No hay un usuario logueado")
        val sanitizedName = nombre.trim()
        val sanitizedEmail = email.trim()
        
        require(sanitizedName.isNotEmpty()) { "El nombre no puede estar vacío" }
        require(sanitizedEmail.isNotEmpty()) { "El correo no puede estar vacío" }

        val usuarioActualizado = actual.copy(
            nombre = sanitizedName,
            email = sanitizedEmail
        )

        usuariosRegistrados[sanitizedEmail.lowercase()]?.let { (pass, _) ->
            usuariosRegistrados[sanitizedEmail.lowercase()] = Pair(pass, usuarioActualizado)
        }

        _usuarioActual.value = usuarioActualizado
        
        tokenStore.persistSession(
            tokenStore.currentSession().copy(email = sanitizedEmail)
        )
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String) = withContext(ioDispatcher) {
        delay(200)
        val actual = _usuarioActual.value ?: throw IllegalStateException("No hay un usuario logueado")
        
        val usuarioData = usuariosRegistrados[actual.email.lowercase()]
            ?: throw IllegalStateException("Usuario no encontrado")
        
        if (usuarioData.first != currentPassword) {
            throw IllegalArgumentException("La contraseña actual es incorrecta")
        }

        require(newPassword.length >= 6) { "La nueva contraseña debe tener al menos 6 caracteres" }

        usuariosRegistrados[actual.email.lowercase()] = Pair(newPassword, actual)
    }

    suspend fun refreshPerfil() {
        restoreSessionIfPossible()
    }

    private suspend fun restoreSessionIfPossible() {
        val session = tokenStore.currentSession()
        val userId = session.userId ?: return
        
        val usuario = usuariosRegistrados.values.find { it.second.id == userId }?.second
        if (usuario != null) {
            _usuarioActual.value = usuario
        } else {
            tokenStore.clear()
            _usuarioActual.value = null
        }
    }
}
