import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class NoteServiceTest {

    @Before
    fun clearBeforeEach() {
        NoteService.clear()
    }

    @Test
    fun addNote_returnsNoteWithAssignedId() {
        val note = NoteService.add("Заголовок", "Текст")
        assertEquals(1, note.id)
        assertEquals("Заголовок", note.title)
    }

    @Test
    fun addMultipleNotes_idsAutoIncrement() {
        val n1 = NoteService.add("A", "")
        val n2 = NoteService.add("B", "")
        assertEquals(1, n1.id)
        assertEquals(2, n2.id)
    }

    @Test
    fun getAll_returnsAllNonDeletedAndDeleted() {
        NoteService.add("A", "")
        NoteService.add("B", "")
        assertEquals(2, NoteService.getAll().size)
    }

    @Test
    fun getById_existingNote_returnsNote() {
        val note = NoteService.add("Найди меня", "")
        val found = NoteService.getById(note.id)
        assertEquals(note.id, found.id)
    }

    @Test(expected = NoteNotFoundException::class)
    fun getById_nonExistingId_throwsNoteNotFoundException() {
        NoteService.getById(999)
    }

    @Test(expected = NoteNotFoundException::class)
    fun getById_deletedNote_throwsNoteNotFoundException() {
        val note = NoteService.add("Удалённая", "")
        NoteService.delete(note.id)
        NoteService.getById(note.id)
    }

    @Test
    fun edit_existingNote_updatesFields() {
        val note = NoteService.add("Старый", "Старый текст")
        val result = NoteService.edit(note.id, "Новый", "Новый текст")
        assertTrue(result)
        val updated = NoteService.getById(note.id)
        assertEquals("Новый", updated.title)
        assertEquals("Новый текст", updated.text)
    }

    @Test(expected = NoteNotFoundException::class)
    fun edit_nonExistingNote_throwsNoteNotFoundException() {
        NoteService.edit(999, "X", "Y")
    }

    @Test
    fun delete_existingNote_returnsTrue() {
        val note = NoteService.add("Удалить", "")
        assertTrue(NoteService.delete(note.id))
    }

    @Test(expected = NoteNotFoundException::class)
    fun delete_nonExistingNote_throwsNoteNotFoundException() {
        NoteService.delete(999)
    }

    @Test(expected = NoteNotFoundException::class)
    fun delete_alreadyDeletedNote_throwsNoteNotFoundException() {
        val note = NoteService.add("Удалить дважды", "")
        NoteService.delete(note.id)
        NoteService.delete(note.id)
    }

    @Test
    fun delete_noteWithComments_commentsAlsoSoftDeleted() {
        val note = NoteService.add("Заметка с комментами", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.delete(note.id)
        NoteService.add("Новая заметка", "")
        val restored = NoteService.restoreComment(comment.id)
        assertTrue(restored)
    }

    @Test
    fun createComment_existingNote_returnsComment() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 42, "Привет")
        assertEquals(1, comment.id)
        assertEquals(note.id, comment.noteId)
        assertEquals("Привет", comment.message)
    }

    @Test(expected = NoteNotFoundException::class)
    fun createComment_nonExistingNote_throwsNoteNotFoundException() {
        NoteService.createComment(999, 1, "Текст")
    }

    @Test
    fun getComments_returnsOnlyNonDeletedComments() {
        val note = NoteService.add("Заметка", "")
        val c1 = NoteService.createComment(note.id, 1, "Первый")
        val c2 = NoteService.createComment(note.id, 2, "Второй")
        NoteService.deleteComment(c1.id)
        val list = NoteService.getComments(note.id)
        assertEquals(1, list.size)
        assertEquals(c2.id, list[0].id)
    }

    @Test(expected = NoteNotFoundException::class)
    fun getComments_nonExistingNote_throwsNoteNotFoundException() {
        NoteService.getComments(999)
    }

    @Test
    fun editComment_existingComment_updatesMessage() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Старый текст")
        val result = NoteService.editComment(comment.id, "Новый текст")
        assertTrue(result)
        assertEquals("Новый текст", NoteService.getComments(note.id)[0].message)
    }

    @Test(expected = NoteCommentNotFoundException::class)
    fun editComment_nonExistingComment_throwsNoteCommentNotFoundException() {
        NoteService.editComment(999, "Текст")
    }

    @Test(expected = NoteCommentDeletedException::class)
    fun editComment_deletedComment_throwsNoteCommentDeletedException() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.deleteComment(comment.id)
        NoteService.editComment(comment.id, "Новый текст")
    }

    @Test
    fun deleteComment_existingComment_returnsTrue() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        assertTrue(NoteService.deleteComment(comment.id))
    }

    @Test(expected = NoteCommentNotFoundException::class)
    fun deleteComment_nonExistingComment_throwsNoteCommentNotFoundException() {
        NoteService.deleteComment(999)
    }

    @Test(expected = NoteCommentDeletedException::class)
    fun deleteComment_alreadyDeletedComment_throwsNoteCommentDeletedException() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.deleteComment(comment.id)
        NoteService.deleteComment(comment.id)
    }

    @Test
    fun restoreComment_deletedComment_returnsTrue() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.deleteComment(comment.id)
        assertTrue(NoteService.restoreComment(comment.id))
    }

    @Test
    fun restoreComment_commentAppearsInGetComments() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.deleteComment(comment.id)
        NoteService.restoreComment(comment.id)
        assertEquals(1, NoteService.getComments(note.id).size)
    }

    @Test(expected = NoteCommentNotFoundException::class)
    fun restoreComment_nonExistingComment_throwsNoteCommentNotFoundException() {
        NoteService.restoreComment(999)
    }

    @Test(expected = NoteCommentNotDeletedException::class)
    fun restoreComment_nonDeletedComment_throwsNoteCommentNotDeletedException() {
        val note = NoteService.add("Заметка", "")
        val comment = NoteService.createComment(note.id, 1, "Текст")
        NoteService.restoreComment(comment.id)
    }
}