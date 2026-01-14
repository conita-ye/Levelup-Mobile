package cl.duoc.levelupgamer.config

import android.content.Context
import cl.duoc.levelupgamer.model.Blog
import cl.duoc.levelupgamer.model.Producto
import cl.duoc.levelupgamer.model.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object MockDataInitializer {
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    fun initializeMockData(context: Context) {
        scope.launch {
            val database = AppDatabase.get(context)
            
            val productoCount = database.productoDao().contar()
            if (productoCount == 0) {
                val mockProductos = createMockProductos()
                database.productoDao().insertar(mockProductos)
            }
        }
    }
    
    private fun createMockProductos(): List<Producto> {
        return listOf(
            // JM001 - Catan
            Producto(
                id = 1,
                nombre = "Catan",
                descripcion = "Un clásico juego de estrategia donde los jugadores compiten por colonizar y expandirse en la isla de Catan. Ideal para 3-4 jugadores y perfecto para noches de juego en familia o con amigos.",
                precio = 29990.0,
                imageUrl = "https://kronosgaming.cl/wp-content/uploads/2021/10/1-3.png",
                categoria = "Juegos de Mesa",
                codigo = "JM001",
                stock = 15
            ),
            // JM002 - Carcassonne
            Producto(
                id = 2,
                nombre = "Carcassonne",
                descripcion = "Un juego de colocación de fichas donde los jugadores construyen el paisaje alrededor de la fortaleza medieval de Carcassonne. Ideal para 2-5 jugadores y fácil de aprender.",
                precio = 24990.0,
                imageUrl = "https://kronosgaming.cl/wp-content/uploads/2021/10/1-3.png",
                categoria = "Juegos de Mesa",
                codigo = "JM002",
                stock = 12
            ),
            // AC001 - Controlador Inalámbrico Xbox Series X
            Producto(
                id = 3,
                nombre = "Controlador Inalámbrico Xbox Series X",
                descripcion = "Ofrece una experiencia de juego cómoda con botones mapeables y una respuesta táctil mejorada. Compatible con consolas Xbox y PC.",
                precio = 59990.0,
                imageUrl = "https://cdnx.jumpseller.com/mundotek/image/42970522/resize/753/753?1701399702",
                categoria = "Accesorios",
                codigo = "AC001",
                stock = 8
            ),
            // AC002 - Auriculares Gamer HyperX Cloud II
            Producto(
                id = 4,
                nombre = "Auriculares Gamer HyperX Cloud II",
                descripcion = "Proporcionan un sonido envolvente de calidad con un micrófono desmontable y almohadillas de espuma viscoelástica para mayor comodidad durante largas sesiones de juego.",
                precio = 79990.0,
                imageUrl = "https://cdnx.jumpseller.com/mundotek/image/42970522/resize/753/753?1701399702",
                categoria = "Accesorios",
                codigo = "AC002",
                stock = 6
            ),
            // CO001 - PlayStation 5
            Producto(
                id = 5,
                nombre = "PlayStation 5",
                descripcion = "La consola de última generación de Sony, que ofrece gráficos impresionantes y tiempos de carga ultrarrápidos para una experiencia de juego inmersiva.",
                precio = 549990.0,
                imageUrl = "https://clsonyb2c.vtexassets.com/arquivos/ids/465203-1600-auto?v=638660598807800000&width=1600&height=auto&aspect=true",
                categoria = "Consolas",
                codigo = "CO001",
                stock = 3
            ),
            // CG001 - PC Gamer ASUS ROG Strix
            Producto(
                id = 6,
                nombre = "PC Gamer ASUS ROG Strix",
                descripcion = "Un potente equipo diseñado para los gamers más exigentes, equipado con los últimos componentes para ofrecer un rendimiento excepcional en cualquier juego.",
                precio = 1299990.0,
                imageUrl = "https://m.media-amazon.com/images/I/71ENeVg0MuL._AC_SX466_.jpg",
                categoria = "Computadores Gamers",
                codigo = "CG001",
                stock = 2
            ),
            // SG001 - Silla Gamer SecretLab Titan
            Producto(
                id = 7,
                nombre = "Silla Gamer SecretLab Titan",
                descripcion = "Diseñada para el máximo confort, esta silla ofrece un soporte ergonómico y personalización ajustable para sesiones de juego prolongadas.",
                precio = 349990.0,
                imageUrl = "https://media.falabella.com/falabellaCL/129757370_01/w=1200,h=1200,fit=pad",
                categoria = "Sillas Gamers",
                codigo = "SG001",
                stock = 4
            ),
            // MS001 - Mouse Gamer Logitech G502 HERO
            Producto(
                id = 8,
                nombre = "Mouse Gamer Logitech G502 HERO",
                descripcion = "Con sensor de alta precisión y botones personalizables, este mouse es ideal para gamers que buscan un control preciso y personalización.",
                precio = 49990.0,
                imageUrl = "https://rimage.ripley.cl/home.ripley/Attachment/MKP/1299/MPM00021978732/Image-1.jpg",
                categoria = "Mouse",
                codigo = "MS001",
                stock = 10
            ),
            // MP001 - Mousepad Razer Goliathus Extended Chroma
            Producto(
                id = 9,
                nombre = "Mousepad Razer Goliathus Extended Chroma",
                descripcion = "Ofrece un área de juego amplia con iluminación RGB personalizable, asegurando una superficie suave y uniforme para el movimiento del mouse.",
                precio = 29990.0,
                imageUrl = "https://picsum.photos/seed/levelup-mousepad/800/800",
                categoria = "Mousepad",
                codigo = "MP001",
                stock = 15
            ),
            // PP001 - Polera Gamer Personalizada 'Level-Up'
            Producto(
                id = 10,
                nombre = "Polera Gamer Personalizada 'Level-Up'",
                descripcion = "Una camiseta cómoda y estilizada, con la posibilidad de personalizarla con tu gamer tag o diseño favorito.",
                precio = 14990.0,
                imageUrl = "https://picsum.photos/seed/levelup-tshirt/800/800",
                categoria = "Poleras Personalizadas",
                codigo = "PP001",
                stock = 20
            ),
            // KB-RGB-001 - Teclado Mecánico RGB Gamer
            Producto(
                id = 11,
                nombre = "Teclado Mecánico RGB Gamer",
                descripcion = "Teclado mecánico con switches azules, iluminación RGB personalizable y reposamanos extraíble. Perfecto para gaming y productividad.",
                precio = 89990.0,
                imageUrl = "https://kronosgaming.cl/wp-content/uploads/2021/10/1-3.png",
                categoria = "Accesorios",
                codigo = "KB-RGB-001",
                stock = 15
            ),
            // HS-7.1-002 - Audífonos Gamer 7.1 Surround
            Producto(
                id = 12,
                nombre = "Audífonos Gamer 7.1 Surround",
                descripcion = "Audífonos con sonido envolvente 7.1, micrófono retráctil con cancelación de ruido e iluminación RGB.",
                precio = 69990.0,
                imageUrl = "https://cdnx.jumpseller.com/mundotek/image/42970522/resize/753/753?1701399702",
                categoria = "Accesorios",
                codigo = "HS-7.1-002",
                stock = 23
            ),
            // CH-PRO-003 - Silla Gamer Pro Ergonómica
            Producto(
                id = 13,
                nombre = "Silla Gamer Pro Ergonómica",
                descripcion = "Silla ergonómica con soporte lumbar ajustable, reposabrazos 4D y reclinación hasta 180°. Ideal para largas sesiones.",
                precio = 249990.0,
                imageUrl = "https://media.falabella.com/falabellaCL/129757370_01/w=1200,h=1200,fit=pad",
                categoria = "Sillas Gamers",
                codigo = "CH-PRO-003",
                stock = 8
            ),
            // MON-144-004 - Monitor Gaming 144Hz 27"
            Producto(
                id = 14,
                nombre = "Monitor Gaming 144Hz 27\"",
                descripcion = "Monitor curvo 27 pulgadas, tasa de refresco 144Hz, tiempo de respuesta 1ms, resolución QHD 2K.",
                precio = 349990.0,
                imageUrl = "https://www.winpy.cl/files/w19813_lg_ultragear_27gl650f-b.jpg",
                categoria = "Accesorios",
                codigo = "MON-144-004",
                stock = 12
            ),
            // PS5-CTRL-005 - Control DualSense PS5
            Producto(
                id = 15,
                nombre = "Control DualSense PS5",
                descripcion = "Control inalámbrico PlayStation 5 con retroalimentación háptica y gatillos adaptativos.",
                precio = 59990.0,
                imageUrl = "https://clsonyb2c.vtexassets.com/arquivos/ids/465203-1600-auto?v=638660598807800000&width=1600&height=auto&aspect=true",
                categoria = "Accesorios",
                codigo = "PS5-CTRL-005",
                stock = 30
            ),
            // PC-RTX-006 - PC Gamer RTX 4060
            Producto(
                id = 16,
                nombre = "PC Gamer RTX 4060",
                descripcion = "Computador gamer completo: Intel i7 13va gen, RTX 4060 8GB, 16GB RAM, SSD 1TB NVMe, RGB.",
                precio = 1299990.0,
                imageUrl = "https://m.media-amazon.com/images/I/71ENeVg0MuL._AC_SX466_.jpg",
                categoria = "Computadores Gamers",
                codigo = "PC-RTX-006",
                stock = 5
            ),
            // MOU-RGB-007 - Mouse Gaming RGB 16000 DPI
            Producto(
                id = 17,
                nombre = "Mouse Gaming RGB 16000 DPI",
                descripcion = "Mouse óptico con sensor de alta precisión, 7 botones programables y peso ajustable.",
                precio = 39990.0,
                imageUrl = "https://rimage.ripley.cl/home.ripley/Attachment/MKP/1299/MPM00021978732/Image-1.jpg",
                categoria = "Mouse",
                codigo = "MOU-RGB-007",
                stock = 42
            ),
            // KIT-STREAM-008 - Kit Streaming Completo
            Producto(
                id = 18,
                nombre = "Kit Streaming Completo",
                descripcion = "Kit para streamers: micrófono condensador, brazo articulado, luz LED ring, cámara web 1080p.",
                precio = 299990.0,
                imageUrl = "https://m.media-amazon.com/images/I/61sa7TrZZzL._AC_SL1280_.jpg",
                categoria = "Accesorios",
                codigo = "KIT-STREAM-008",
                stock = 3
            ),
            // PG001 - Polerón Gamer Personalizado 'Level-Up'
            Producto(
                id = 19,
                nombre = "Polerón Gamer Personalizado 'Level-Up'",
                descripcion = "Polerón cómodo y cálido con capucha, ideal para sesiones de gaming. Personalizable con tu gamer tag o diseño favorito.",
                precio = 24990.0,
                imageUrl = "https://picsum.photos/seed/levelup-hoodie/800/800",
                categoria = "Polerones Gamers Personalizados",
                codigo = "PG001",
                stock = 18
            )
        )
    }
    
    fun getMockBlogs(): List<Blog> {
        return listOf(
            Blog(
                id = 1,
                title = "Configuraciones de PC para Juegos 2025",
                summary = "Descubre las mejores configuraciones de PC gamer para este año. Analizamos procesadores, tarjetas gráficas y periféricos para cada presupuesto.",
                content = "En este artículo analizamos las mejores configuraciones de PC gamer para 2025. Desde setups básicos hasta configuraciones de alto rendimiento, te ayudamos a elegir los componentes ideales para tu presupuesto.\n\n## Configuración Básica\n\nPara jugadores que buscan una experiencia decente sin invertir demasiado:\n- Procesador: Intel i5 o AMD Ryzen 5\n- Tarjeta gráfica: RTX 3060 o equivalente\n- RAM: 16GB\n- Almacenamiento: SSD 500GB\n\n## Configuración Intermedia\n\nPara quienes buscan un rendimiento sólido:\n- Procesador: Intel i7 o AMD Ryzen 7\n- Tarjeta gráfica: RTX 4060 o superior\n- RAM: 32GB\n- Almacenamiento: SSD 1TB NVMe\n\n## Configuración Premium\n\nPara los gamers más exigentes:\n- Procesador: Intel i9 o AMD Ryzen 9\n- Tarjeta gráfica: RTX 4080 o superior\n- RAM: 64GB\n- Almacenamiento: SSD 2TB NVMe\n\nRecuerda que también es importante considerar periféricos de calidad como teclados mecánicos, mouse de precisión y monitores con alta tasa de refresco.",
                imageUrl = "https://wallpapers.com/images/featured-full/configuracion-de-pc-para-juegos-hddrabo28apipl3y.jpg",
                featured = true
            ),
            Blog(
                id = 2,
                title = "Top 5 Juegos más Esperados del 2025",
                summary = "Estos son los títulos que están generando más expectativa entre los jugadores: secuelas épicas, nuevas IP y mundos abiertos impresionantes.",
                content = "El 2025 promete ser un año increíble para los videojuegos. Aquí te presentamos los 5 títulos más esperados:\n\n## 1. Grand Theft Auto VI\n\nLa esperada secuela de la saga más popular de Rockstar Games promete revolucionar el mundo abierto con gráficos de última generación y una narrativa envolvente.\n\n## 2. The Elder Scrolls VI\n\nBethesda finalmente nos trae la nueva entrega de la saga de rol más querida. Con un mundo masivo y una libertad sin precedentes.\n\n## 3. Final Fantasy XVII\n\nSquare Enix continúa innovando con esta nueva entrega que combina acción y estrategia en un mundo de fantasía épico.\n\n## 4. Halo 7\n\nMaster Chief regresa en una nueva aventura que promete llevar la saga a nuevos niveles de acción y narrativa.\n\n## 5. Nuevo IP de FromSoftware\n\nLos creadores de Elden Ring y Dark Souls preparan un nuevo título que sin duda será un éxito rotundo.\n\nMantente al día con las últimas noticias y lanzamientos en Level-Up Gamer.",
                imageUrl = "https://cdn.hobbyconsolas.com/sites/navi.axelspringer.es/public/media/image/2024/11/20-juegos-multiplataforma-van-definir-2025-4258884.jpg?tf=1200x",
                featured = true
            ),
            Blog(
                id = 3,
                title = "Cómo Mejorar tu Rendimiento en eSports",
                summary = "Desde la configuración de tu equipo hasta la rutina mental: claves para destacar en el competitivo mundo de los eSports.",
                content = "El mundo de los eSports es cada vez más competitivo. Si quieres destacar, necesitas optimizar tanto tu equipo como tu mentalidad.\n\n## Configuración del Equipo\n\n### Hardware Esencial\n- **Mouse de alta precisión**: Un sensor de al menos 16000 DPI te dará la precisión necesaria\n- **Teclado mecánico**: Los switches rápidos son cruciales para reacciones instantáneas\n- **Monitor de alta tasa de refresco**: 144Hz mínimo, idealmente 240Hz o superior\n- **Auriculares de calidad**: El sonido posicional puede marcar la diferencia\n\n### Configuración del Software\n- Ajusta la sensibilidad del mouse según tu estilo\n- Desactiva la aceleración del mouse en Windows\n- Optimiza los gráficos para máximo FPS sin sacrificar visibilidad\n\n## Entrenamiento y Práctica\n\n### Rutina Diaria\n- Dedica al menos 2-3 horas diarias a la práctica\n- Enfócate en mejorar un aspecto específico cada sesión\n- Analiza tus partidas para identificar errores\n\n### Mentalidad Competitiva\n- Mantén la calma bajo presión\n- Aprende de cada derrota\n- Establece metas realistas y medibles\n\n## Nutrición y Descanso\n\nNo subestimes la importancia de:\n- Dormir 7-8 horas diarias\n- Mantener una dieta balanceada\n- Ejercitarse regularmente\n- Hidratarse adecuadamente\n\nRecuerda: el éxito en eSports requiere dedicación, pero también equilibrio. ¡Sigue estos consejos y verás mejoras en tu rendimiento!",
                imageUrl = "https://img.redbull.com/images/q_auto,f_auto/redbullcom/2023/5/8/iqc5g861atcofugp4t2n/redbullcampusclutch",
                featured = true
            )
        )
    }
}
