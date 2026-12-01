package com.example.tu_biblioteca_fa.presentation.ui.scan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.tu_biblioteca_fa.R;

/**
 * Vista personalizada que dibuja el encuadre con guías punteadas, esquineros Ámbar (#F2A541)
 * y retícula sobre Azul Marino (#10264A) siguiendo la identidad visual del folleto.
 */
public class ViewfinderView extends View {

    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cornerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cornerBracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF frameRect = new RectF();
    private boolean autoCropActive = true;
    private float density = 1f;

    public ViewfinderView(Context context) {
        super(context);
        init(context);
    }

    public ViewfinderView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ViewfinderView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        int amber = ContextCompat.getColor(context, R.color.brand_amber);
        int cream = ContextCompat.getColor(context, R.color.background_cream);

        // Scrim semitransparente en Azul Marino Profundo (#10264A)
        scrimPaint.setColor(Color.parseColor("#9910264A"));
        scrimPaint.setStyle(Paint.Style.FILL);

        borderPaint.setColor(cream);
        borderPaint.setStrokeWidth(2f * density);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setPathEffect(new DashPathEffect(new float[]{8f * density, 6f * density}, 0));

        cornerPaint.setColor(amber);
        cornerPaint.setStyle(Paint.Style.FILL);

        cornerBracketPaint.setColor(amber);
        cornerBracketPaint.setStrokeWidth(3.5f * density);
        cornerBracketPaint.setStyle(Paint.Style.STROKE);
        cornerBracketPaint.setStrokeCap(Paint.Cap.ROUND);

        crossPaint.setColor(Color.parseColor("#33FBF6EA"));
        crossPaint.setStrokeWidth(1.2f * density);
        crossPaint.setStyle(Paint.Style.STROKE);

        textPaint.setColor(cream);
        textPaint.setTextSize(14f * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    public void setAutoCropActive(boolean active) {
        this.autoCropActive = active;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float marginH = w * 0.10f;
        float marginTop = h * 0.18f;
        float marginBottom = h * 0.16f;
        frameRect.set(marginH, marginTop, w - marginH, h - marginBottom);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // 1. Máscara scrim fuera del encuadre
        canvas.drawRect(0, 0, width, frameRect.top, scrimPaint);
        canvas.drawRect(0, frameRect.top, frameRect.left, frameRect.bottom, scrimPaint);
        canvas.drawRect(frameRect.right, frameRect.top, width, frameRect.bottom, scrimPaint);
        canvas.drawRect(0, frameRect.bottom, width, height, scrimPaint);

        // 2. Líneas diagonales de referencia
        canvas.drawLine(frameRect.left, frameRect.top, frameRect.right, frameRect.bottom, crossPaint);
        canvas.drawLine(frameRect.left, frameRect.bottom, frameRect.right, frameRect.top, crossPaint);

        // 3. Borde punteado del marco
        canvas.drawRect(frameRect, borderPaint);

        // 4. Esquineros Ámbar Dorado (#F2A541) inspirados en el folleto
        float bracketLen = 22f * density;
        if (autoCropActive) {
            // Superior izquierdo
            canvas.drawLine(frameRect.left, frameRect.top + bracketLen, frameRect.left, frameRect.top, cornerBracketPaint);
            canvas.drawLine(frameRect.left, frameRect.top, frameRect.left + bracketLen, frameRect.top, cornerBracketPaint);
            // Superior derecho
            canvas.drawLine(frameRect.right - bracketLen, frameRect.top, frameRect.right, frameRect.top, cornerBracketPaint);
            canvas.drawLine(frameRect.right, frameRect.top, frameRect.right, frameRect.top + bracketLen, cornerBracketPaint);
            // Inferior izquierdo
            canvas.drawLine(frameRect.left, frameRect.bottom - bracketLen, frameRect.left, frameRect.bottom, cornerBracketPaint);
            canvas.drawLine(frameRect.left, frameRect.bottom, frameRect.left + bracketLen, frameRect.bottom, cornerBracketPaint);
            // Inferior derecho
            canvas.drawLine(frameRect.right - bracketLen, frameRect.bottom, frameRect.right, frameRect.bottom, cornerBracketPaint);
            canvas.drawLine(frameRect.right, frameRect.bottom - bracketLen, frameRect.right, frameRect.bottom, cornerBracketPaint);
        }

        float radius = 5.5f * density;
        canvas.drawCircle(frameRect.left, frameRect.top, radius, cornerPaint);
        canvas.drawCircle(frameRect.right, frameRect.top, radius, cornerPaint);
        canvas.drawCircle(frameRect.left, frameRect.bottom, radius, cornerPaint);
        canvas.drawCircle(frameRect.right, frameRect.bottom, radius, cornerPaint);

        // 5. Etiqueta inferior del encuadre
        canvas.drawText(
                getContext().getString(R.string.scan_instruction),
                width / 2.0f,
                frameRect.bottom + 26f * density,
                textPaint
        );
    }

    public RectF getFrameRect() {
        return frameRect;
    }
}
