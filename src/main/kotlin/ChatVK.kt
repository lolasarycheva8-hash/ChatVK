data class Message(
    val id: Int = 0,
    val fromId: Int,
    val chatId: Int,
    val text: String,
    val isRead: Boolean = false,
    val deleted: Boolean = false
)

data class Chat(
    val id: Int = 0,
    val user1Id: Int,
    val user2Id: Int
)

class ChatNotFoundException(message: String) : RuntimeException(message)
class MessageNotFoundException(message: String) : RuntimeException(message)
class MessageDeletedException(message: String) : RuntimeException(message)

fun List<Message>.lastOrNone(): String =
    filter { !it.deleted }
        .lastOrNull()
        ?.text
        ?: "нет сообщений"

fun List<Message>.unread(): List<Message> =
    filter { !it.isRead && !it.deleted }

object ChatService {
    private val chats = mutableListOf<Chat>()
    private val messages = mutableListOf<Message>()
    private var nextChatId = 1
    private var nextMessageId = 1

    fun sendMessage(fromId: Int, toId: Int, text: String): Message {
        val chat = chats.find {
            (it.user1Id == fromId && it.user2Id == toId) ||
                    (it.user1Id == toId && it.user2Id == fromId)
        } ?: Chat(id = nextChatId++, user1Id = fromId, user2Id = toId).also { chats += it }
        val message = Message(id = nextMessageId++, fromId = fromId, chatId = chat.id, text = text)
        messages += message
        return message
    }

    fun deleteMessage(messageId: Int): Boolean {
        val index = messages.indexOfFirst { it.id == messageId }
        if (index == -1) throw MessageNotFoundException("Сообщение с id=$messageId не найдено")
        messages[index] = messages[index].copy(deleted = true)
        return true
    }

    fun editMessage(messageId: Int, text: String): Boolean {
        val index = messages.indexOfFirst { it.id == messageId }
        if (index == -1) throw MessageNotFoundException("Сообщение с id=$messageId не найдено")
        if (messages[index].deleted) throw MessageDeletedException("Сообщение с id=$messageId удалено")
        messages[index] = messages[index].copy(text = text)
        return true
    }

    fun getChats(): List<Chat> = chats.toList()

    fun deleteChat(chatId: Int): Boolean {
        val index = chats.indexOfFirst { it.id == chatId }
        if (index == -1) throw ChatNotFoundException("Чат с id=$chatId не найден")
        chats.removeAt(index)
        messages.removeAll { it.chatId == chatId }
        return true
    }

    fun getUnreadChatsCount(): Int =
        chats.count { chat -> messages.unread().any { it.chatId == chat.id } }

    fun getLastMessages(): List<String> =
        chats.map { chat -> messages.filter { it.chatId == chat.id }.lastOrNone() }

    fun getMessages(chatId: Int, count: Int): List<Message> {
        val index = chats.indexOfFirst { it.id == chatId }
        if (index == -1) throw ChatNotFoundException("Чат с id=$chatId не найден")
        val result = messages
            .filter { it.chatId == chatId && !it.deleted }
            .takeLast(count)
        result.forEach { msg ->
            val msgIndex = messages.indexOfFirst { it.id == msg.id }
            messages[msgIndex] = messages[msgIndex].copy(isRead = true)
        }
        return result
    }

    fun clear() {
        chats.clear()
        messages.clear()
        nextChatId = 1
        nextMessageId = 1
    }
}

fun main() {
    println("ОТПРАВКА СООБЩЕНИЙ:")
    ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет, Иван!")
    ChatService.sendMessage(fromId = 1, toId = 2, text = "Как дела?")
    ChatService.sendMessage(fromId = 1, toId = 3, text = "Привет, Петя!")
    ChatService.sendMessage(fromId = 4, toId = 5, text = "Hello!")
    ChatService.sendMessage(fromId = 4, toId = 5, text = "Hi, Ben")
    ChatService.sendMessage(fromId = 2, toId = 1, text = "Нормально у меня все")
    ChatService.sendMessage(fromId = 5, toId = 4, text = "И у меня хорошо!")
    ChatService.sendMessage(fromId = 6, toId = 7, text = "Нормально у меня все")
    ChatService.sendMessage(fromId = 3, toId = 1, text = "Здорово!")
    ChatService.sendMessage(fromId = 3, toId = 6, text = "Здорово, друг!")

    println("Чатов всего: ${ChatService.getChats().size}")
    println("Непрочитанных чатов: ${ChatService.getUnreadChatsCount()}")

    println("\nПоследние сообщения в чатах:")
    ChatService.getLastMessages().forEach { println("  $it") }

    val chats = ChatService.getChats()

    val chat12 = chats.find { (it.user1Id == 1 && it.user2Id == 2) || (it.user1Id == 2 && it.user2Id == 1) }!!
    println("\nЧитаем сообщения с пользователем 2 (последние 2):")
    ChatService.getMessages(chatId = chat12.id, count = 2).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    val chat13 = chats.find { (it.user1Id == 1 && it.user2Id == 3) || (it.user1Id == 3 && it.user2Id == 1) }!!
    println("\nЧитаем сообщения с пользователем 3 (последние 2):")
    ChatService.getMessages(chatId = chat13.id, count = 2).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    val chat36 = chats.find { (it.user1Id == 3 && it.user2Id == 6) || (it.user1Id == 6 && it.user2Id == 3) }!!
    println("\nЧитаем сообщения с пользователем 6 (последние 1):")
    ChatService.getMessages(chatId = chat36.id, count = 1).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    println("\nНепрочитанных чатов после чтения: ${ChatService.getUnreadChatsCount()}")
}