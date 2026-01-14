package cl.duoc.levelupgamer.model.repository

import cl.duoc.levelupgamer.config.MockDataInitializer
import cl.duoc.levelupgamer.model.Blog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MockBlogRepository(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    
    suspend fun obtenerBlogs(): List<Blog> = withContext(ioDispatcher) {
        delay(300)
        MockDataInitializer.getMockBlogs()
    }
    
    suspend fun obtenerBlogPorId(id: Long): Blog? = withContext(ioDispatcher) {
        delay(200)
        MockDataInitializer.getMockBlogs().find { it.id == id }
    }
    
    suspend fun obtenerContenidoBlog(id: Long): String? = withContext(ioDispatcher) {
        delay(200)
        val blog = MockDataInitializer.getMockBlogs().find { it.id == id }
        blog?.content
    }
}
