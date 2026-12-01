package com.example.tu_biblioteca_fa.data.datasource.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.UUID;

/**
 * Gestor de la base de datos SQLite para persistencia local de la biblioteca,
 * páginas escaneadas, subrayados, notas y bitácora de respaldo.
 */
public class LibraryDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tu_biblioteca.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_BOOKS = "books";
    public static final String TABLE_PAGES = "pages";
    public static final String TABLE_HIGHLIGHTS = "highlights";
    public static final String TABLE_NOTES = "notes";
    public static final String TABLE_BACKUP_LOGS = "backup_logs";

    public LibraryDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_BOOKS + " (" +
                "id TEXT PRIMARY KEY, " +
                "title TEXT NOT NULL, " +
                "author TEXT, " +
                "category TEXT, " +
                "is_favorite INTEGER DEFAULT 0, " +
                "created_at INTEGER, " +
                "page_count INTEGER DEFAULT 0, " +
                "highlight_count INTEGER DEFAULT 0, " +
                "note_count INTEGER DEFAULT 0);");

        db.execSQL("CREATE TABLE " + TABLE_PAGES + " (" +
                "id TEXT PRIMARY KEY, " +
                "book_id TEXT NOT NULL, " +
                "chapter_title TEXT, " +
                "page_number INTEGER, " +
                "raw_text TEXT, " +
                "edited_text TEXT, " +
                "image_uri TEXT, " +
                "created_at INTEGER, " +
                "updated_at INTEGER, " +
                "FOREIGN KEY (book_id) REFERENCES " + TABLE_BOOKS + "(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE " + TABLE_HIGHLIGHTS + " (" +
                "id TEXT PRIMARY KEY, " +
                "page_id TEXT NOT NULL, " +
                "selected_text TEXT NOT NULL, " +
                "start_offset INTEGER, " +
                "end_offset INTEGER, " +
                "color_hex TEXT, " +
                "created_at INTEGER, " +
                "FOREIGN KEY (page_id) REFERENCES " + TABLE_PAGES + "(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
                "id TEXT PRIMARY KEY, " +
                "page_id TEXT NOT NULL, " +
                "content TEXT NOT NULL, " +
                "quote_anchor TEXT, " +
                "created_at INTEGER, " +
                "FOREIGN KEY (page_id) REFERENCES " + TABLE_PAGES + "(id) ON DELETE CASCADE);");

        db.execSQL("CREATE TABLE " + TABLE_BACKUP_LOGS + " (" +
                "id TEXT PRIMARY KEY, " +
                "timestamp INTEGER, " +
                "description TEXT, " +
                "items_synced INTEGER, " +
                "successful INTEGER, " +
                "security_hash TEXT);");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIGHLIGHTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BACKUP_LOGS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long now = System.currentTimeMillis();

        // 1. Libro principal: Metodología de la Investigación (Prototipo oficial)
        String bookId1 = "book_sampieri";
        ContentValues book1 = new ContentValues();
        book1.put("id", bookId1);
        book1.put("title", "Metodología de la Investigación");
        book1.put("author", "Roberto Hernández Sampieri");
        book1.put("category", "Metodología / Universidad");
        book1.put("is_favorite", 1);
        book1.put("created_at", now - 86400000L * 2);
        book1.put("page_count", 1);
        book1.put("highlight_count", 2);
        book1.put("note_count", 1);
        db.insert(TABLE_BOOKS, null, book1);

        // Página 45 - Cap. 3 (tal como se ve en el boceto)
        String pageId1 = "page_sampieri_45";
        String sampleText = "El planteamiento del problema es el centro del método científico de investigación. " +
                "Consiste en afinar y estructurar más formalmente la idea de investigación. " +
                "Un problema correctamente planteado está parcialmente resuelto; a mayor exactitud corresponden más posibilidades de obtener una solución satisfactoria. " +
                "El investigador debe ser capaz no sólo de conceptualizar el problema, sino también de verbalizarlo de forma clara, precisa y accesible.";

        ContentValues page1 = new ContentValues();
        page1.put("id", pageId1);
        page1.put("book_id", bookId1);
        page1.put("chapter_title", "Cap. 3 · pág. 45");
        page1.put("page_number", 45);
        page1.put("raw_text", sampleText);
        page1.put("edited_text", sampleText);
        page1.put("created_at", now - 86400000L * 2);
        page1.put("updated_at", now - 3600000L);
        db.insert(TABLE_PAGES, null, page1);

        // Subrayados en tono Ámbar del folleto (#F7CC8D)
        ContentValues hl1 = new ContentValues();
        hl1.put("id", "hl_1");
        hl1.put("page_id", pageId1);
        hl1.put("selected_text", "El planteamiento del problema es el centro del método científico de investigación.");
        hl1.put("start_offset", 0);
        hl1.put("end_offset", 82);
        hl1.put("color_hex", "#F7CC8D");
        hl1.put("created_at", now - 7200000L);
        db.insert(TABLE_HIGHLIGHTS, null, hl1);

        ContentValues hl2 = new ContentValues();
        hl2.put("id", "hl_2");
        hl2.put("page_id", pageId1);
        hl2.put("selected_text", "Un problema correctamente planteado está parcialmente resuelto;");
        hl2.put("start_offset", 158);
        hl2.put("end_offset", 221);
        hl2.put("color_hex", "#F7CC8D");
        hl2.put("created_at", now - 3600000L);
        db.insert(TABLE_HIGHLIGHTS, null, hl2);

        // Nota inicial idéntica a la pantalla 2 del prototipo de baja fidelidad
        ContentValues note1 = new ContentValues();
        note1.put("id", "note_1");
        note1.put("page_id", pageId1);
        note1.put("content", "Nota: repasar para el parcial");
        note1.put("quote_anchor", "El planteamiento del problema");
        note1.put("created_at", now - 3600000L);
        db.insert(TABLE_NOTES, null, note1);

        // 2. Libro secundario: Economía y Sociedad (Max Weber)
        String bookId2 = "book_weber";
        ContentValues book2 = new ContentValues();
        book2.put("id", bookId2);
        book2.put("title", "Economía y Sociedad");
        book2.put("author", "Max Weber");
        book2.put("category", "Ciencias Sociales");
        book2.put("is_favorite", 0);
        book2.put("created_at", now - 86400000L * 4);
        book2.put("page_count", 1);
        book2.put("highlight_count", 1);
        book2.put("note_count", 1);
        db.insert(TABLE_BOOKS, null, book2);

        String pageId2 = "page_weber_12";
        String weberText = "Debe entenderse por sociología una ciencia que pretende entender, interpretándola, la acción social para de esa manera explicarla causalmente en su desarrollo y efectos.";
        ContentValues page2 = new ContentValues();
        page2.put("id", pageId2);
        page2.put("book_id", bookId2);
        page2.put("chapter_title", "Cap. 1 · pág. 12");
        page2.put("page_number", 12);
        page2.put("raw_text", weberText);
        page2.put("edited_text", weberText);
        page2.put("created_at", now - 86400000L * 4);
        page2.put("updated_at", now - 86400000L * 2);
        db.insert(TABLE_PAGES, null, page2);

        ContentValues hl3 = new ContentValues();
        hl3.put("id", "hl_3");
        hl3.put("page_id", pageId2);
        hl3.put("selected_text", "la acción social para de esa manera explicarla causalmente");
        hl3.put("start_offset", 83);
        hl3.put("end_offset", 141);
        hl3.put("color_hex", "#F7CC8D");
        hl3.put("created_at", now - 86400000L * 2);
        db.insert(TABLE_HIGHLIGHTS, null, hl3);

        ContentValues note2 = new ContentValues();
        note2.put("id", "note_2");
        note2.put("page_id", pageId2);
        note2.put("content", "Concepto clave para el proyecto de sociología.");
        note2.put("quote_anchor", "la acción social");
        note2.put("created_at", now - 86400000L * 2);
        db.insert(TABLE_NOTES, null, note2);

        // 3. Tercer libro: Estructuras de Datos y Algoritmos (Mark Allen Weiss)
        String bookId3 = "book_weiss";
        ContentValues book3 = new ContentValues();
        book3.put("id", bookId3);
        book3.put("title", "Estructuras de Datos y Algoritmos");
        book3.put("author", "Mark Allen Weiss");
        book3.put("category", "Ingeniería / Computación");
        book3.put("is_favorite", 1);
        book3.put("created_at", now - 86400000L * 5);
        book3.put("page_count", 1);
        book3.put("highlight_count", 1);
        book3.put("note_count", 1);
        db.insert(TABLE_BOOKS, null, book3);

        String pageId3 = "page_weiss_78";
        String weissText = "El análisis de algoritmos es una disciplina fundamental de las ciencias de la computación que estima el tiempo de ejecución y el consumo de memoria de los programas según el orden de magnitud asintótico Big-O. " +
                "Un algoritmo eficiente minimiza la complejidad temporal O(n log n) frente al crecimiento cuadrático O(n^2).";
        ContentValues page3 = new ContentValues();
        page3.put("id", pageId3);
        page3.put("book_id", bookId3);
        page3.put("chapter_title", "Cap. 2 · pág. 78");
        page3.put("page_number", 78);
        page3.put("raw_text", weissText);
        page3.put("edited_text", weissText);
        page3.put("created_at", now - 86400000L * 5);
        page3.put("updated_at", now - 86400000L * 3);
        db.insert(TABLE_PAGES, null, page3);

        ContentValues hl4 = new ContentValues();
        hl4.put("id", "hl_4");
        hl4.put("page_id", pageId3);
        hl4.put("selected_text", "minimiza la complejidad temporal O(n log n)");
        hl4.put("start_offset", 232);
        hl4.put("end_offset", 275);
        hl4.put("color_hex", "#CEDCF0");
        hl4.put("created_at", now - 86400000L * 3);
        db.insert(TABLE_HIGHLIGHTS, null, hl4);

        ContentValues note3 = new ContentValues();
        note3.put("id", "note_3");
        note3.put("page_id", pageId3);
        note3.put("content", "Comparar MergeSort vs QuickSort en el taller.");
        note3.put("quote_anchor", "complejidad temporal O(n log n)");
        note3.put("created_at", now - 86400000L * 3);
        db.insert(TABLE_NOTES, null, note3);

        // Bitácora inicial de respaldo (Estrategia 1)
        ContentValues log1 = new ContentValues();
        log1.put("id", UUID.randomUUID().toString());
        log1.put("timestamp", now - 1800000L);
        log1.put("description", "Respaldo automático exitoso en la nube");
        log1.put("items_synced", 7);
        log1.put("successful", 1);
        log1.put("security_hash", "SHA256:7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069");
        db.insert(TABLE_BACKUP_LOGS, null, log1);
    }
}
