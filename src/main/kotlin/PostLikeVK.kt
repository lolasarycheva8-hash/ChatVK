// Данные фотографии
data class Photo(
    val id: Int,
    val ownerId: Int,
    val photo130: String = "",
    val photo604: String = ""
)

// Данные видео
data class Video(
    val id: Int,
    val ownerId: Int,
    val title: String = "",
    val duration: Int = 0
)

// Данные аудио
data class Audio(
    val id: Int,
    val ownerId: Int,
    val artist: String = "",
    val title: String = "",
    val duration: Int = 0
)

// Данные документа
data class Doc(
    val id: Int,
    val ownerId: Int,
    val title: String = "",
    val size: Int = 0,
    val ext: String = ""
)

// Данные ссылки
data class Link(
    val url: String,
    val title: String = "",
    val description: String = ""
)

// Базовый sealed class — все вложения наследуются от него
sealed class Attachment(val type: String)

data class PhotoAttachment(val photo: Photo) : Attachment("photo")
data class VideoAttachment(val video: Video) : Attachment("video")
data class AudioAttachment(val audio: Audio) : Attachment("audio")
data class DocAttachment(val doc: Doc) : Attachment("doc")
data class LinkAttachment(val link: Link) : Attachment("link")

data class Likes(
    val count: Int = 0,
    val userLikes: Boolean = false,
    val canLike: Boolean = true,
    val canPublish: Boolean = true
) {
    init {
        require(count >= 0) { "Количество лайков не может быть отрицательным: $count" }
    }
}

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
    val createdBy: Int? = null,       // только для постов от имени сообщества
    val date: Int,
    val text: String = "",
    val replyOwnerId: Int? = null,    // только если пост — ответ на другой пост
    val replyPostId: Int? = null,     // только если пост — ответ на другой пост
    val friendsOnly: Boolean = false,
    val comments: Comments = Comments(),
    val likes: Likes = Likes(),
    val markedAsAds: Boolean = false,
    val isFavorite: Boolean = false,
    val pinned: Boolean? = null,      // только у закреплённых постов
    val postponedId: Int? = null,     // только у отложенных постов
    val attachments: Array<Attachment> = emptyArray()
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
        Post(ownerId = 12345, fromId = 12345, date = 1716000000, text = "Hello")
    )
    WallService.add(
        Post(
            ownerId = 12345, fromId = 67890, date = 1716003600,
            text = "I'm first",
            likes = Likes(count = 35, userLikes = true),
            comments = Comments(count = 5)
        )
    )

    println("= После добавления =")
    for (post in WallService.getAll()) {
        println("id=${post.id}  \"${post.text}\"  лайков=${post.likes.count}")
    }

    // Обновляем первый пост: меняем текст и добавляем лайки
    val updated = post1.copy(text = "Hello (изменён)", likes = Likes(count = 10))
    println("\nОбновление id=${updated.id}: ${WallService.update(updated)}")

    // Попытка обновить несуществующий пост
    val ghost = Post(id = 999, ownerId = 0, fromId = 0, date = 0, text = "Призрак")
    println("Обновление id=999 (нет): ${WallService.update(ghost)}")

    println("\n= После обновления =")
    for (post in WallService.getAll()) {
        println("id=${post.id}  \"${post.text}\"  лайков=${post.likes.count}")
    }
}