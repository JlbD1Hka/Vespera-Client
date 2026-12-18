package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.R;

/**
 * Vespera: фон-картинка с фиолетовыми волнами для экранов приложения.
 * Картинка лежит в res/drawable-nodpi/vespera_bg.webp, растягивается на весь экран без искажений (обрезается по краям).
 */
public class VesperaBackground extends Drawable {

    private static Bitmap cached;

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Paint fallbackPaint = new Paint();
    private final Rect src = new Rect();
    private final Bitmap bitmap;

    public VesperaBackground(Context context) {
        fallbackPaint.setColor(0xFF050308);
        bitmap = load(context);
    }

    private static synchronized Bitmap load(Context context) {
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap full = BitmapFactory.decodeResource(context.getResources(), R.drawable.vespera_bg, options);
            if (full != null) {
                int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
                if (screenWidth > 0 && full.getWidth() > screenWidth) {
                    int height = Math.round(full.getHeight() * (screenWidth / (float) full.getWidth()));
                    Bitmap scaled = Bitmap.createScaledBitmap(full, screenWidth, height, true);
                    if (scaled != full) {
                        full.recycle();
                    }
                    full = scaled;
                }
            }
            cached = full;
        } catch (Throwable ignore) {
            cached = null;
        }
        return cached;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        if (bitmap == null || bitmap.isRecycled()) {
            canvas.drawRect(bounds, fallbackPaint);
            return;
        }
        final float scale = Math.max(bounds.width() / (float) bitmap.getWidth(), bounds.height() / (float) bitmap.getHeight());
        final int srcWidth = Math.min(bitmap.getWidth(), Math.round(bounds.width() / scale));
        final int srcHeight = Math.min(bitmap.getHeight(), Math.round(bounds.height() / scale));
        final int left = (bitmap.getWidth() - srcWidth) / 2;
        final int top = (bitmap.getHeight() - srcHeight) / 2;
        src.set(left, top, left + srcWidth, top + srcHeight);
        canvas.drawBitmap(bitmap, src, bounds, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
