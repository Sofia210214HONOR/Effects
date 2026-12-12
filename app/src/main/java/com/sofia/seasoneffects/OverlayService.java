package com.sofia.seasoneffects;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.View;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private EffectView effectView;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String type = intent != null ? intent.getStringExtra("TYPE") : "SNOW";
        if (type == null) type = "SNOW";

        if (windowManager == null) {
            windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        }

        if (effectView == null) {
            effectView = new EffectView(this, type);
            int layoutFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;

            WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    layoutFlag,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);

            windowManager.addView(effectView, params);
        } else {
            effectView.setEffectType(type);
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (effectView != null && windowManager != null) {
            windowManager.removeView(effectView);
            effectView = null;
        }
    }

    private static class EffectView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<Particle> particles = new ArrayList<>();
        private final Random random = new Random();
        private String emoji = "❄️";
        private boolean isRain = false;

        public EffectView(Context context, String type) {
            super(context);
            setEffectType(type);
        }

        public void setEffectType(String type) {
            isRain = false;
            switch (type) {
                case "AUTUMN": emoji = "🍂"; break;
                case "LEAVES": emoji = "🍃"; break;
                case "RAIN": emoji = "💧"; isRain = true; break;
                case "SAKURA": emoji = "🌸"; break;
                default: emoji = "❄️"; break;
            }
            particles.clear();
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            particles.clear();
            for (int i = 0; i < 35; i++) {
                particles.add(createParticle(w, h, true));
            }
        }

        private Particle createParticle(int w, int h, boolean randomY) {
            Particle p = new Particle();
            p.x = random.nextFloat() * Math.max(w, 1);
            p.y = randomY ? random.nextFloat() * Math.max(h, 1) : -60f;
            p.size = 32f + random.nextFloat() * 28f;
            p.speedY = isRain ? (14f + random.nextFloat() * 10f) : (3f + random.nextFloat() * 4f);
            p.drift = isRain ? 0f : (random.nextFloat() - 0.5f) * 2.5f;
            return p;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w == 0 || h == 0) return;

            if (particles.isEmpty()) {
                for (int i = 0; i < 35; i++) {
                    particles.add(createParticle(w, h, true));
                }
            }

            for (int i = 0; i < particles.size(); i++) {
                Particle p = particles.get(i);
                paint.setTextSize(p.size);
                canvas.drawText(emoji, p.x, p.y, paint);

                p.y += p.speedY;
                p.x += p.drift;

                if (p.y > h + 60) {
                    particles.set(i, createParticle(w, h, false));
                }
            }
            postInvalidateDelayed(25);
        }

        private static class Particle {
            float x, y, size, speedY, drift;
        }
    }
}
