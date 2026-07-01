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

fun Sequence<Message>.lastOrNone(): String =
    filter { !it.deleted }
        .lastOrNull()
        ?.text
        ?: "нет сообщений"

fun Sequence<Message>.unread(): Sequence<Message> =
    filter { !it.isRead && !it.deleted }

object ChatService {
    private var chats = mutableListOf<Chat>()
    private var messages = mutableListOf<Message>()
    private var nextChatId = 1
    private var nextMessageId = 1

    fun sendMessage(fromId: Int, toId: Int, text: String): Message {
        val chat = chats.asSequence()
            .find { (it.user1Id == fromId && it.user2Id == toId) || (it.user1Id == toId && it.user2Id == fromId) }
            ?: Chat(id = nextChatId++, user1Id = fromId, user2Id = toId).also { chats += it }
        return Message(id = nextMessageId++, fromId = fromId, chatId = chat.id, text = text)
            .also { messages += it }
    }

    fun deleteMessage(messageId: Int): Boolean {
        if (messages.asSequence().none { it.id == messageId })
            throw MessageNotFoundException("Сообщение с id=$messageId не найдено")
        messages = messages.asSequence()
            .map { if (it.id == messageId) it.copy(deleted = true) else it }
            .toMutableList()
        return true
    }

    fun editMessage(messageId: Int, text: String): Boolean {
        val msg = messages.asSequence().find { it.id == messageId }
            ?: throw MessageNotFoundException("Сообщение с id=$messageId не найдено")
        if (msg.deleted) throw MessageDeletedException("Сообщение с id=$messageId удалено")
        messages = messages.asSequence()
            .map { if (it.id == messageId) it.copy(text = text) else it }
            .toMutableList()
        return true
    }

    fun getChats(): List<Chat> = chats.toList()

    fun deleteChat(chatId: Int): Boolean {
        if (chats.asSequence().none { it.id == chatId })
            throw ChatNotFoundException("Чат с id=$chatId не найден")
        chats = chats.asSequence().filter { it.id != chatId }.toMutableList()
        messages = messages.asSequence().filter { it.chatId != chatId }.toMutableList()
        return true
    }

    fun getUnreadChatsCount(): Int =
        chats.asSequence()
            .filter { chat -> messages.asSequence().unread().any { it.chatId == chat.id } }
            .count()

    fun getLastMessages(): List<String> =
        chats.asSequence()
            .map { chat -> messages.asSequence().filter { it.chatId == chat.id }.lastOrNone() }
            .toList()

    fun getMessages(chatId: Int, count: Int): List<Message> {
        chats.asSequence().find { it.id == chatId }
            ?: throw ChatNotFoundException("Чат с id=$chatId не найден")
        val result = messages.asSequence()
            .filter { it.chatId == chatId && !it.deleted }
            .toList()
            .takeLast(count)
        val readIds = result.asSequence().map { it.id }.toSet()
        messages = messages.asSequence()
            .map { if (it.id in readIds) it.copy(isRead = true) else it }
            .toMutableList()
        return result.map { it.copy(isRead = true) }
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

    val chat12 = chats.asSequence().find { (it.user1Id == 1 && it.user2Id == 2) || (it.user1Id == 2 && it.user2Id == 1) }!!
    println("\nЧитаем сообщения с пользователем 2 (последние 2):")
    ChatService.getMessages(chatId = chat12.id, count = 2).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    val chat13 = chats.asSequence().find { (it.user1Id == 1 && it.user2Id == 3) || (it.user1Id == 3 && it.user2Id == 1) }!!
    println("\nЧитаем сообщения с пользователем 3 (последние 2):")
    ChatService.getMessages(chatId = chat13.id, count = 2).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    val chat36 = chats.asSequence().find { (it.user1Id == 3 && it.user2Id == 6) || (it.user1Id == 6 && it.user2Id == 3) }!!
    println("\nЧитаем сообщения с пользователем 6 (последние 1):")
    ChatService.getMessages(chatId = chat36.id, count = 1).forEach {
        println("  [id=${it.id}] от ${it.fromId}: ${it.text}")
    }

    println("\nНепрочитанных чатов после чтения: ${ChatService.getUnreadChatsCount()}")
}