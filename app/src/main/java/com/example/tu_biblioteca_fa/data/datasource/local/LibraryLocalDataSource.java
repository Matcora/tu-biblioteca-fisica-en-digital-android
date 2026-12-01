package com.example.tu_biblioteca_fa.data.datasource.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.tu_biblioteca_fa.domain.model.Book;
import com.example.tu_biblioteca_fa.domain.model.Highlight;
import com.example.tu_biblioteca_fa.domain.model.Note;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import java.util.ArrayList;
import java.util.List;

/**
 * Fuente de datos local para operaciones directas sobre SQLite de la biblioteca.
 */
public class LibraryLocalDataSource {

    private final LibraryDatabaseHelper dbHelper;

    public LibraryLocalDataSource(LibraryDatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_BOOKS + " ORDER BY created_at DESC", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToBook(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Book> getFavoriteBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_BOOKS + " WHERE is_favorite = 1 ORDER BY created_at DESC", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToBook(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Book> getRecentBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT b.* FROM " + LibraryDatabaseHelper.TABLE_BOOKS + " b " +
                        "LEFT JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON b.id = p.book_id " +
                        "GROUP BY b.id " +
                        "ORDER BY MAX(COALESCE(p.updated_at, b.created_at)) DESC LIMIT 5",
                null
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToBook(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Book> searchBooksAndNotes(String query) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String wild = "%" + query + "%";
        String sql = "SELECT DISTINCT b.* FROM " + LibraryDatabaseHelper.TABLE_BOOKS + " b " +
                "LEFT JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON b.id = p.book_id " +
                "LEFT JOIN " + LibraryDatabaseHelper.TABLE_HIGHLIGHTS + " h ON p.id = h.page_id " +
                "LEFT JOIN " + LibraryDatabaseHelper.TABLE_NOTES + " n ON p.id = n.page_id " +
                "WHERE b.title LIKE ? OR b.author LIKE ? OR b.category LIKE ? " +
                "OR p.edited_text LIKE ? OR h.selected_text LIKE ? OR n.content LIKE ? " +
                "ORDER BY b.created_at DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{wild, wild, wild, wild, wild, wild});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToBook(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public Book getBookById(String bookId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_BOOKS + " WHERE id = ?", new String[]{bookId});
        Book book = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                book = cursorToBook(cursor);
            }
            cursor.close();
        }
        return book;
    }

    public void toggleBookFavorite(String bookId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE " + LibraryDatabaseHelper.TABLE_BOOKS +
                " SET is_favorite = CASE WHEN is_favorite = 1 THEN 0 ELSE 1 END WHERE id = ?", new Object[]{bookId});
    }

