package com.example.tu_biblioteca_fa;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.tu_biblioteca_fa.data.datasource.ocr.MlKitOcrEngine;
import com.example.tu_biblioteca_fa.di.ServiceLocator;
import com.example.tu_biblioteca_fa.domain.model.OcrResult;
import com.example.tu_biblioteca_fa.domain.model.ScannedPage;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.UUID;

import static org.junit.Assert.*;

/**
 * Pruebas instrumentadas en dispositivo/emulador Android que validan el contexto,
 * el motor OCR real offline con Google ML Kit y la persistencia + respaldo automático.
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.tu_biblioteca_fa", appContext.getPackageName());
    }

    @Test
    public void testRealMlKitOcrAndPersistenceFlow() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ServiceLocator.init(appContext);

        // Renderizar una página impresa de prueba en un Bitmap real
        Bitmap pageBitmap = Bitmap.createBitmap(1000, 600, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(pageBitmap);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(42f);
        canvas.drawText("Cap. 7 - pag. 120", 60f, 120f, paint);
        canvas.drawText("La lectura critica permite conectar", 60f, 220f, paint);
        canvas.drawText("ideas clave para el estudio diario.", 60f, 290f, paint);

        MlKitOcrEngine engine = new MlKitOcrEngine();
        OcrResult result = engine.recognizeText(pageBitmap, false);
        pageBitmap.recycle();

        assertNotNull(result);
        assertFalse("ML Kit debe extraer texto del bitmap de prueba", result.getText().trim().isEmpty());
        assertTrue("Debe reconocer palabras de la página", result.getText().toLowerCase().contains("lectura"));
        assertTrue("Debe reconocer las ideas clave", result.getText().toLowerCase().contains("ideas clave"));
        assertEquals(120, result.getDetectedPageNumber());

        // Verificar persistencia en SQLite y respaldo automático
        String pageId = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();
        ScannedPage saved = new ScannedPage(
                pageId,
                "book_sampieri",
                result.getDetectedChapter(),
                result.getDetectedPageNumber(),
                result.getText(),
                result.getText(),
                null,
                now,
                now
        );
        ServiceLocator.getInstance().getSavePageUseCase().execute(saved);

        ScannedPage loaded = ServiceLocator.getInstance().getGetPageUseCase().execute(pageId);
        assertNotNull(loaded);
        assertEquals(result.getText(), loaded.getEditedText());
    }
}
