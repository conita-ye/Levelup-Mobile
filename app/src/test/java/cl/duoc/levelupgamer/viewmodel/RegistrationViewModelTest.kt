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
class RegistrationViewModelTest : DescribeSpec({

    val testDispatcher = StandardTestDispatcher()
    val authRepository = mockk<InAuthRepository>()
    val viewModel = RegistrationViewModel(authRepository)

    describe("RegistrationViewModel - Validación de RUN") {
        it("debe validar RUN chileno correcto") {
            viewModel.onChangeRun("12345678-9")
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.runError shouldBe null
            }
        }

        it("debe rechazar RUN inválido") {
            viewModel.onChangeRun("12345678-0")
            viewModel.onChangeNombre("Juan")
            viewModel.onChangeApellidos("Pérez")
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("Password123$")
            viewModel.onChangeContrasenaConfirm("Password123$")
            viewModel.onChangeFechaNacimiento("01/01/1990")
            viewModel.onChangeRegion("Región Metropolitana")
            viewModel.onChangeComuna("Santiago")
            viewModel.onChangeDireccion("Calle 123")
            viewModel.onChangeAceptaTerminos(true)
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.runError shouldNotBe null
            }
        }
    }

    describe("RegistrationViewModel - Validación de Email") {
        it("debe validar email correcto") {
            viewModel.onChangeEmail("test@example.com")
            val state = viewModel.form.value
            state.emailError shouldBe null
        }

        it("debe rechazar email inválido") {
            viewModel.onChangeEmail("email-invalido")
            viewModel.onChangeNombre("Juan")
            viewModel.onChangeApellidos("Pérez")
            viewModel.onChangeRun("12345678-9")
            viewModel.onChangeContrasena("Password123$")
            viewModel.onChangeContrasenaConfirm("Password123$")
            viewModel.onChangeFechaNacimiento("01/01/1990")
            viewModel.onChangeRegion("Región Metropolitana")
            viewModel.onChangeComuna("Santiago")
            viewModel.onChangeDireccion("Calle 123")
            viewModel.onChangeAceptaTerminos(true)
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.emailError shouldNotBe null
            }
        }
    }

    describe("RegistrationViewModel - Validación de Contraseña") {
        it("debe validar que las contraseñas coincidan") {
            viewModel.onChangeContrasena("Password123$")
            viewModel.onChangeContrasenaConfirm("Password123$")
            val state = viewModel.form.value
            state.contrasenaConfirmError shouldBe null
        }

        it("debe rechazar cuando las contraseñas no coinciden") {
            viewModel.onChangeContrasena("Password123$")
            viewModel.onChangeContrasenaConfirm("DifferentPassword123$")
            viewModel.onChangeNombre("Juan")
            viewModel.onChangeApellidos("Pérez")
            viewModel.onChangeRun("12345678-9")
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeFechaNacimiento("01/01/1990")
            viewModel.onChangeRegion("Región Metropolitana")
            viewModel.onChangeComuna("Santiago")
            viewModel.onChangeDireccion("Calle 123")
            viewModel.onChangeAceptaTerminos(true)
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.contrasenaConfirmError shouldNotBe null
            }
        }

        it("debe validar complejidad de contraseña") {
            viewModel.onChangeContrasena("weak")
            viewModel.onChangeContrasenaConfirm("weak")
            viewModel.onChangeNombre("Juan")
            viewModel.onChangeApellidos("Pérez")
            viewModel.onChangeRun("12345678-9")
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeFechaNacimiento("01/01/1990")
            viewModel.onChangeRegion("Región Metropolitana")
            viewModel.onChangeComuna("Santiago")
            viewModel.onChangeDireccion("Calle 123")
            viewModel.onChangeAceptaTerminos(true)
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.contrasenaError shouldNotBe null
            }
        }
    }

    describe("RegistrationViewModel - Registro Exitoso") {
        it("debe registrar usuario exitosamente con datos válidos") {
            val usuarioMock = cl.duoc.levelupgamer.model.Usuario(
                id = 1L,
                nombre = "Juan",
                email = "test@example.com"
            )
            coEvery { 
                authRepository.registrar(
                    any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
                ) 
            } returns usuarioMock
            
            viewModel.onChangeNombre("Juan")
            viewModel.onChangeApellidos("Pérez")
            viewModel.onChangeRun("12345678-9")
            viewModel.onChangeEmail("test@example.com")
            viewModel.onChangeContrasena("Password123$")
            viewModel.onChangeContrasenaConfirm("Password123$")
            viewModel.onChangeFechaNacimiento("01/01/1990")
            viewModel.onChangeRegion("Región Metropolitana")
            viewModel.onChangeComuna("Santiago")
            viewModel.onChangeDireccion("Calle 123")
            viewModel.onChangeAceptaTerminos(true)
            viewModel.registrar()
            
            runTest(testDispatcher) {
                testDispatcher.scheduler.advanceUntilIdle()
                val state = viewModel.form.value
                state.isSuccess shouldBe true
                state.error shouldBe null
                coVerify(exactly = 1) { 
                    authRepository.registrar(
                        any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
                    ) 
                }
            }
        }
    }
})
