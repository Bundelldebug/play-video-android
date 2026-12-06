package com.oneuibook.play;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Material 3 Expressive + Google AI Era gradients & inner glow engine (ported from Prism GFx + Expressive).
 * Provides 5 Google product gradients, lower-edge inner rim glow, shape-morphing flow buttons,
 * M3E segmented list containers with bottom glow, M3E switches, thick bar-handle sliders, and gradient sparks.
 */
final class M3Expressive {
    private M3Expressive() {}

    static final int BLUE = 0, RED = 1, YELLOW = 2, GREEN = 3, INDIGO = 4, HUES = 5;
    static final int[][] PAIRS = {
            {0xFF3186FF, 0xFFA9A8FF},
            {0xFFFC413D, 0xFFFF63A1},
            {0xFFFFC700, 0xFFFFB6E8},
            {0xFF00AF57, 0xFF78C9FF},
            {0xFF7573FF, 0xFF78B8FF},
    };

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path rimClip = new Path();
    private static final RectF rimBox = new RectF();
    private static final RectF r = new RectF();
    private static final Path path = new Path();
    private static final PathInterpolator M3_SPATIAL = new PathInterpolator(0.2f, 0f, 0f, 1f);

    static int hue(int i) { return ((i % HUES) + HUES) % HUES; }
    static int base(int h) { return PAIRS[hue(h)][0]; }
    static int tail(int h) { return PAIRS[hue(h)][1]; }

    static boolean isLight(int color) {
        return 0.299f * ((color >> 16) & 255) + 0.587f * ((color >> 8) & 255) + 0.114f * (color & 255) > 168f;
    }

    static int ink(int h) {
        int b = base(h);
        return isLight(b) ? Ui.mix(b, 0xFF000000, 0.78f) : 0xFFFFFFFF;
    }

    static int[] colors(int h) { return new int[]{base(h), base(h), tail(h)}; }
    static float[] stops(float solid) { return new float[]{0f, solid, 1f}; }

    static Shader shader(int h, float l, float t, float r0, float b) {
        boolean wide = (r0 - l) > (b - t) * 1.6f;
        return wide
                ? new LinearGradient(l, 0, Math.max(l + 1, r0), 0, colors(h), stops(0.54f), Shader.TileMode.CLAMP)
                : new LinearGradient(0, t, 0, Math.max(t + 1, b), colors(h), stops(0.50f), Shader.TileMode.CLAMP);
    }

    static int surfaceHigh() { return Ui.dark ? 0xFF15234D : 0xFFE8F0FE; }
    static int surfaceContainer() { return Ui.dark ? 0xFF13151B : 0xFFFFFFFF; }

    /** Lower-edge inner glow + rising Google AI Design electric-blue bottom aura (matches google ai design.mp4 00:11-00:20 & 00:35-00:41). */
    static void rimLight(Canvas c, RectF box, float radius, int h, float alpha) {
        if (alpha <= 0.01f || box.isEmpty()) return;
        c.save();
        rimClip.reset();
        rimClip.addRoundRect(box, radius, radius, Path.Direction.CW);
        c.clipPath(rimClip);
        // 1) Soft rising bottom aura wash inside the lower third of the card/bar
        float auraH = Math.min(box.height() * 0.52f, Ui.dpf(72));
        LinearGradient wash = new LinearGradient(0, box.bottom - auraH, 0, box.bottom,
                new int[]{base(h) & 0x00FFFFFF, Ui.alpha(base(h), (Ui.dark ? 0.34f : 0.22f) * alpha), Ui.alpha(tail(h), (Ui.dark ? 0.46f : 0.30f) * alpha)},
                new float[]{0f, 0.58f, 1f}, Shader.TileMode.CLAMP);
        rim.setStyle(Paint.Style.FILL);
        rim.setShader(wash);
        rim.setAlpha(255);
        c.drawRect(box.left, box.bottom - auraH, box.right, box.bottom, rim);
        // 2) Bright luminous lower-edge hairline rim
        float from = box.bottom - Math.min(box.height() * 0.78f, Ui.dpf(84));
        LinearGradient g = new LinearGradient(0, from, 0, box.bottom,
                new int[]{base(h) & 0x00FFFFFF, base(h), tail(h)}, stops(0.62f), Shader.TileMode.CLAMP);
        rim.setShader(g);
        rim.setStyle(Paint.Style.STROKE);
        float[] widths = {12f, 6f, 2.2f};
        float[] strength = {0.16f, 0.32f, 0.96f};
        for (int i = 0; i < widths.length; i++) {
            rim.setStrokeWidth(Ui.dpf(widths[i]));
            rim.setAlpha(Math.round(255 * Ui.clamp(strength[i] * alpha, 0f, 1f)));
            rimBox.set(box);
            c.drawRoundRect(rimBox, radius, radius, rim);
        }
        rim.setShader(null);
        rim.setAlpha(255);
        c.restore();
    }

