package cl.duoc.levelupgamer.model.repository

import cl.duoc.levelupgamer.data.remote.api.LevelUpApi
import cl.duoc.levelupgamer.data.remote.dto.pedidos.PedidoCrearDto
import cl.duoc.levelupgamer.data.remote.mapper.toDomain
import cl.duoc.levelupgamer.model.Pedido
import cl.duoc.levelupgamer.model.PedidoItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class PedidoRepository(
    private val api: LevelUpApi?,
    private val isOfflineMode: Boolean = false,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend fun crearPedido(
        userId: Long,
        items: List<cl.duoc.levelupgamer.model.local.CarritoItemEntity>,
        direccionEnvio: String,
        notas: String?,
        total: Double
    ): Pedido =
        withContext(ioDispatcher) {
            if (isOfflineMode) {
                delay(500)
                val pedidoId = System.currentTimeMillis()
                Pedido(
                    id = pedidoId,
                    userId = userId,
                    total = total,
                    estado = "PENDIENTE",
                    items = items.map { item ->
                        cl.duoc.levelupgamer.model.PedidoItem(
                            productoId = item.productoId,
                            nombre = item.nombre.ifBlank { "Producto #${item.productoId}" },
                            cantidad = item.cantidad,
                            precioUnitario = item.unitPrice
                        )
                    }
                )
            } else {
                val itemsDto = items.map { carritoItem ->
                    cl.duoc.levelupgamer.data.remote.dto.pedidos.PedidoProductoCrearDto(
                        productoId = carritoItem.productoId,
                        cantidad = carritoItem.cantidad
                    )
                }
                api?.createOrder(
                    cl.duoc.levelupgamer.data.remote.dto.pedidos.PedidoCrearDto(
                        usuarioId = userId,
                        items = itemsDto,
                        direccionEnvio = direccionEnvio,
                        notas = notas,
                        total = total
                    )
                )?.toDomain() ?: throw IllegalStateException("API no disponible")
            }
        }

    suspend fun crearPedido(userId: Long, direccionEnvio: String, notas: String?, total: Double): Pedido =
        crearPedido(
            userId = userId,
            items = emptyList(),
            direccionEnvio = direccionEnvio,
            notas = notas,
            total = total
        )

    suspend fun obtenerPedidos(userId: Long): List<Pedido> = withContext(ioDispatcher) {
        if (isOfflineMode) {
            delay(300)
            emptyList()
        } else {
            api?.getOrdersForUser(userId)?.map { it.toDomain() } ?: emptyList()
        }
    }

    suspend fun obtenerPedido(id: Long): Pedido = withContext(ioDispatcher) {
        if (isOfflineMode) {
            delay(300)
            throw IllegalArgumentException("Pedido no encontrado")
        } else {
            api?.getOrder(id)?.toDomain() ?: throw IllegalStateException("API no disponible")
        }
    }
}
