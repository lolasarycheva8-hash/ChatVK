data class Likes(
    val count: Int = 0,
    val userLikes: Boolean = false,
    val canLike: Boolean = true,
    val canPublish: Boolean = true
)

data class Comments(
    val count: Int = 0,
    val canPost: Boolean = true,
    val groupsCanPost: Boolean = false,
    val canClose: Boolean = false,
    val canOpen: Boolean = false
)

data class Post(
    val id: Int = 0,
    val ownerId: Int,
    val fromId: Int,
    val createdBy: Int = 0,
    val date: Int,
    val text: String = "",
    val replyOwnerId: Int = 0,
    val replyPostId: Int = 0,
    val friendsOnly: Boolean = false,
    val comments: Comments = Comments(),
    val likes: Likes = Likes(),
    val markedAsAds: Boolean = false,
    val isFavorite: Boolean = false,
    val pinned: Boolean = false,
    val postponedId: Int = 0
)

object WallService {
    private var posts = emptyArray<Post>()
    private var nextId = 1

    fun add(post: Post): Post {
        val newPost = post.copy(id = nextId++)
        posts += newPost
        return newPost
    }

    fun update(post: Post): Boolean {
        for (i in posts.indices) {
            if (posts[i].id == post.id) {
                posts[i] = post
                return true
            }
        }
        return false
    }

    fun clear() {
        posts = emptyArray()
        nextId = 1
    }

    fun getAll(): Array<Post> = posts
}

fun main() {
    val post1 = WallService.add(
        Post(ownerId = 12345, fromId = 12345, date = 1716000000, text = "Первый пост")
    )
    WallService.add(
        Post(
            ownerId = 12345, fromId = 67890, date = 1716003600,
            text = "Второй пост",
            likes = Likes(count = 35, userLikes = true),
            comments = Comments(count = 5)
        )
    )

    println("\n После добавления")
    for (post in WallService.getAll()) {
        println("id=${post.id}  \"${post.text}\"  лайков=${post.likes.count}")
    }

    // Обновляем первый пост: меняем текст и добавляем лайки
    val updated = post1.copy(text = "Первый пост (изменён)", likes = Likes(count = 60))
    println("\nОбновление id=${updated.id}: ${WallService.update(updated)}")

    // Попытка обновить несуществующий пост
    val ghost = Post(id = 999, ownerId = 0, fromId = 0, date = 0, text = "Призрак")
    println("Обновление id=199 (нет): ${WallService.update(ghost)}")

    println("\n После обновления")
    for (post in WallService.getAll()) {
        println("id=${post.id}  \"${post.text}\"  лайков=${post.likes.count}")
    }
}