package cl.duoc.levelupgamer.repository

import cl.duoc.levelupgamer.data.remote.api.LevelUpApi
import cl.duoc.levelupgamer.data.remote.dto.carrito.CarritoDto
import cl.duoc.levelupgamer.data.remote.dto.carrito.CarritoItemDto
import cl.duoc.levelupgamer.model.local.CarritoItemEntity
import cl.duoc.levelupgamer.model.local.dao.CarritoItemDao
import cl.duoc.levelupgamer.model.Producto
import cl.duoc.levelupgamer.model.local.dao.ProductoDao
import cl.duoc.levelupgamer.model.repository.CarritoRepository
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoRepositoryTest : DescribeSpec({

    val testDispatcher = StandardTestDispatcher()
    val carritoDao = mockk<CarritoItemDao>()
    val productoDao = mockk<ProductoDao>()
    val api = mockk<LevelUpApi>()

    describe("CarritoRepository - Modo Offline") {
        val repository = CarritoRepository(
            dao = carritoDao,
            productoDao = productoDao,
            api = null,
            isOfflineMode = true,
            ioDispatcher = testDispatcher
        )

        it("debe agregar producto al carrito en modo offline") {
            val producto = Producto(
                id = 1L,
                codigo = "PROD001",
                nombre = "Producto Test",
                descripcion = "Descripción",
                precio = 10000.0,
                stock = 10,
                categoria = "Categoria",
                imageUrl = "",
                gallery = emptyList()
            )

            coEvery { productoDao.obtenerPorId(1L) } returns producto
            coEvery { carritoDao.obtenerPorUsuarioYProducto(1L, 1L) } returns null
            coEvery { carritoDao.insertar(any<CarritoItemEntity>()) } returns 1L

            runTest(testDispatcher) {
                repository.agregar(usuarioId = 1L, productoId = 1L, cantidad = 1)
                testDispatcher.scheduler.advanceUntilIdle()
                
                coVerify(exactly = 1) { carritoDao.insertar(any<CarritoItemEntity>()) }
            }
        }

        it("debe actualizar cantidad si el producto ya existe en el carrito") {
            val producto = Producto(
                id = 1L,
                codigo = "PROD001",
                nombre = "Producto Test",
                descripcion = "Descripción",
                precio = 10000.0,
                stock = 10,
                categoria = "Categoria",
                imageUrl = "",
                gallery = emptyList()
            )

            val itemExistente = CarritoItemEntity(
                id = 1L,
                usuarioId = 1L,
                productoId = 1L,
                cantidad = 2,
                unitPrice = 10000.0,
                nombre = "Producto Test",
                descripcion = "Descripción",
                codigo = "PROD001",
                imageUrl = "",
                categoria = "Categoria",
                gallery = emptyList()
            )

            coEvery { productoDao.obtenerPorId(1L) } returns producto
            coEvery { carritoDao.obtenerPorUsuarioYProducto(1L, 1L) } returns itemExistente
            coEvery { carritoDao.actualizar(any<CarritoItemEntity>()) } returns Unit

            runTest(testDispatcher) {
                repository.agregar(usuarioId = 1L, productoId = 1L, cantidad = 1)
                testDispatcher.scheduler.advanceUntilIdle()
                
                coVerify(exactly = 1) { carritoDao.actualizar(any()) }
            }
        }

        it("debe limpiar el carrito en modo offline") {
            coEvery { carritoDao.eliminarPorUsuario(1L) } returns Unit

            runTest(testDispatcher) {
                repository.limpiarCarrito(usuarioId = 1L)
                testDispatcher.scheduler.advanceUntilIdle()
                
                coVerify(exactly = 1) { carritoDao.eliminarPorUsuario(1L) }
            }
        }
    }

    describe("CarritoRepository - Modo Online") {
        val repository = CarritoRepository(
            dao = carritoDao,
            productoDao = productoDao,
            api = api,
            isOfflineMode = false,
            ioDispatcher = testDispatcher
        )

        it("debe agregar producto al carrito sincronizando con API") {
            val carritoDto = CarritoDto(
                userId = 1L,
                items = listOf(
                    CarritoItemDto(
                        id = 1L,
                        productId = 1L,
                        quantity = 1,
                        unitPrice = 10000.0,
                        product = null
                    )
                ),
                total = 10000.0
            )

            coEvery { api.addToCart(1L, 1L, 1) } returns carritoDto
            coEvery { productoDao.obtenerPorIds(any()) } returns emptyList()
            coEvery { carritoDao.reemplazarCarrito(any(), any()) } returns Unit
            coEvery { carritoDao.eliminarPorUsuario(any()) } returns Unit

            runTest(testDispatcher) {
                repository.agregar(usuarioId = 1L, productoId = 1L, cantidad = 1)
                testDispatcher.scheduler.advanceUntilIdle()
                
                coVerify(exactly = 1) { api.addToCart(1L, 1L, 1) }
                coVerify(exactly = 1) { carritoDao.reemplazarCarrito(any(), any()) }
            }
        }

        it("debe observar carrito correctamente") {
            val items = listOf(
                CarritoItemEntity(
                    id = 1L,
                    usuarioId = 1L,
                    productoId = 1L,
                    cantidad = 1,
                    unitPrice = 10000.0,
                    nombre = "Producto Test",
                    descripcion = "Descripción",
                    codigo = "PROD001",
                    imageUrl = "",
                    categoria = "Categoria",
                    gallery = emptyList()
                )
            )

            every { carritoDao.observarPorUsuario(1L) } returns flowOf(items)

            val flow = repository.observarCarrito(usuarioId = 1L)
            flow shouldNotBe null
        }
    }

    describe("CarritoRepository - Validaciones") {
        val repository = CarritoRepository(
            dao = carritoDao,
            productoDao = productoDao,
            api = null,
            isOfflineMode = true,
            ioDispatcher = testDispatcher
        )

        it("debe lanzar excepción si la cantidad es menor o igual a cero") {
            runTest(testDispatcher) {
                try {
                    repository.agregar(usuarioId = 1L, productoId = 1L, cantidad = 0)
                    testDispatcher.scheduler.advanceUntilIdle()
                    false shouldBe true
                } catch (e: IllegalArgumentException) {
                    e.message shouldBe "La cantidad debe ser mayor a cero"
                }
            }
        }

        it("debe lanzar excepción si el producto no existe") {
            coEvery { productoDao.obtenerPorId(999L) } returns null

            runTest(testDispatcher) {
                try {
                    repository.agregar(usuarioId = 1L, productoId = 999L, cantidad = 1)
                    testDispatcher.scheduler.advanceUntilIdle()
                    false shouldBe true
                } catch (e: IllegalArgumentException) {
                    e.message shouldBe "Producto no encontrado"
                }
            }
        }
    }
})
