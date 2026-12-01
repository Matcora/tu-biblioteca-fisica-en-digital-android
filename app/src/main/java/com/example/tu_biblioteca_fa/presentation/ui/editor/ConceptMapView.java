package com.example.tu_biblioteca_fa.presentation.ui.editor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.tu_biblioteca_fa.R;
import com.example.tu_biblioteca_fa.domain.model.ConceptMapData;
import com.example.tu_biblioteca_fa.domain.model.ConceptNode;
import com.example.tu_biblioteca_fa.domain.model.ConceptRelation;

/**
 * Vista personalizada para renderizado interactivo y arrastre táctil del Mapa Conceptual.
 * Estilizada con la paleta exacta del folleto (#10264A, #F2A541, #FBF6EA).
 */
public class ConceptMapView extends View {

    private ConceptMapData mapData;

    private final Paint nodePrimaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodeSecondaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodeInsightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textDarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgeLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF nodeRect = new RectF();
    private final Path arrowPath = new Path();

    private ConceptNode draggingNode = null;
    private float touchOffsetX = 0f;
    private float touchOffsetY = 0f;
    private float density = 1f;

    public ConceptMapView(Context context) {
        super(context);
        init(context);
    }

    public ConceptMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ConceptMapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;

        int navy = ContextCompat.getColor(context, R.color.brand_navy);
        int amber = ContextCompat.getColor(context, R.color.brand_amber);
        int insight = ContextCompat.getColor(context, R.color.map_node_insight);
        int cream = ContextCompat.getColor(context, R.color.background_cream);
        int line = ContextCompat.getColor(context, R.color.map_line);
        int secondaryText = ContextCompat.getColor(context, R.color.text_secondary);

        nodePrimaryPaint.setColor(navy);
        nodePrimaryPaint.setStyle(Paint.Style.FILL);

        nodeSecondaryPaint.setColor(amber);
        nodeSecondaryPaint.setStyle(Paint.Style.FILL);

        nodeInsightPaint.setColor(insight);
        nodeInsightPaint.setStyle(Paint.Style.FILL);

        textLightPaint.setColor(cream);
        textLightPaint.setTextSize(11.5f * density);
        textLightPaint.setTextAlign(Paint.Align.CENTER);
        textLightPaint.setFakeBoldText(true);

        textDarkPaint.setColor(navy);
        textDarkPaint.setTextSize(11.5f * density);
        textDarkPaint.setTextAlign(Paint.Align.CENTER);
        textDarkPaint.setFakeBoldText(true);

        edgePaint.setColor(line);
        edgePaint.setStrokeWidth(2f * density);
        edgePaint.setStyle(Paint.Style.STROKE);

        edgeLabelPaint.setColor(secondaryText);
        edgeLabelPaint.setTextSize(10f * density);
        edgeLabelPaint.setTextAlign(Paint.Align.CENTER);

        arrowPaint.setColor(navy);
        arrowPaint.setStyle(Paint.Style.FILL);
    }

    public void setMapData(ConceptMapData mapData) {
        this.mapData = mapData;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (mapData == null || mapData.getNodes().isEmpty()) return;

        int w = getWidth();
        int h = getHeight();
        float cardWidth = Math.min(w * 0.40f, 146f * density);
        float cardHeight = 42f * density;
        float cornerRadius = 10f * density;

        // 1. Dibujar relaciones y flechas
        for (ConceptRelation relation : mapData.getRelations()) {
            ConceptNode from = mapData.findNodeById(relation.getSourceNodeId());
            ConceptNode to = mapData.findNodeById(relation.getTargetNodeId());
            if (from != null && to != null) {
                float startX = from.getNormalizedX() * w;
                float startY = from.getNormalizedY() * h;
                float endX = to.getNormalizedX() * w;
                float endY = to.getNormalizedY() * h;

                canvas.drawLine(startX, startY, endX, endY, edgePaint);

                float midX = (startX + endX) / 2f;
                float midY = (startY + endY) / 2f - 5f * density;
                canvas.drawText(relation.getRelationLabel(), midX, midY, edgeLabelPaint);

                drawArrow(canvas, startX, startY, endX, endY);
            }
        }

        // 2. Dibujar nodos
        for (ConceptNode node : mapData.getNodes()) {
            float cx = node.getNormalizedX() * w;
            float cy = node.getNormalizedY() * h;

            nodeRect.set(cx - cardWidth / 2f, cy - cardHeight / 2f, cx + cardWidth / 2f, cy + cardHeight / 2f);

            boolean isSecondary = "SECONDARY".equals(node.getCategory());
            Paint paint = "PRIMARY".equals(node.getCategory()) ? nodePrimaryPaint :
                    (isSecondary ? nodeSecondaryPaint : nodeInsightPaint);
            Paint labelPaint = isSecondary ? textDarkPaint : textLightPaint;

            canvas.drawRoundRect(nodeRect, cornerRadius, cornerRadius, paint);

            String label = ellipsize(node.getLabel(), labelPaint, cardWidth - 14f * density);
            Paint.FontMetrics fm = labelPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(label, cx, textY, labelPaint);
        }
    }

    private String ellipsize(String text, Paint paint, float maxWidth) {
        if (text == null) return "";
        if (paint.measureText(text) <= maxWidth) return text;
        String suffix = "…";
        int end = text.length();
        while (end > 1 && paint.measureText(text.substring(0, end) + suffix) > maxWidth) {
            end--;
        }
        return text.substring(0, end).trim() + suffix;
    }

    private void drawArrow(Canvas canvas, float fromX, float fromY, float toX, float toY) {
        float deltaX = toX - fromX;
        float deltaY = toY - fromY;
        double angle = Math.atan2(deltaY, deltaX);
        float arrowLen = 9f * density;
        float offset = 26f * density;
        float targetX = (float) (toX - offset * Math.cos(angle));
        float targetY = (float) (toY - offset * Math.sin(angle));

        arrowPath.reset();
        arrowPath.moveTo(targetX, targetY);
        arrowPath.lineTo((float) (targetX - arrowLen * Math.cos(angle - Math.PI / 6)),
                (float) (targetY - arrowLen * Math.sin(angle - Math.PI / 6)));
        arrowPath.lineTo((float) (targetX - arrowLen * Math.cos(angle + Math.PI / 6)),
                (float) (targetY - arrowLen * Math.sin(angle + Math.PI / 6)));
        arrowPath.close();
        canvas.drawPath(arrowPath, arrowPaint);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mapData == null) return super.onTouchEvent(event);

        float x = event.getX();
        float y = event.getY();
        int w = getWidth();
        int h = getHeight();
        float hitX = 76f * density;
        float hitY = 28f * density;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (ConceptNode node : mapData.getNodes()) {
                    float nx = node.getNormalizedX() * w;
                    float ny = node.getNormalizedY() * h;
                    if (Math.abs(x - nx) < hitX && Math.abs(y - ny) < hitY) {
                        draggingNode = node;
                        touchOffsetX = nx - x;
                        touchOffsetY = ny - y;
                        return true;
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (draggingNode != null && w > 0 && h > 0) {
                    float newNx = Math.max(0.18f, Math.min(0.82f, (x + touchOffsetX) / w));
                    float newNy = Math.max(0.12f, Math.min(0.88f, (y + touchOffsetY) / h));
                    draggingNode.setNormalizedX(newNx);
                    draggingNode.setNormalizedY(newNy);
                    invalidate();
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (draggingNode != null) {
                    performClick();
                }
                draggingNode = null;
                break;
            case MotionEvent.ACTION_CANCEL:
                draggingNode = null;
                break;
        }
        return super.onTouchEvent(event);
    }
}
