data class Note(
    val id: Int = 0,
    val title: String,
    val text: String,
    val date: Int = 0,
    val deleted: Boolean = false
)

data class NoteComment(
    val id: Int = 0,
    val noteId: Int,
    val fromId: Int,
    val date: Int = 0,
    val message: String,
    val deleted: Boolean = false
)

class NoteNotFoundException(message: String) : RuntimeException(message)
class NoteCommentNotFoundException(message: String) : RuntimeException(message)
class NoteCommentDeletedException(message: String) : RuntimeException(message)
class NoteCommentNotDeletedException(message: String) : RuntimeException(message)

open class CrudService<T> {
    protected val items = mutableListOf<T>()
    protected var nextId = 1

    fun getAll(): List<T> = items.toList()

    open fun clear() {
        items.clear()
        nextId = 1
    }
}

object NoteService : CrudService<Note>() {
    private val comments = mutableListOf<NoteComment>()
    private var nextCommentId = 1

    fun add(title: String, text: String): Note {
        val note = Note(id = nextId++, title = title, text = text)
        items += note
        return note
    }

    fun getById(noteId: Int): Note =
        items.find { it.id == noteId && !it.deleted }
            ?: throw NoteNotFoundException("Заметка с id=$noteId не найдена")

    fun edit(noteId: Int, title: String, text: String): Boolean {
        val index = items.indexOfFirst { it.id == noteId && !it.deleted }
        if (index == -1) throw NoteNotFoundException("Заметка с id=$noteId не найдена")
        items[index] = items[index].copy(title = title, text = text)
        return true
    }

    fun delete(noteId: Int): Boolean {
        val index = items.indexOfFirst { it.id == noteId && !it.deleted }
        if (index == -1) throw NoteNotFoundException("Заметка с id=$noteId не найдена")
        items[index] = items[index].copy(deleted = true)
        comments.indices.forEach { i ->
            if (comments[i].noteId == noteId && !comments[i].deleted) {
                comments[i] = comments[i].copy(deleted = true)
            }
        }
        return true
    }

    fun createComment(noteId: Int, fromId: Int, message: String): NoteComment {
        if (items.none { it.id == noteId && !it.deleted }) {
            throw NoteNotFoundException("Заметка с id=$noteId не найдена")
        }
        val comment = NoteComment(id = nextCommentId++, noteId = noteId, fromId = fromId, message = message)
        comments += comment
        return comment
    }

    fun getComments(noteId: Int): List<NoteComment> {
        if (items.none { it.id == noteId && !it.deleted }) {
            throw NoteNotFoundException("Заметка с id=$noteId не найдена")
        }
        return comments.filter { it.noteId == noteId && !it.deleted }
    }

    fun editComment(commentId: Int, message: String): Boolean {
        val index = comments.indexOfFirst { it.id == commentId }
        if (index == -1) throw NoteCommentNotFoundException("Комментарий с id=$commentId не найден")
        if (comments[index].deleted) throw NoteCommentDeletedException("Комментарий с id=$commentId удалён")
        comments[index] = comments[index].copy(message = message)
        return true
    }

    fun deleteComment(commentId: Int): Boolean {
        val index = comments.indexOfFirst { it.id == commentId }
        if (index == -1) throw NoteCommentNotFoundException("Комментарий с id=$commentId не найден")
        if (comments[index].deleted) throw NoteCommentDeletedException("Комментарий с id=$commentId уже удалён")
        comments[index] = comments[index].copy(deleted = true)
        return true
    }

    fun restoreComment(commentId: Int): Boolean {
        val index = comments.indexOfFirst { it.id == commentId }
        if (index == -1) throw NoteCommentNotFoundException("Комментарий с id=$commentId не найден")
        if (!comments[index].deleted) throw NoteCommentNotDeletedException("Комментарий с id=$commentId не удалён")
        comments[index] = comments[index].copy(deleted = false)
        return true
    }

    override fun clear() {
        super.clear()
        comments.clear()
        nextCommentId = 1
    }
}

fun main() {
    val note1 = NoteService.add("Hello", "Все будет хорошо")
    val note2 = NoteService.add("By", "Все стало хорошо")
    val note3 = NoteService.add("?", "....")

    println("ВСЕ ЗАМЕТКИ:")
    for (note in NoteService.getAll()) {
        println("id=${note.id}  \"${note.title}\"")
        println("  ${note.text}")
    }

    NoteService.edit(note2.id, "Stop", "Еще не все хорошо")
    println("\nПОСЛЕ РЕДАКТИРОВАНИЯ:")
    for (note in NoteService.getAll()) {
        println("id=${note.id}  \"${note.title}\"")
        println("  ${note.text}")
    }

    val c1 = NoteService.createComment(note1.id, fromId = 42, message = "Отличная заметка!")
    val c2 = NoteService.createComment(note1.id, fromId = 99, message = "Согласен")
    val c3 = NoteService.createComment(note2.id, fromId = 199, message = "А я не согласен")

    println("\n= Комментарии к заметке ${note1.id} =")
    for (c in NoteService.getComments(note1.id)) {
        println("  id=${c.id}  \"${c.message}\"")
    }

    println("\n= Комментарии к заметке ${note2.id} =")
    for (c in NoteService.getComments(note2.id)) {
        println("  id=${c.id}  \"${c.message}\"")
    }

    NoteService.deleteComment(c1.id)
    println("\nПосле удаления комментария ${c1.id}:")
    println("  Активных комментариев: ${NoteService.getComments(note1.id).size}")

    NoteService.restoreComment(c1.id)
    println("После восстановления комментария ${c1.id}:")
    println("  Активных комментариев: ${NoteService.getComments(note1.id).size}")

    NoteService.delete(note2.id)
    println("\nЗаметка ${note2.id} удалена")
    println("Всего заметок в хранилище: ${NoteService.getAll().size}")
}