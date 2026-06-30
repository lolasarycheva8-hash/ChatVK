import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ChatServiceTest {

    @Before
    fun clearBeforeEach() {
        ChatService.clear()
    }

    @Test
    fun sendMessage_createsNewChat() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        assertEquals(1, ChatService.getChats().size)
    }

    @Test
    fun sendMessage_reusesChatIfExists() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Как дела?")
        assertEquals(1, ChatService.getChats().size)
    }

    @Test
    fun sendMessage_reverseDirection_reusesSameChat() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        ChatService.sendMessage(fromId = 2, toId = 1, text = "Привет в ответ")
        assertEquals(1, ChatService.getChats().size)
    }

    @Test
    fun sendMessage_differentRecipients_createsSeparateChats() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет Васе")
        ChatService.sendMessage(fromId = 1, toId = 3, text = "Привет Пете")
        assertEquals(2, ChatService.getChats().size)
    }

    @Test
    fun sendMessage_returnsMessageWithAssignedId() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        assertEquals(1, msg.id)
        assertEquals("Текст", msg.text)
    }

    @Test
    fun deleteMessage_marksMessageAsDeleted() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        assertTrue(ChatService.deleteMessage(msg.id))
    }

    @Test(expected = MessageNotFoundException::class)
    fun deleteMessage_notFound_throwsMessageNotFoundException() {
        ChatService.deleteMessage(999)
    }

    @Test
    fun editMessage_updatesText() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Старый")
        val chatId = ChatService.getChats().first().id
        ChatService.editMessage(msg.id, "Новый")
        assertEquals("Новый", ChatService.getMessages(chatId = chatId, count = 1)[0].text)
    }

    @Test(expected = MessageNotFoundException::class)
    fun editMessage_notFound_throwsMessageNotFoundException() {
        ChatService.editMessage(999, "Текст")
    }

    @Test(expected = MessageDeletedException::class)
    fun editMessage_deleted_throwsMessageDeletedException() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        ChatService.deleteMessage(msg.id)
        ChatService.editMessage(msg.id, "Новый текст")
    }

    @Test
    fun getChats_returnsAllChats() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        ChatService.sendMessage(fromId = 1, toId = 3, text = "Привет")
        assertEquals(2, ChatService.getChats().size)
    }

    @Test
    fun deleteChat_removesChat() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        val chatId = ChatService.getChats().first().id
        ChatService.deleteChat(chatId)
        assertEquals(0, ChatService.getChats().size)
    }

    @Test
    fun deleteChat_removesMessagesOfChat() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет")
        val chatId = ChatService.getChats().first().id
        ChatService.deleteChat(chatId)
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Привет снова")
        val newChatId = ChatService.getChats().first().id
        assertEquals(1, ChatService.getMessages(chatId = newChatId, count = 10).size)
    }

    @Test(expected = ChatNotFoundException::class)
    fun deleteChat_notFound_throwsChatNotFoundException() {
        ChatService.deleteChat(999)
    }

    @Test
    fun getUnreadChatsCount_countsChatWithUnreadMessages() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Непрочитанное")
        assertEquals(1, ChatService.getUnreadChatsCount())
    }

    @Test
    fun getUnreadChatsCount_doesNotCountChatWithAllRead() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        val chatId = ChatService.getChats().first().id
        ChatService.getMessages(chatId = chatId, count = 10)
        assertEquals(0, ChatService.getUnreadChatsCount())
    }

    @Test
    fun getUnreadChatsCount_doesNotCountDeletedMessages() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        ChatService.deleteMessage(msg.id)
        assertEquals(0, ChatService.getUnreadChatsCount())
    }

    @Test
    fun getLastMessages_returnsLastMessageText() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Первое")
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Последнее")
        assertEquals(listOf("Последнее"), ChatService.getLastMessages())
    }

    @Test
    fun getLastMessages_returnsNoneIfAllDeleted() {
        val msg = ChatService.sendMessage(fromId = 1, toId = 2, text = "Единственное")
        ChatService.deleteMessage(msg.id)
        assertEquals(listOf("нет сообщений"), ChatService.getLastMessages())
    }

    @Test
    fun getMessages_returnsLastNMessages() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Первое")
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Второе")
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Третье")
        val chatId = ChatService.getChats().first().id
        val result = ChatService.getMessages(chatId = chatId, count = 2)
        assertEquals(2, result.size)
        assertEquals("Второе", result[0].text)
        assertEquals("Третье", result[1].text)
    }

    @Test
    fun getMessages_marksReturnedMessagesAsRead() {
        ChatService.sendMessage(fromId = 1, toId = 2, text = "Текст")
        val chatId = ChatService.getChats().first().id
        ChatService.getMessages(chatId = chatId, count = 10)
        assertEquals(0, ChatService.getUnreadChatsCount())
    }

    @Test(expected = ChatNotFoundException::class)
    fun getMessages_notFound_throwsChatNotFoundException() {
        ChatService.getMessages(chatId = 999, count = 10)
    }
}