    /** Opaque Material 3 Expressive elevated surface with Google AI Design rising bottom aura glow. */
    static void drawSurface(Canvas c, RectF box, float rad, float alpha) {
        if (alpha <= 0.005f || box.isEmpty()) return;
        float rr = Math.min(rad, Math.min(box.width(), box.height()) / 2f);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Ui.alpha(Ui.dark ? 0xFF141824 : 0xFFFFFFFF, alpha));
        p.setShadowLayer(Ui.dpf(14), 0, Ui.dpf(4), Ui.alpha(Ui.dark ? 0xFF0A2468 : 0xFF3186FF, alpha * (Ui.dark ? 0.55f : 0.22f)));
        c.drawRoundRect(box, rr, rr, p);
        p.clearShadowLayer();
        rimLight(c, box, rr, BLUE, alpha * (Ui.dark ? 0.92f : 0.65f));
    }

    /** Shape-morphing gradient pill with tap color-flow sweep and bottom rim glow. */
    static final class Fill extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final Path clip = new Path();
        private final float rest, held;
        private float sel, press;
        private boolean down;
        private ValueAnimator run, sweep;
        private Shader sh;
        private int hue = BLUE;
        private float flow = 1f;

        Fill(float sel, float restDp, float pressedDp) {
            this.sel = sel;
            this.rest = Ui.dpf(restDp);
            this.held = Ui.dpf(pressedDp);
        }

        Fill hue(int h) { hue = M3Expressive.hue(h); sh = null; invalidateSelf(); return this; }

        private void ignite() {
            if (sweep != null) sweep.cancel();
            sweep = ValueAnimator.ofFloat(0f, 1f);
            sweep.setDuration(720);
            sweep.setInterpolator(M3_SPATIAL);
            sweep.addUpdateListener(a -> { flow = (float) a.getAnimatedValue(); invalidateSelf(); });
            sweep.start();
        }

        private float radius() {
            float full = Math.min(box.width(), box.height()) / 2f;
            return Ui.lerp(Math.min(rest, full), Math.min(held, full), press);
        }

        @Override protected void onBoundsChange(android.graphics.Rect b) { sh = null; }

        @Override public void draw(Canvas c) {
            box.set(getBounds());
            if (box.isEmpty()) return;
            float rad = radius();
            paint.setShader(null);
            if (sel < 1f) {
                paint.setColor(surfaceHigh());
                c.drawRoundRect(box, rad, rad, paint);
            }
            if (sel > 0f) {
                if (sh == null) sh = shader(hue, box.left, box.top, box.right, box.bottom);
                paint.setColor(0xFFFFFFFF);
                paint.setShader(sh);
                paint.setAlpha(Math.round(255 * sel));
                c.drawRoundRect(box, rad, rad, paint);
                paint.setShader(null);
            }
            if (press > 0f) {
                paint.setColor(Ui.alpha(sel > 0.5f ? 0xFFFFFFFF : Ui.text(), 0.10f * press));
                c.drawRoundRect(box, rad, rad, paint);
                if (sel <= 0.5f) rimLight(c, box, rad, hue, press);
            }
            if (flow > 0f && flow < 1f) {
                float fade = 1f - flow;
                float head = box.left + box.width() * (flow * 1.7f - 0.2f), reach = Math.max(1f, box.width() * 0.55f);
                int mid = sel > 0.5f ? 0xFFFFFFFF : base(hue);
                int end = sel > 0.5f ? 0xFFFFFFFF : tail(hue);
                light.setShader(new LinearGradient(head - reach, 0, head + reach * 0.5f, 0,
                        new int[]{mid & 0x00FFFFFF, Ui.alpha(mid, 0.48f * fade), Ui.alpha(end, 0.60f * fade), end & 0x00FFFFFF},
                        new float[]{0f, 0.5f, 0.72f, 1f}, Shader.TileMode.CLAMP));
                c.save();
                clip.reset();
                clip.addRoundRect(box, rad, rad, Path.Direction.CW);
                c.clipPath(clip);
                c.drawRect(box, light);
                c.restore();
                light.setShader(null);
                if (sel <= 0.5f) rimLight(c, box, rad, hue, Math.min(1f, fade * 1.5f));
            }
        }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int s : state) if (s == android.R.attr.state_pressed) now = true;
            if (now == down) return false;
            down = now;
            if (run != null) run.cancel();
            if (!ValueAnimator.areAnimatorsEnabled()) { press = now ? 1f : 0f; invalidateSelf(); return true; }
            if (!now) ignite();
            run = ValueAnimator.ofFloat(press, now ? 1f : 0f);
            run.setDuration(now ? 120 : 320);
            run.setInterpolator(M3_SPATIAL);
            run.addUpdateListener(a -> { press = Ui.clamp((float) a.getAnimatedValue(), 0f, 1f); invalidateSelf(); });
            run.start();
            return true;
        }

        @Override public void getOutline(Outline o) { box.set(getBounds()); o.setRoundRect(getBounds(), radius()); }
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Gradient shaped icon tile (rotating Google product hues across rows). */
    static final class ShapeTile extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final int hue;

        ShapeTile(int hueIndex) { this.hue = M3Expressive.hue(hueIndex); }

        @Override public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) return;
            box.set(b);
            float rad = (hue % 2 == 0) ? Math.min(box.width(), box.height()) * 0.36f : Math.min(box.width(), box.height()) * 0.5f;
            paint.setColor(0xFFFFFFFF);
            paint.setShader(shader(hue, box.left, box.top, box.right, box.bottom));
            c.drawRoundRect(box, rad, rad, paint);
            paint.setShader(null);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** 4-point Google product gradient spark leading a section title. */
    static void decorateTitle(TextView t) {
        if (!Ui.eStyle || t == null) return;
        final int size = Ui.dp(14);
        final int h = hue(Math.abs(String.valueOf(t.getText()).hashCode()));
        Drawable d = new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path star = new Path();
            @Override public void draw(Canvas c) {
                android.graphics.Rect b = getBounds();
                float cx = b.exactCenterX(), cy = b.exactCenterY(), half = b.width() / 2f;
                star.reset();
                star.moveTo(cx, cy - half);
                star.quadTo(cx, cy, cx + half, cy);
                star.quadTo(cx, cy, cx, cy + half);
                star.quadTo(cx, cy, cx - half, cy);
                star.quadTo(cx, cy, cx, cy - half);
                star.close();
                paint.setShader(shader(h, b.left, b.top, b.right, b.bottom));
                c.drawPath(star, paint);
            }
            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
        d.setBounds(0, 0, size, size);
        t.setCompoundDrawablesRelative(d, null, null, null);
        t.setCompoundDrawablePadding(Ui.dp(7));
        t.setGravity(android.view.Gravity.CENTER_VERTICAL);
    }

    /** M3E Segmented list container: large 26dp outer corners, 6dp inner corners, 2dp seam, bottom blue radial glow. */
    static final class Segments extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path seg = new Path();
        private final RectF box = new RectF();
        private final float[] radii = new float[8];
        private final Matrix m = new Matrix();
        private final RadialGradient light = new RadialGradient(0, 0, 1,
                new int[]{Ui.alpha(base(BLUE), Ui.dark ? 0.28f : 0.16f), base(BLUE) & 0x00FFFFFF}, null, Shader.TileMode.CLAMP);

        Segments(Context c) {
            super(c);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
        }

        private boolean isSeg(View v) { return v.getVisibility() == VISIBLE && v.getHeight() > Ui.dp(4); }

        @Override protected void onDraw(Canvas c) {
            int first = -1, last = -1;
            for (int i = 0; i < getChildCount(); i++) {
                if (!isSeg(getChildAt(i))) continue;
                if (first < 0) first = i;
                last = i;
            }
            float outer = Ui.dpf(26), inner = Ui.dpf(6), seam = Ui.dpf(1.25f);
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (!isSeg(v)) continue;
                box.set(v.getLeft(), v.getTop() + (i == first ? 0 : seam), v.getRight(), v.getBottom() - (i == last ? 0 : seam));
                boolean held = v.isPressed();
                float top = held ? outer : (i == first ? outer : inner);
                float bot = held ? outer : (i == last ? outer : inner);
                for (int k = 0; k < 4; k++) radii[k] = top;
                for (int k = 4; k < 8; k++) radii[k] = bot;
                seg.reset();
                seg.addRoundRect(box, radii, Path.Direction.CW);
                paint.setShader(null);
                paint.setColor(held ? Ui.mix(surfaceContainer(), base(BLUE), 0.16f) : surfaceContainer());
                c.drawPath(seg, paint);
                if (i == last) {
                    float rx = box.width() * 0.85f, ry = Math.min(Ui.dpf(96), box.height() * 1.15f);
                    m.setScale(Math.max(1f, rx), Math.max(1f, ry));
                    m.postTranslate(box.centerX(), box.bottom + ry * 0.08f);
                    light.setLocalMatrix(m);
                    paint.setColor(0xFFFFFFFF);
                    paint.setShader(light);
                    c.drawPath(seg, paint);
                    paint.setShader(null);
                    rimLight(c, box, outer, BLUE, Ui.dark ? 0.88f : 0.58f);
                }
            }
        }

        @Override public void childDrawableStateChanged(View child) { super.childDrawableStateChanged(child); invalidate(); }
        @Override protected void onLayout(boolean ch, int l, int t, int r0, int b) { super.onLayout(ch, l, t, r0, b); invalidate(); }
    }

    /** M3E switch with Google product gradient track when ON and growing thumb. */
    static void drawSwitch(Canvas c, float w, float h, float pos, float press) {
        float tw = Ui.dpf(52), th = Ui.dpf(32), left = (w - tw) / 2f, top = (h - th) / 2f;
        float on = Ui.clamp(pos, 0f, 1f), pr = Ui.clamp(press, 0f, 1f);
        r.set(left, top, left + tw, top + th);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(surfaceHigh());
        c.drawRoundRect(r, th / 2f, th / 2f, p);
        if (on < 1f) {
            float sw = Ui.dpf(2);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor(Ui.alpha(Ui.text2(), (1f - on) * 0.9f));
            r.inset(sw / 2f, sw / 2f);
            c.drawRoundRect(r, r.height() / 2f, r.height() / 2f, p);
            r.inset(-sw / 2f, -sw / 2f);
            p.setStyle(Paint.Style.FILL);
        }
        if (on > 0f) {
            p.setColor(0xFFFFFFFF);
            p.setShader(shader(BLUE, r.left, r.top, r.right, r.bottom));
            p.setAlpha(Math.round(255 * on));
            c.drawRoundRect(r, th / 2f, th / 2f, p);
            p.setShader(null);
        }
        float cx = left + th / 2f + (tw - th) * on, cy = h / 2f;
        float rad = Ui.lerp(Ui.lerp(Ui.dpf(8), Ui.dpf(12), on), Ui.dpf(14), pr);
        p.setColor(Ui.mix(Ui.text2() | 0xFF000000, 0xFFFFFFFF, on));
        c.drawCircle(cx, cy, rad, p);
        if (on > 0.55f) Icons.draw(c, Icons.CHECK, cx, cy, rad * 1.25f, Ui.alpha(0xFF3F5FD8, (on - 0.55f) / 0.45f));
    }

    /** M3E thick two-part slider split by a bar handle with Google gradient active track. */
    static void drawSlider(Canvas c, float left, float right, float cy, float value, float press, int rest, int handleCol) {
        float v = Ui.clamp(value, 0f, 1f), pr = Ui.clamp(press, 0f, 1f);
        float track = Ui.dpf(14), handle = Ui.dpf(28);
        float x = left + (right - left) * v;
        float hw = Ui.lerp(Ui.dpf(4), Ui.dpf(2), pr), gap = hw / 2f + Ui.dpf(5);
        float outer = track / 2f, inner = Math.min(outer, Ui.dpf(3));
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        if (x - gap > left + 1f) {
            r.set(left, cy - track / 2f, x - gap, cy + track / 2f);
            p.setColor(0xFFFFFFFF);
            p.setShader(shader(BLUE, left, 0, right, track));
            half(c, outer, inner);
            p.setShader(null);
        }
        if (right > x + gap + 1f) {
            r.set(x + gap, cy - track / 2f, right, cy + track / 2f);
            p.setColor(rest);
            half(c, inner, outer);
        }
        r.set(x - hw / 2f, cy - handle / 2f, x + hw / 2f, cy + handle / 2f);
        p.setColor(handleCol);
        c.drawRoundRect(r, hw / 2f, hw / 2f, p);
    }

    private static void half(Canvas c, float startR, float endR) {
        path.reset();
        path.addRoundRect(r, new float[]{startR, startR, endR, endR, endR, endR, startR, startR}, Path.Direction.CW);
        c.drawPath(path, p);
    }
}
