package cl.duoc.levelupgamer.viewmodel

import cl.duoc.levelupgamer.model.repository.InAuthRepository
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : DescribeSpec({

    val testDispatcher = StandardTestDispatcher()
    val authRepository = mockk<InAuthRepository>()
    val viewModel = LoginViewModel(authRepository)

    describe("LoginViewModel - Validación de Email") {
        it("debe validar email correcto") {
            viewModel.onChangeEmail("test@example.com")
            val state = viewModel.form.value
            state.emailError shouldBe null
        }

        it("debe rechazar email inválido") {
            viewModel.onChangeEmail("email-invalido")
            viewModel.iniciarSesion()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.emailError shouldNotBe null
                state.emailError shouldBe "El email no es válido"
            }
        }
    }

    describe("LoginViewModel - Inicio de Sesión") {
        it("debe iniciar sesión exitosamente con credenciales válidas") {
            val usuarioMock = cl.duoc.levelupgamer.model.Usuario(
                id = 1L,
                nombre = "Test",
                email = "test@example.com"
            )
            coEvery { authRepository.iniciarSesion(any(), any()) } returns usuarioMock
            
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("password123")
            viewModel.iniciarSesion()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.isSuccess shouldBe true
                state.error shouldBe null
                coVerify(exactly = 1) { authRepository.iniciarSesion("test@example.com", "password123") }
            }
        }

        it("debe mostrar error cuando las credenciales son inválidas") {
            coEvery { authRepository.iniciarSesion(any(), any()) } throws Exception("Credenciales inválidas")
            
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("wrongpassword")
            viewModel.iniciarSesion()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.isSuccess shouldBe false
                state.error shouldNotBe null
            }
        }

        it("debe validar que la contraseña no esté vacía") {
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("")
            viewModel.iniciarSesion()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.contrasenaError shouldNotBe null
                state.contrasenaError shouldBe "Ingresa tu contraseña"
            }
        }
    }

    describe("LoginViewModel - Limpieza de Formulario") {
        it("debe limpiar el formulario correctamente") {
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("password123")
            viewModel.limpiarFormulario()
            
            val state = viewModel.form.value
            state.email shouldBe ""
            state.contrasena shouldBe ""
            state.emailError shouldBe null
            state.contrasenaError shouldBe null
        }
    }
})
