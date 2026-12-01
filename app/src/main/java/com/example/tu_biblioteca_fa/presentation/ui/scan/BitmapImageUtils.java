package com.example.tu_biblioteca_fa.presentation.ui.scan;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Utilidades para decodificar imágenes de cámara y galería con corrección EXIF,
 * control de memoria (submuestreo seguro) y recorte proporcional al visor.
 */
public final class BitmapImageUtils {

    private static final int MAX_OCR_DIMENSION = 2048;

    private BitmapImageUtils() {}

    public static Bitmap decodeFileWithExif(File file) throws IOException {
        if (file == null || !file.exists()) return null;

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_OCR_DIMENSION);
        Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        if (decoded == null) return null;

        ExifInterface exif = new ExifInterface(file.getAbsolutePath());
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        return applyExifOrientation(decoded, orientation);
    }

    public static Bitmap decodeUriWithExif(ContentResolver resolver, Uri uri) throws IOException {
        if (resolver == null || uri == null) return null;

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) return null;
            BitmapFactory.decodeStream(is, null, bounds);
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_OCR_DIMENSION);
        Bitmap decoded;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) return null;
            decoded = BitmapFactory.decodeStream(is, null, opts);
        }
        if (decoded == null) return null;

        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream exifStream = resolver.openInputStream(uri)) {
            if (exifStream != null) {
                ExifInterface exif = new ExifInterface(exifStream);
                orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (Exception ignored) {
            // Algunas URIs no exponen metadatos EXIF
        }
        return applyExifOrientation(decoded, orientation);
    }

    /**
     * Recorta proporcionalmente el bitmap capturado por cámara usando las proporciones del visor.
     */
    public static Bitmap cropToViewfinderRatio(Bitmap source, RectF frameRect, int viewWidth, int viewHeight) {
        if (source == null || frameRect == null || viewWidth <= 0 || viewHeight <= 0) {
            return source;
        }
        float leftRatio = clamp(frameRect.left / viewWidth, 0f, 0.9f);
        float topRatio = clamp(frameRect.top / viewHeight, 0f, 0.9f);
        float rightRatio = clamp(frameRect.right / viewWidth, leftRatio + 0.1f, 1f);
        float bottomRatio = clamp(frameRect.bottom / viewHeight, topRatio + 0.1f, 1f);

        int cropX = Math.round(source.getWidth() * leftRatio);
        int cropY = Math.round(source.getHeight() * topRatio);
        int cropW = Math.round(source.getWidth() * (rightRatio - leftRatio));
        int cropH = Math.round(source.getHeight() * (bottomRatio - topRatio));

        if (cropW < 64 || cropH < 64 || cropX + cropW > source.getWidth() || cropY + cropH > source.getHeight()) {
            return source;
        }

        Bitmap cropped = Bitmap.createBitmap(source, cropX, cropY, cropW, cropH);
        if (cropped != source) {
            source.recycle();
        }
        return cropped;
    }

    private static int calculateInSampleSize(int width, int height, int maxDim) {
        int inSampleSize = 1;
        while ((width / inSampleSize) > maxDim || (height / inSampleSize) > maxDim) {
            inSampleSize *= 2;
        }
        return Math.max(1, inSampleSize);
    }

    private static Bitmap applyExifOrientation(Bitmap bitmap, int orientation) {
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.postRotate(90f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.postRotate(180f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.postRotate(270f);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.preScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.preScale(1f, -1f);
                break;
            default:
                return bitmap;
        }
        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (rotated != bitmap) {
            bitmap.recycle();
        }
        return rotated;
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