    public ScannedPage getDefaultOrLatestPage() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_PAGES + " ORDER BY updated_at DESC LIMIT 1", null);
        ScannedPage page = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                page = cursorToPage(cursor);
            }
            cursor.close();
        }
        if (page != null) {
            loadHighlightsAndNotes(page);
        }
        return page;
    }

    public ScannedPage getPageById(String pageId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_PAGES + " WHERE id = ?", new String[]{pageId});
        ScannedPage page = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                page = cursorToPage(cursor);
            }
            cursor.close();
        }
        if (page != null) {
            loadHighlightsAndNotes(page);
        }
        return page;
    }

    public List<ScannedPage> getPagesForBook(String bookId) {
        List<ScannedPage> pages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_PAGES + " WHERE book_id = ? ORDER BY updated_at DESC", new String[]{bookId});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                ScannedPage page = cursorToPage(cursor);
                loadHighlightsAndNotes(page);
                pages.add(page);
            }
            cursor.close();
        }
        return pages;
    }

    public void savePage(ScannedPage page) {
        if (page == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("book_id", page.getBookId());
        cv.put("chapter_title", page.getChapterTitle());
        cv.put("page_number", page.getPageNumber());
        cv.put("raw_text", page.getRawText());
        cv.put("edited_text", page.getEditedText());
        cv.put("image_uri", page.getImageUri());
        cv.put("updated_at", page.getUpdatedAt());

        // Actualizar si existe para preservar claves foráneas (highlights y notes) sin disparar ON DELETE CASCADE
        int updatedRows = db.update(
                LibraryDatabaseHelper.TABLE_PAGES,
                cv,
                "id = ?",
                new String[]{page.getId()}
        );

        if (updatedRows == 0) {
            cv.put("id", page.getId());
            cv.put("created_at", page.getCreatedAt());
            db.insert(LibraryDatabaseHelper.TABLE_PAGES, null, cv);
        }

        updateBookStats(db, page.getBookId());
    }

    public void updatePageText(String pageId, String newText) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("edited_text", newText);
        cv.put("updated_at", System.currentTimeMillis());
        db.update(LibraryDatabaseHelper.TABLE_PAGES, cv, "id = ?", new String[]{pageId});
    }

    public void addHighlight(Highlight highlight) {
        if (highlight == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", highlight.getId());
        cv.put("page_id", highlight.getPageId());
        cv.put("selected_text", highlight.getSelectedText());
        cv.put("start_offset", highlight.getStartOffset());
        cv.put("end_offset", highlight.getEndOffset());
        cv.put("color_hex", highlight.getColorHex());
        cv.put("created_at", highlight.getCreatedAt());
        db.insertWithOnConflict(LibraryDatabaseHelper.TABLE_HIGHLIGHTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        updateBookStatsByPageId(db, highlight.getPageId());
    }

    public void removeHighlight(String highlightId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String bookId = findBookIdByHighlightId(db, highlightId);
        db.delete(LibraryDatabaseHelper.TABLE_HIGHLIGHTS, "id = ?", new String[]{highlightId});
        updateBookStats(db, bookId);
    }

    public void addNote(Note note) {
        if (note == null) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", note.getId());
        cv.put("page_id", note.getPageId());
        cv.put("content", note.getContent());
        cv.put("quote_anchor", note.getQuoteAnchor());
        cv.put("created_at", note.getCreatedAt());
        db.insertWithOnConflict(LibraryDatabaseHelper.TABLE_NOTES, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        updateBookStatsByPageId(db, note.getPageId());
    }

    public void removeNote(String noteId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String bookId = findBookIdByNoteId(db, noteId);
        db.delete(LibraryDatabaseHelper.TABLE_NOTES, "id = ?", new String[]{noteId});
        updateBookStats(db, bookId);
    }

    public int getTotalNotesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_NOTES, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTotalHighlightsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_HIGHLIGHTS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTotalPagesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_PAGES, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTotalBooksCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_BOOKS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    private void loadHighlightsAndNotes(ScannedPage page) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor hlCursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_HIGHLIGHTS + " WHERE page_id = ? ORDER BY start_offset ASC", new String[]{page.getId()});
        List<Highlight> highlights = new ArrayList<>();
        if (hlCursor != null) {
            while (hlCursor.moveToNext()) {
                highlights.add(new Highlight(
                        hlCursor.getString(hlCursor.getColumnIndexOrThrow("id")),
                        hlCursor.getString(hlCursor.getColumnIndexOrThrow("page_id")),
                        hlCursor.getString(hlCursor.getColumnIndexOrThrow("selected_text")),
                        hlCursor.getInt(hlCursor.getColumnIndexOrThrow("start_offset")),
                        hlCursor.getInt(hlCursor.getColumnIndexOrThrow("end_offset")),
                        hlCursor.getString(hlCursor.getColumnIndexOrThrow("color_hex")),
                        hlCursor.getLong(hlCursor.getColumnIndexOrThrow("created_at"))
                ));
            }
            hlCursor.close();
        }
        page.setHighlights(highlights);

        Cursor noteCursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_NOTES + " WHERE page_id = ? ORDER BY created_at DESC", new String[]{page.getId()});
        List<Note> notes = new ArrayList<>();
        if (noteCursor != null) {
            while (noteCursor.moveToNext()) {
                notes.add(new Note(
                        noteCursor.getString(noteCursor.getColumnIndexOrThrow("id")),
                        noteCursor.getString(noteCursor.getColumnIndexOrThrow("page_id")),
                        noteCursor.getString(noteCursor.getColumnIndexOrThrow("content")),
                        noteCursor.getString(noteCursor.getColumnIndexOrThrow("quote_anchor")),
                        noteCursor.getLong(noteCursor.getColumnIndexOrThrow("created_at"))
                ));
            }
            noteCursor.close();
        }
        page.setNotes(notes);
    }

    private void updateBookStatsByPageId(SQLiteDatabase db, String pageId) {
        if (pageId == null) return;
        String bookId = null;
        Cursor cursor = db.rawQuery("SELECT book_id FROM " + LibraryDatabaseHelper.TABLE_PAGES + " WHERE id = ?", new String[]{pageId});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                bookId = cursor.getString(0);
            }
            cursor.close();
        }
        updateBookStats(db, bookId);
    }

    private String findBookIdByNoteId(SQLiteDatabase db, String noteId) {
        if (noteId == null) return null;
        String bookId = null;
        Cursor cursor = db.rawQuery(
                "SELECT p.book_id FROM " + LibraryDatabaseHelper.TABLE_NOTES + " n " +
                        "JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON n.page_id = p.id WHERE n.id = ?",
                new String[]{noteId}
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                bookId = cursor.getString(0);
            }
            cursor.close();
        }
        return bookId;
    }

    private String findBookIdByHighlightId(SQLiteDatabase db, String highlightId) {
        if (highlightId == null) return null;
        String bookId = null;
        Cursor cursor = db.rawQuery(
                "SELECT p.book_id FROM " + LibraryDatabaseHelper.TABLE_HIGHLIGHTS + " h " +
                        "JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON h.page_id = p.id WHERE h.id = ?",
                new String[]{highlightId}
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                bookId = cursor.getString(0);
            }
            cursor.close();
        }
        return bookId;
    }

    private void updateBookStats(SQLiteDatabase db, String bookId) {
        if (bookId == null) return;
        db.execSQL("UPDATE " + LibraryDatabaseHelper.TABLE_BOOKS + " SET " +
                "page_count = (SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_PAGES + " WHERE book_id = ?), " +
                "highlight_count = (SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_HIGHLIGHTS + " h JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON h.page_id = p.id WHERE p.book_id = ?), " +
                "note_count = (SELECT COUNT(*) FROM " + LibraryDatabaseHelper.TABLE_NOTES + " n JOIN " + LibraryDatabaseHelper.TABLE_PAGES + " p ON n.page_id = p.id WHERE p.book_id = ?) " +
                "WHERE id = ?", new Object[]{bookId, bookId, bookId, bookId});
    }

    private Book cursorToBook(Cursor cursor) {
        return new Book(
                cursor.getString(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("author")),
                cursor.getString(cursor.getColumnIndexOrThrow("category")),
                cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                cursor.getInt(cursor.getColumnIndexOrThrow("page_count")),
                cursor.getInt(cursor.getColumnIndexOrThrow("highlight_count")),
                cursor.getInt(cursor.getColumnIndexOrThrow("note_count"))
        );
    }

    private ScannedPage cursorToPage(Cursor cursor) {
        return new ScannedPage(
                cursor.getString(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("book_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("chapter_title")),
                cursor.getInt(cursor.getColumnIndexOrThrow("page_number")),
                cursor.getString(cursor.getColumnIndexOrThrow("raw_text")),
                cursor.getString(cursor.getColumnIndexOrThrow("edited_text")),
                cursor.getString(cursor.getColumnIndexOrThrow("image_uri")),
                cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
        );
    }
}
