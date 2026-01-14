package cl.duoc.levelupgamer.ui

import android.content.Context
import android.util.Log
import cl.duoc.levelupgamer.R
import cl.duoc.levelupgamer.model.Producto

/**
 * Resuelve el ID del recurso de imagen local para un producto basado en su código.
 * Mapea cada código de producto a su imagen WEBP correspondiente en drawable/.
 * 
 * Mapeo de imágenes WEBP disponibles:
 * - catan.webp → JM001 (Catan)
 * - carcassone.webp → JM002 (Carcassonne)
 * - xboxseiresx.webp → AC001 (Controlador Xbox Series X)
 * - playstation5.webp → CO001 (PlayStation 5), PS5-CTRL-005 (Control PS5)
 * - logitechgpro.webp → MS001 (Mouse Logitech), MOU-RGB-007 (Mouse RGB), AC002 (Auriculares), HS-7.1-002 (Audífonos)
 * - sillagamerergonomica.webp → SG001 (Silla SecretLab), CH-PRO-003 (Silla Pro)
 * - razerblackwidow.webp → KB-RGB-001 (Teclado Razer)
 * - monitorasusrog27pulgadas.webp → MON-144-004 (Monitor ASUS ROG 27")
 * - rtx4080.webp → CG001 (PC ASUS ROG), PC-RTX-006 (PC RTX 4060)
 * - kitstreamingcompleto.webp → KIT-STREAM-008 (Kit Streaming Completo)
 * - mousepadrazergoliathusxlfoto.webp → MP001 (Mousepad Razer)
 * - poleronpersonalizadolevelup.webp → PG001 (Polerón Gamer Personalizado)
 */
fun resolveProductImageResId(@Suppress("UNUSED_PARAMETER") context: Context, producto: Producto): Int {
    // Normalizar el código: trim y convertir a mayúsculas para comparación
    val codigoNormalizado = producto.codigo.trim().uppercase()
    
    // Log temporal para depuración (puedes ver esto en Logcat con filtro "ProductImageResolver")
    Log.d("ProductImageResolver", "Producto: ${producto.nombre} (ID: ${producto.id}), Código original: '${producto.codigo}', Código normalizado: '$codigoNormalizado'")
    
    // Si el código está vacío, retornar logo directamente
    if (codigoNormalizado.isEmpty()) {
        Log.w("ProductImageResolver", "Producto '${producto.nombre}' tiene código vacío, usando logo por defecto")
        return R.drawable.logo
    }
    
    return when (codigoNormalizado) {
        // Juegos de Mesa
        "JM001" -> R.drawable.catan // Catan - catan.webp
        "JM002" -> R.drawable.carcassone // Carcassonne - carcassone.webp
        
        // Accesorios
        "AC001" -> R.drawable.xboxseiresx // Controlador Inalámbrico Xbox Series X - xboxseiresx.webp
        "AC002" -> R.drawable.logitechgpro // Auriculares Gamer HyperX Cloud II - logitechgpro.webp
        "PS5-CTRL-005" -> R.drawable.playstation5 // Control DualSense PS5 - playstation5.webp
        "HS-7.1-002" -> R.drawable.logitechgpro // Audífonos Gamer 7.1 Surround - logitechgpro.webp
        "KIT-STREAM-008" -> R.drawable.kitstreamingcompleto // Kit Streaming Completo - kitstreamingcompleto.webp
        
        // Consolas
        "CO001" -> R.drawable.playstation5 // PlayStation 5 - playstation5.webp
        
        // Computadores Gamers
        "CG001" -> R.drawable.rtx4080 // PC Gamer ASUS ROG Strix - rtx4080.webp
        "PC-RTX-006" -> R.drawable.rtx4080 // PC Gamer RTX 4060 - rtx4080.webp
        
        // Sillas Gamers
        "SG001" -> R.drawable.sillagamerergonomica // Silla Gamer SecretLab Titan - sillagamerergonomica.webp
        "CH-PRO-003" -> R.drawable.sillagamerergonomica // Silla Gamer Pro Ergonómica - sillagamerergonomica.webp
        
        // Mouse
        "MS001" -> R.drawable.logitechgpro // Mouse Gamer Logitech G502 HERO - logitechgpro.webp
        "MOU-RGB-007" -> R.drawable.logitechgpro // Mouse Gaming RGB 16000 DPI - logitechgpro.webp
        
        // Mousepad
        "MP001" -> R.drawable.mousepadrazergoliathusxlfoto // Mousepad Razer Goliathus Extended Chroma - mousepadrazergoliathusxlfoto.webp
        
        // Poleras y Polerones
        "PP001" -> R.drawable.logo // Polera Gamer Personalizada 'Level-Up' (sin imagen específica)
        "PG001" -> R.drawable.poleronpersonalizadolevelup // Polerón Gamer Personalizado 'Level-Up' - poleronpersonalizadolevelup.webp
        
        // Teclado
        "KB-RGB-001" -> R.drawable.razerblackwidow // Teclado Mecánico RGB Gamer - razerblackwidow.webp
        
        // Monitor
        "MON-144-004" -> R.drawable.monitorasusrog27pulgadas // Monitor Gaming 144Hz 27" - monitorasusrog27pulgadas.webp
        
        else -> R.drawable.logo // Por defecto usa el logo
    }
}
