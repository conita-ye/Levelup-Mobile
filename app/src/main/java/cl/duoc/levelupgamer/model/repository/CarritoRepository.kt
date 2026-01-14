package cl.duoc.levelupgamer.model.repository

import cl.duoc.levelupgamer.data.remote.api.LevelUpApi
import cl.duoc.levelupgamer.data.remote.dto.carrito.CarritoDto
import cl.duoc.levelupgamer.data.remote.mapper.toEntities
import cl.duoc.levelupgamer.model.local.CarritoItemEntity
import cl.duoc.levelupgamer.model.local.dao.CarritoItemDao
import cl.duoc.levelupgamer.model.Producto
import cl.duoc.levelupgamer.model.local.dao.ProductoDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CarritoRepository(
    private val dao: CarritoItemDao,
    private val productoDao: ProductoDao,
    private val api: LevelUpApi?,
    private val isOfflineMode: Boolean = false,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    fun observarCarrito(usuarioId: Long): Flow<List<CarritoItemEntity>> = dao.observarPorUsuario(usuarioId)

    suspend fun sincronizarCarrito(usuarioId: Long) = withContext(ioDispatcher) {
        if (isOfflineMode) {
            return@withContext
        }
        val remoto = api?.getCart(usuarioId) ?: return@withContext
        persistirCarrito(usuarioId, remoto)
    }

    suspend fun agregar(usuarioId: Long, productoId: Long, cantidad: Int) {
        require(cantidad > 0) { "La cantidad debe ser mayor a cero" }
        withContext(ioDispatcher) {
            if (isOfflineMode) {
                val producto = productoDao.obtenerPorId(productoId)
                    ?: throw IllegalArgumentException("Producto no encontrado")
                
                val itemExistente = dao.obtenerPorUsuarioYProducto(usuarioId, productoId)
                if (itemExistente != null) {
                    val nuevaCantidad = itemExistente.cantidad + cantidad
                    dao.actualizar(itemExistente.copy(cantidad = nuevaCantidad))
                } else {
                    val nuevoItem = CarritoItemEntity(
                        id = System.currentTimeMillis(),
                        usuarioId = usuarioId,
                        productoId = productoId,
                        cantidad = cantidad,
                        unitPrice = producto.precio,
                        nombre = producto.nombre,
                        descripcion = producto.descripcion,
                        codigo = producto.codigo,
                        imageUrl = producto.imageUrl,
                        categoria = producto.categoria,
                        gallery = producto.gallery
                    )
                    dao.insertar(nuevoItem)
                }
            } else {
                val remoto = api?.addToCart(usuarioId, productoId, cantidad) ?: return@withContext
                persistirCarrito(usuarioId, remoto)
            }
        }
    }

    suspend fun actualizarCantidad(usuarioId: Long, itemId: Long, nuevaCantidad: Int) {
        require(nuevaCantidad >= 0) { "La cantidad no puede ser negativa" }
        withContext(ioDispatcher) {
            val item = dao.obtenerPorId(itemId)
                ?: throw IllegalArgumentException("Item no encontrado en el carrito local")
            
            if (isOfflineMode) {
                if (nuevaCantidad == 0) {
                    dao.eliminar(item)
                } else {
                    dao.actualizar(item.copy(cantidad = nuevaCantidad))
                }
            } else {
                val productoId = item.productoId
                val remoto = if (nuevaCantidad == 0) {
                    api?.removeFromCart(usuarioId, productoId) ?: return@withContext
                } else {
                    api?.removeFromCart(usuarioId, productoId) ?: return@withContext
                    api.addToCart(usuarioId, productoId, nuevaCantidad)
                }
                persistirCarrito(usuarioId, remoto)
            }
        }
    }

    suspend fun eliminarItem(usuarioId: Long, itemId: Long) {
        withContext(ioDispatcher) {
            val item = dao.obtenerPorId(itemId) ?: return@withContext
            
            if (isOfflineMode) {
                dao.eliminar(item)
            } else {
                val remoto = api?.removeFromCart(usuarioId, item.productoId) ?: return@withContext
                persistirCarrito(usuarioId, remoto)
            }
        }
    }

    suspend fun limpiarCarrito(usuarioId: Long) {
        withContext(ioDispatcher) {
            dao.eliminarPorUsuario(usuarioId)
            if (!isOfflineMode) {
                api?.clearCart(usuarioId)
            }
        }
    }

    private suspend fun persistirCarrito(usuarioId: Long, remoto: CarritoDto) {
        val productosLocales = cargarProductosLocalmente(remoto)
        val entidades = remoto.toEntities(
            fallbackUserId = usuarioId,
            productoResolver = { productoId -> productosLocales[productoId] }
        )
        dao.reemplazarCarrito(usuarioId, entidades)
        if (usuarioId != 0L) {
            dao.eliminarPorUsuario(0)
        }
    }

    private suspend fun cargarProductosLocalmente(remoto: CarritoDto): Map<Long, Producto> {
        val ids = remoto.items.map { it.productId }.distinct().filter { it != 0L }
        if (ids.isEmpty()) return emptyMap()
        return productoDao.obtenerPorIds(ids).associateBy { it.id }
    }
}
