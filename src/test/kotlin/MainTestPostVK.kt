import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class WallServiceTest {

    @Before
    fun clearBeforeEach() {
        WallService.clear()
    }

    // add: id после добавления должен быть не равен 0
    @Test
    fun addShouldReturnPostWithNonZeroId() {
        val post = Post(ownerId = 1, fromId = 1, date = 0, text = "Тест")
        val result = WallService.add(post)
        assertNotEquals(0, result.id)
    }

    // update: существующий id → возвращает true
    @Test
    fun updateExistingPostShouldReturnTrue() {
        val added = WallService.add(Post(ownerId = 1, fromId = 1, date = 0, text = "До"))
        val updated = added.copy(text = "После")
        assertTrue(WallService.update(updated))
    }

    // update: несуществующий id → возвращает false
    @Test
    fun updateNonExistingPostShouldReturnFalse() {
        val ghost = Post(id = 999, ownerId = 1, fromId = 1, date = 0, text = "Призрак")
        assertFalse(WallService.update(ghost))
    }

    // Likes: отрицательное количество лайков → исключение
    @Test(expected = IllegalArgumentException::class)
    fun negativeLikesCountShouldThrowException() {
        Likes(count = -1)
    }

    // nullable поля по умолчанию равны null
    @Test
    fun postNullableFieldsAreNullByDefault() {
        val post = WallService.add(Post(ownerId = 1, fromId = 1, date = 0))
        assertNull(post.createdBy)
        assertNull(post.replyOwnerId)
        assertNull(post.replyPostId)
        assertNull(post.pinned)
        assertNull(post.postponedId)
    }

    // nullable поля можно задать явно
    @Test
    fun postNullableFieldsCanBeSet() {
        val post = WallService.add(
            Post(ownerId = 1, fromId = 1, date = 0, createdBy = 42, pinned = true, postponedId = 7)
        )
        assertEquals(42, post.createdBy)
        assertEquals(true, post.pinned)
        assertEquals(7, post.postponedId)
    }
}