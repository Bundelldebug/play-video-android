package com.oneuibook.play;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Reusable cards, video thumbnails, groups, toggles, and sliders. */
final class Widgets {
    private Widgets() {}

    static final LinearLayout.LayoutParams MW = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

    static RippleDrawable ripple() {
        return new RippleDrawable(ColorStateList.valueOf(Ui.pressed()), null, Ui.round(0xFFFFFFFF, 16));
    }

    static TextView section(Context c, String title) {
        TextView t = Ui.text(c, title, 21, Ui.bold, Ui.text());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(Ui.dp(20), Ui.dp(26), Ui.dp(18), Ui.dp(12));
        t.setLayoutParams(lp);
        return t;
    }

    static TextView caption(Context c, String text) {
        TextView t = Ui.text(c, text, 13, Ui.regular, Ui.text2());
        t.setSingleLine(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(Ui.dp(22), Ui.dp(4), Ui.dp(22), Ui.dp(10));
        t.setLayoutParams(lp);
        return t;
    }

    static LinearLayout rail(LinearLayout parent, int spacingDp) {
        HorizontalScrollView hs = new HorizontalScrollView(parent.getContext());
        hs.setHorizontalScrollBarEnabled(false);
        hs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hs.setClipToPadding(false);
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(Ui.dp(18), 0, Ui.dp(18 - spacingDp), 0);
        hs.addView(row);
        parent.addView(hs, MW);
        row.setTag(spacingDp);
        return row;
    }

    static int contentW(MainActivity m) {
        return Math.max(Ui.dp(260), Ui.screenW - (m == null ? 0 : m.sideInset() + m.contentInsetPx()));
    }

    /** Layered Liquid Glass card surface (frosted tint + diagonal specular sheen + crisp rim). */
    static Drawable glassSurface(float radiusDp, int accentTint) {
        float rad = Ui.dpf(radiusDp);
        int topCol = Ui.dark ? 0xCC1E222C : 0xF0FFFFFF;
        int botCol = Ui.dark ? 0xB8141720 : 0xDCF2F5FA;
        if (accentTint != 0) {
            topCol = Ui.mix(topCol, (accentTint & 0x00FFFFFF) | (topCol & 0xFF000000), Ui.dark ? 0.14f : 0.08f);
        }
        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topCol, botCol});
        base.setCornerRadius(rad);
        base.setStroke(Math.max(1, Ui.dp(1f)), Ui.dark ? 0x33FFFFFF : 0x1F000000);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Ui.dark ? 0x1FFFFFFF : 0x80FFFFFF, 0x00FFFFFF});
        sheen.setCornerRadius(rad);

        LayerDrawable ld = new LayerDrawable(new Drawable[]{base, sheen});
        int ins = Math.max(1, Ui.dp(1));
        ld.setLayerInset(1, ins, ins, ins, ins);
        return ld;
    }

    private static View glassFrameStroke(Context c, float radiusDp, int strokeColor) {
        View v = new View(c);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x00000000);
        g.setCornerRadius(Ui.dpf(radiusDp));
        g.setStroke(Math.max(1, Ui.dp(1f)), strokeColor);
        v.setBackground(g);
        return v;
    }

    static TextView frostedBadge(Context c, String text, int tintColor) {
        TextView t = Ui.text(c, text, 10.5f, Ui.bold, 0xFFFFFFFF);
        t.setPadding(Ui.dp(8), Ui.dp(3.5f), Ui.dp(8), Ui.dp(3.5f));
        int bg = tintColor != 0 ? Ui.alpha(tintColor, 0.84f) : 0x8C12151E;
        GradientDrawable g = Ui.round(bg, 100);
        g.setStroke(Math.max(1, Ui.dp(0.8f)), 0x4DFFFFFF);
        t.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(5);
        t.setLayoutParams(lp);
        return t;
    }

    /** Featured 16:10 Cinema Liquid Glass Hero Banner. */
    static View cinemaHeroCard(MainActivity m, VideoLibrary.Video v, boolean isContinue,
                               View.OnClickListener playClick, View.OnClickListener infoClick) {
        int cw = contentW(m);
        int w = Math.max(Ui.dp(240), cw - Ui.dp(32));
        int h = Math.min(Ui.dp(340), Math.max(Ui.dp(214), Math.round(w * 0.60f)));
        float rad = 26f;

        FrameLayout card = new FrameLayout(m);
        VideoLibrary.ThumbView tv = new VideoLibrary.ThumbView(m, rad);
        tv.bind(v);
        card.addView(tv, new FrameLayout.LayoutParams(w, h));

        View scrim = new View(m) {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            final RectF r = new RectF();
            @Override protected void onDraw(Canvas cv) {
                p.setShader(new LinearGradient(0, getHeight() * 0.18f, 0, getHeight(),
                        new int[]{0x00000000, 0x380A0C12, 0xCC090B11, 0xEB07090E},
                        new float[]{0f, 0.42f, 0.78f, 1f}, Shader.TileMode.CLAMP));
                r.set(0, 0, getWidth(), getHeight());
                cv.drawRoundRect(r, Ui.dpf(rad), Ui.dpf(rad), p);
            }
        };
        card.addView(scrim, new FrameLayout.LayoutParams(w, h));
        card.addView(glassFrameStroke(m, rad, 0x3DFFFFFF), new FrameLayout.LayoutParams(w, h));

        // Top badges row
        FrameLayout topRow = new FrameLayout(m);
        topRow.setPadding(Ui.dp(14), Ui.dp(14), Ui.dp(14), 0);
        TextView heroPill = frostedBadge(m, m.getString(isContinue ? R.string.hero_continue : R.string.hero_featured),
                isContinue ? Ui.ACCENT : 0);
        ((LinearLayout.LayoutParams) heroPill.getLayoutParams()).leftMargin = 0;
        topRow.addView(heroPill, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));

        LinearLayout rightBadges = new LinearLayout(m);
        rightBadges.setOrientation(LinearLayout.HORIZONTAL);
        String res = v.resolutionBadge();
        if (!res.isEmpty()) rightBadges.addView(frostedBadge(m, res, 0));
        if (v.hasSubtitle) rightBadges.addView(frostedBadge(m, "CC", Ui.ACCENT));
        topRow.addView(rightBadges, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));
        card.addView(topRow, new FrameLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        // Bottom content block
        LinearLayout bottom = new LinearLayout(m);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(Ui.dp(18), 0, Ui.dp(18), Ui.dp(16));

        TextView title = Ui.text(m, v.title, 20.5f, Ui.bold, 0xFFFFFFFF);
        title.setSingleLine(false);
        title.setMaxLines(2);
        title.setShadowLayer(Ui.dpf(6), 0, Ui.dpf(1.5f), 0x80000000);
        bottom.addView(title);

        long pos = VideoLibrary.getResume(v.key());
        StringBuilder meta = new StringBuilder();
        if (v.folder != null && !v.folder.isEmpty()) meta.append(v.folder);
        if (v.durationMs > 0) {
            if (meta.length() > 0) meta.append(" · ");
            if (pos > 3000) meta.append(Ui.time(pos)).append(" / ").append(Ui.time(v.durationMs));
            else meta.append(Ui.time(v.durationMs));
        }
        if (v.sizeBytes > 0) meta.append(" · ").append(Ui.size(v.sizeBytes));
        TextView sub = Ui.text(m, meta.toString(), 12.5f, Ui.medium, 0xCCFFFFFF);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(3);
        bottom.addView(sub, slp);

        if (isContinue && v.durationMs > 0 && pos > 3000) {
            float prog = Ui.clamp(pos / (float) v.durationMs, 0.03f, 1f);
            View bar = new View(m) {
                final Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas cv) {
                    float rh = getHeight() / 2f;
                    bp.setShader(null);
                    bp.setColor(0x40FFFFFF);
                    cv.drawRoundRect(0, 0, getWidth(), getHeight(), rh, rh, bp);
                    bp.setShader(new LinearGradient(0, 0, getWidth() * prog, 0,
                            Ui.ACCENT, 0xFFFFFFFF, Shader.TileMode.CLAMP));
                    cv.drawRoundRect(0, 0, Math.max(getHeight(), getWidth() * prog), getHeight(), rh, rh, bp);
                }
            };
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(4));
            plp.topMargin = Ui.dp(9);
            bottom.addView(bar, plp);
        }

        // Bottom actions: luminous primary play pill + frosted info orb
        LinearLayout actions = new LinearLayout(m);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(12);

        LinearLayout playPill = new LinearLayout(m);
        playPill.setOrientation(LinearLayout.HORIZONTAL);
        playPill.setGravity(Gravity.CENTER);
        playPill.setPadding(Ui.dp(16), Ui.dp(9), Ui.dp(18), Ui.dp(9));
        GradientDrawable ppBg = Ui.round(Ui.ACCENT, 100);
        ppBg.setStroke(Math.max(1, Ui.dp(0.8f)), 0x4DFFFFFF);
        playPill.setBackground(ppBg);
        playPill.addView(new Icons.IconView(m, Icons.PLAY, 15, 0xFFFFFFFF), new LinearLayout.LayoutParams(Ui.dp(16), Ui.dp(16)));
        TextView playLabel = Ui.text(m, m.getString(isContinue ? R.string.hero_continue : R.string.hero_watch_now),
                13.5f, Ui.bold, 0xFFFFFFFF);
        playLabel.setPadding(Ui.dp(7), 0, 0, 0);
        playPill.addView(playLabel);
        playPill.setOnClickListener(playClick);
        Ui.press(playPill, 0.94f);
        actions.addView(playPill);

        View spacer = new View(m);
        actions.addView(spacer, new LinearLayout.LayoutParams(Ui.dp(10), 1));

        Icons.IconView infoOrb = new Icons.IconView(m, Icons.INFO, 18, 0xFFFFFFFF);
        GradientDrawable infoBg = Ui.round(0x52FFFFFF, 100);
        infoBg.setStroke(Math.max(1, Ui.dp(0.9f)), 0x59FFFFFF);
        infoOrb.setBackground(infoBg);
        infoOrb.setOnClickListener(infoClick);
        Ui.press(infoOrb, 0.90f);
        actions.addView(infoOrb, new LinearLayout.LayoutParams(Ui.dp(36), Ui.dp(36)));

        bottom.addView(actions, alp);
        card.addView(bottom, new FrameLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(w, h);
        clp.setMargins(Ui.dp(16), Ui.dp(4), Ui.dp(16), Ui.dp(6));
        card.setLayoutParams(clp);
        card.setOnClickListener(playClick);
        Ui.press(card, 0.985f);
        return card;
    }

    /** Horizontal Liquid Glass quick-action capsule for the home launcher strip. */
    static View quickGlassChip(Context c, int icon, String label, int tint, boolean activeDot, View.OnClickListener click) {
        LinearLayout pill = new LinearLayout(c);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(Ui.dp(10), Ui.dp(8), Ui.dp(14), Ui.dp(8));
        pill.setBackground(glassSurface(100, activeDot ? tint : 0));

        FrameLayout orb = new FrameLayout(c);
        orb.setBackground(Ui.round(Ui.alpha(tint, Ui.dark ? 0.28f : 0.16f), 100));
        orb.addView(new Icons.IconView(c, icon, 15, tint), new FrameLayout.LayoutParams(Ui.dp(26), Ui.dp(26)));
        pill.addView(orb, new LinearLayout.LayoutParams(Ui.dp(26), Ui.dp(26)));

        TextView tv = Ui.text(c, label, 13f, Ui.semibold, Ui.text());
        tv.setPadding(Ui.dp(8), 0, 0, 0);
        pill.addView(tv);

        if (activeDot) {
            View dot = new View(c);
            dot.setBackground(Ui.round(0xFF34C759, 100));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Ui.dp(6), Ui.dp(6));
            dlp.leftMargin = Ui.dp(6);
            pill.addView(dot, dlp);
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = Ui.dp(9);
        pill.setLayoutParams(lp);
        pill.setOnClickListener(click);
        Ui.press(pill, 0.95f);
        return pill;
    }

    /** Featured 16:9 continue-watching poster card with glass rim, frosted badges, and luminous progress rail. */
    static View continueCard(Context c, VideoLibrary.Video v, View.OnClickListener click) {
        int w = Math.min(Ui.dp(300), (int) (Math.min(Ui.screenW, Ui.dp(680)) * 0.68f));
        int h = (int) (w * 9f / 16f);
        float rad = 22f;

        FrameLayout f = new FrameLayout(c);
        VideoLibrary.ThumbView tv = new VideoLibrary.ThumbView(c, rad);
        tv.bind(v);
        f.addView(tv, new FrameLayout.LayoutParams(w, h));

        View shade = new View(c) {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            final RectF r = new RectF();
            @Override protected void onDraw(Canvas cv) {
                p.setShader(new LinearGradient(0, getHeight() * 0.35f, 0, getHeight(),
                        new int[]{0x00000000, 0x52000000, 0xCC0A0D14}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                r.set(0, 0, getWidth(), getHeight());
                cv.drawRoundRect(r, Ui.dpf(rad), Ui.dpf(rad), p);
            }
        };
        f.addView(shade, new FrameLayout.LayoutParams(w, h));
        f.addView(glassFrameStroke(c, rad, 0x33FFFFFF), new FrameLayout.LayoutParams(w, h));

        // Top-right frosted badges (resolution + CC)
        LinearLayout badges = new LinearLayout(c);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        String res = v.resolutionBadge();
        if (!res.isEmpty()) badges.addView(frostedBadge(c, res, 0));
        if (v.hasSubtitle) badges.addView(frostedBadge(c, "CC", Ui.ACCENT));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        blp.setMargins(0, Ui.dp(10), Ui.dp(10), 0);
        f.addView(badges, blp);

        // Bottom title + progress bar
        LinearLayout bottom = new LinearLayout(c);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(Ui.dp(14), 0, Ui.dp(14), Ui.dp(12));
        TextView t = Ui.text(c, v.title, 14.5f, Ui.semibold, 0xFFFFFFFF);
        bottom.addView(t);

        long pos = VideoLibrary.getResume(v.key());
        String subTxt = Ui.time(pos) + (v.durationMs > 0 ? " / " + Ui.time(v.durationMs) : "");
        TextView st = Ui.text(c, subTxt, 11.5f, Ui.medium, 0xCCFFFFFF);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(2);
        bottom.addView(st, slp);

        if (v.durationMs > 0 && pos > 0) {
            float prog = Ui.clamp(pos / (float) v.durationMs, 0.02f, 1f);
            View bar = new View(c) {
                final Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas cv) {
                    float rh = getHeight() / 2f;
                    bp.setColor(0x47FFFFFF);
                    cv.drawRoundRect(0, 0, getWidth(), getHeight(), rh, rh, bp);
                    bp.setColor(0xF0FFFFFF);
                    cv.drawRoundRect(0, 0, Math.max(getHeight(), getWidth() * prog), getHeight(), rh, rh, bp);
                }
            };
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(4));
            plp.topMargin = Ui.dp(7);
            bottom.addView(bar, plp);
        }

        f.addView(bottom, new FrameLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(w, h);
        flp.rightMargin = Ui.dp(12);
        f.setLayoutParams(flp);
        f.setOnClickListener(click);
        Ui.press(f, 0.97f);
        return f;
    }

    /** 16:9 poster grid video card with frosted corner badges. */
    static View videoGridCard(Context c, VideoLibrary.Video v, int widthPx, View.OnClickListener click, View.OnLongClickListener longClick) {
        int h = (int) (widthPx * 9f / 16f);
        float rad = 18f;
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);

        FrameLayout thumbBox = new FrameLayout(c);
        VideoLibrary.ThumbView tv = new VideoLibrary.ThumbView(c, rad);
        tv.bind(v);
        thumbBox.addView(tv, new FrameLayout.LayoutParams(widthPx, h));
        thumbBox.addView(glassFrameStroke(c, rad, Ui.dark ? 0x29FFFFFF : 0x1F000000), new FrameLayout.LayoutParams(widthPx, h));

        String res = v.resolutionBadge();
        if (!res.isEmpty()) {
            TextView rb = frostedBadge(c, res, 0);
            FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
            rlp.setMargins(Ui.dp(7), Ui.dp(7), 0, 0);
            thumbBox.addView(rb, rlp);
        }

        if (v.durationMs > 0) {
            TextView dur = frostedBadge(c, Ui.time(v.durationMs), 0);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
            dlp.setMargins(0, 0, Ui.dp(7), Ui.dp(7));
            thumbBox.addView(dur, dlp);
        }

        long pos = VideoLibrary.getResume(v.key());
        if (v.durationMs > 0 && pos > 3000) {
            float prog = Ui.clamp(pos / (float) v.durationMs, 0.03f, 1f);
            View bar = new View(c) {
                final Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas cv) {
                    bp.setColor(0x55000000);
                    cv.drawRect(0, 0, getWidth(), getHeight(), bp);
                    bp.setColor(Ui.ACCENT);
                    cv.drawRect(0, 0, getWidth() * prog, getHeight(), bp);
                }
            };
            thumbBox.addView(bar, new FrameLayout.LayoutParams(widthPx, Ui.dp(3), Gravity.BOTTOM));
        }

        box.addView(thumbBox, new LinearLayout.LayoutParams(widthPx, h));
        TextView title = Ui.text(c, v.title, 13.5f, Ui.semibold, Ui.text());
        title.setSingleLine(false);
        title.setMaxLines(2);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(7);
        box.addView(title, tlp);

        String meta = v.isStream ? "네트워크 스트림" : (v.folder + " · " + Ui.size(v.sizeBytes));
        TextView sub = Ui.text(c, meta, 11.5f, Ui.regular, Ui.text2());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(2);
        box.addView(sub, slp);

        box.setOnClickListener(click);
        if (longClick != null) box.setOnLongClickListener(longClick);
        Ui.press(box, 0.97f);
        return box;
    }

    /** Infuse-style visual Liquid Glass folder poster card. */
    static View folderShowcaseCard(Context c, VideoLibrary.Folder f, int widthPx, int heightPx, View.OnClickListener click) {
        float rad = 22f;
        FrameLayout card = new FrameLayout(c);
        VideoLibrary.ThumbView tv = new VideoLibrary.ThumbView(c, rad);
        tv.placeholderIcon = Icons.FOLDER;
        if (!f.videos.isEmpty()) tv.bind(f.videos.get(0));
        card.addView(tv, new FrameLayout.LayoutParams(widthPx, heightPx));

        View scrim = new View(c) {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            final RectF r = new RectF();
            @Override protected void onDraw(Canvas cv) {
                p.setShader(new LinearGradient(0, 0, 0, getHeight(),
                        new int[]{0x260A0D16, 0x4D0A0D16, 0xD4080B12},
                        new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
                r.set(0, 0, getWidth(), getHeight());
                cv.drawRoundRect(r, Ui.dpf(rad), Ui.dpf(rad), p);
            }
        };
        card.addView(scrim, new FrameLayout.LayoutParams(widthPx, heightPx));
        card.addView(glassFrameStroke(c, rad, 0x38FFFFFF), new FrameLayout.LayoutParams(widthPx, heightPx));

        FrameLayout top = new FrameLayout(c);
        top.setPadding(Ui.dp(11), Ui.dp(11), Ui.dp(11), 0);
        FrameLayout orb = new FrameLayout(c);
        GradientDrawable orbBg = Ui.round(0x47FFFFFF, 100);
        orbBg.setStroke(Math.max(1, Ui.dp(0.8f)), 0x55FFFFFF);
        orb.setBackground(orbBg);
        orb.addView(new Icons.IconView(c, Icons.FOLDER, 16, 0xFFFFFFFF), new FrameLayout.LayoutParams(Ui.dp(30), Ui.dp(30)));
        top.addView(orb, new FrameLayout.LayoutParams(Ui.dp(30), Ui.dp(30), Gravity.TOP | Gravity.START));

        TextView countPill = frostedBadge(c, String.valueOf(f.videos.size()), 0);
        top.addView(countPill, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));
        card.addView(top, new FrameLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        LinearLayout bot = new LinearLayout(c);
        bot.setOrientation(LinearLayout.VERTICAL);
        bot.setPadding(Ui.dp(13), 0, Ui.dp(13), Ui.dp(11));
        TextView name = Ui.text(c, f.name, 15, Ui.bold, 0xFFFFFFFF);
        bot.addView(name);
        TextView meta = Ui.text(c, c.getString(R.string.n_videos, f.videos.size()) + " · " + Ui.size(f.totalSize),
                11.5f, Ui.medium, 0xCCFFFFFF);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(2);
        bot.addView(meta, mlp);
        card.addView(bot, new FrameLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        card.setOnClickListener(click);
        Ui.press(card, 0.96f);
        return card;
    }

    /** Frosted Liquid Glass tile for the Library Collections Hub. */
    static View collectionTile(Context c, int icon, int tint, String title, String subtitle, View.OnClickListener click) {
        LinearLayout tile = new LinearLayout(c);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(Ui.dp(15), Ui.dp(14), Ui.dp(15), Ui.dp(14));
        tile.setBackground(glassSurface(22f, tint));

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout orb = new FrameLayout(c);
        orb.setBackground(Ui.round(Ui.alpha(tint, Ui.dark ? 0.28f : 0.14f), 14));
        orb.addView(new Icons.IconView(c, icon, 20, tint), new FrameLayout.LayoutParams(Ui.dp(38), Ui.dp(38)));
        top.addView(orb, new LinearLayout.LayoutParams(Ui.dp(38), Ui.dp(38)));
        View sp = new View(c);
        top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        top.addView(new Icons.IconView(c, Icons.CHEVRON, 15, Ui.text3()), new LinearLayout.LayoutParams(Ui.dp(16), Ui.dp(16)));
        tile.addView(top, MW);

        TextView tv = Ui.text(c, title, 15, Ui.bold, Ui.text());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(12);
        tile.addView(tv, tlp);

        TextView sv = Ui.text(c, subtitle, 12.5f, Ui.medium, Ui.text2());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(2);
        tile.addView(sv, slp);

        tile.setOnClickListener(click);
        Ui.press(tile, 0.96f);
        return tile;
    }

    /** List row for videos with 16:9 thumbnail, title, metadata, and more button. */
    static View videoRow(Context c, VideoLibrary.Video v, View.OnClickListener click, View.OnClickListener moreClick) {
        LinearLayout r = new LinearLayout(c);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(Ui.dp(18), Ui.dp(8), Ui.dp(10), Ui.dp(8));
        r.setBackground(ripple());

        int tw = Ui.dp(108), th = Ui.dp(62);
        FrameLayout tb = new FrameLayout(c);
        VideoLibrary.ThumbView tv = new VideoLibrary.ThumbView(c, Ui.gStyle ? 14f : 10f);
        tv.bind(v);
        tb.addView(tv, new FrameLayout.LayoutParams(tw, th));
        if (v.durationMs > 0) {
            TextView dur = pillBadge(c, Ui.time(v.durationMs), 0xB8000000, 0xFFFFFFFF);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
            dlp.setMargins(0, 0, Ui.dp(4), Ui.dp(4));
            tb.addView(dur, dlp);
        }
        r.addView(tb, new LinearLayout.LayoutParams(tw, th));

        LinearLayout info = new LinearLayout(c);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(Ui.dp(14), 0, Ui.dp(6), 0);
        TextView t = Ui.text(c, v.title, 15, Ui.semibold, Ui.text());
        t.setSingleLine(false);
        t.setMaxLines(2);
        info.addView(t);
        String res = v.resolutionBadge();
        String subTxt = (res.isEmpty() ? "" : res + " · ") + (v.isStream ? "스트림" : Ui.size(v.sizeBytes)) + (v.hasSubtitle ? " · 자막" : "");
        TextView st = Ui.text(c, subTxt, 12.5f, Ui.regular, Ui.text2());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(3);
        info.addView(st, slp);
        r.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (moreClick != null) {
            Icons.IconView more = new Icons.IconView(c, Icons.MORE, 20, Ui.text2());
            more.setPadding(Ui.dp(8), Ui.dp(8), Ui.dp(8), Ui.dp(8));
            more.setOnClickListener(moreClick);
            r.addView(more, new LinearLayout.LayoutParams(Ui.dp(40), Ui.dp(40)));
        }

        r.setOnClickListener(click);
        return r;
    }

    static TextView pillBadge(Context c, String text, int bg, int fg) {
        TextView t = Ui.text(c, text, 10, Ui.bold, fg);
        t.setPadding(Ui.dp(6), Ui.dp(2), Ui.dp(6), Ui.dp(2));
        t.setBackground(Ui.round(bg, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(4);
        t.setLayoutParams(lp);
        return t;
    }

    /** Primary pill button. */
    static TextView button(Context c, String label, boolean primary, View.OnClickListener click) {
        TextView b = Ui.text(c, label, 15, Ui.semibold, primary ? 0xFFFFFFFF : Ui.text());
        b.setGravity(Gravity.CENTER);
        b.setPadding(Ui.dp(22), Ui.dp(12), Ui.dp(22), Ui.dp(12));
        b.setBackground(Ui.round(primary ? Ui.ACCENT : Ui.chip(), 100));
        b.setOnClickListener(click);
        Ui.press(b, 0.95f);
        return b;
    }

    /** Grouped inset card (26dp radius in G style). */
    static final class Group extends LinearLayout {
        private final LinearLayout card;
        private int count;

        Group(Context c, String header) {
            super(c);
            setOrientation(VERTICAL);
            setPadding(Ui.dp(16), Ui.dp(10), Ui.dp(16), Ui.dp(6));
            if (header != null && !header.isEmpty()) {
                TextView h = Ui.text(c, header, 13, Ui.semibold, Ui.text2());
                h.setPadding(Ui.dp(14), Ui.dp(6), Ui.dp(14), Ui.dp(8));
                M3Expressive.decorateTitle(h);
                addView(h, MW);
            }
            if (Ui.eStyle) {
                card = new M3Expressive.Segments(c);
            } else {
                card = new LinearLayout(c);
                card.setOrientation(VERTICAL);
                GradientDrawable bg = Ui.round(Ui.card(), Ui.cardRadius());
                if (Ui.gStyle) bg.setStroke(Ui.dp(0.8f), Ui.gStroke());
                card.setBackground(bg);
                card.setClipToOutline(true);
            }
            addView(card, MW);
        }

        View row(int icon, int iconTint, String title, String value, boolean chevron, OnClickListener click) {
            if (count > 0 && !Ui.eStyle) {
                View sep = new View(getContext());
                sep.setBackgroundColor(Ui.separator());
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(0.6f)));
                slp.leftMargin = Ui.dp(icon != 0 ? 58 : 18);
                slp.rightMargin = Ui.dp(18);
                card.addView(sep, slp);
            }
            int rowIdx = count;
            count++;
            LinearLayout r = new LinearLayout(getContext());
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(14));
            if (click != null) {
                r.setBackground(ripple());
                r.setOnClickListener(click);
            }
            if (icon != 0) {
                if (Ui.eStyle) {
                    FrameLayout badge = new FrameLayout(getContext());
                    badge.setBackground(new M3Expressive.ShapeTile(rowIdx));
                    badge.addView(new Icons.IconView(getContext(), icon, 18, M3Expressive.ink(rowIdx)),
                            new FrameLayout.LayoutParams(Ui.dp(34), Ui.dp(34)));
                    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(Ui.dp(34), Ui.dp(34));
                    blp.rightMargin = Ui.dp(14);
                    r.addView(badge, blp);
                } else if (Ui.gStyle) {
                    FrameLayout badge = new FrameLayout(getContext());
                    badge.setBackground(Ui.round(Ui.alpha(iconTint, Ui.dark ? 0.22f : 0.13f), 17));
                    badge.addView(new Icons.IconView(getContext(), icon, 18, iconTint),
                            new FrameLayout.LayoutParams(Ui.dp(34), Ui.dp(34)));
                    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(Ui.dp(34), Ui.dp(34));
                    blp.rightMargin = Ui.dp(14);
                    r.addView(badge, blp);
                } else {
                    LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(24), Ui.dp(24));
                    ilp.rightMargin = Ui.dp(14);
                    r.addView(new Icons.IconView(getContext(), icon, 21, iconTint), ilp);
                }
            }
            TextView t = Ui.text(getContext(), title, 16, Ui.medium, Ui.text());
            r.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (value != null && !value.isEmpty()) {
                TextView v = Ui.text(getContext(), value, 14.5f, Ui.regular, Ui.text2());
                LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                vlp.leftMargin = Ui.dp(8);
                r.addView(v, vlp);
            }
            if (chevron) {
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(Ui.dp(18), Ui.dp(18));
                clp.leftMargin = Ui.dp(6);
                r.addView(new Icons.IconView(getContext(), Icons.CHEVRON, 15, Ui.text3()), clp);
            }
            card.addView(r, MW);
            return r;
        }

        View option(String title, boolean checked, OnClickListener click) {
            if (count > 0) {
                View sep = new View(getContext());
                sep.setBackgroundColor(Ui.separator());
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(0.6f)));
                slp.leftMargin = Ui.dp(18); slp.rightMargin = Ui.dp(18);
                card.addView(sep, slp);
            }
            count++;
            LinearLayout r = new LinearLayout(getContext());
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(Ui.dp(18), Ui.dp(14), Ui.dp(18), Ui.dp(14));
            if (click != null) {
                r.setBackground(ripple());
                r.setOnClickListener(click);
            }
            TextView t = Ui.text(getContext(), title, 16, checked ? Ui.semibold : Ui.regular, checked ? Ui.ACCENT : Ui.text());
            r.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (checked) {
                r.addView(new Icons.IconView(getContext(), Icons.CHECK, 18, Ui.ACCENT),
                        new LinearLayout.LayoutParams(Ui.dp(20), Ui.dp(20)));
            }
            card.addView(r, MW);
            return r;
        }

        void addCustom(View v) {
            if (count > 0) {
                View sep = new View(getContext());
                sep.setBackgroundColor(Ui.separator());
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(0.6f)));
                slp.leftMargin = Ui.dp(18); slp.rightMargin = Ui.dp(18);
                card.addView(sep, slp);
            }
            count++;
            card.addView(v, MW);
        }
    }

    /** Kyant0 AndroidLiquidGlass-style LiquidToggle (64x28dp track, 40x24dp refractive capsule thumb, critically damped). */
    static final class Toggle extends View {
        interface OnChange { void onChange(boolean on); }
        boolean on;
        OnChange change;
        private final Ui.Spring p = new Ui.Spring(480f, 1.0f, 0.002f);
        private final Ui.Spring press = new Ui.Spring(640f, 1.0f, 0.002f);
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private float downX;
        private boolean dragging;

        Toggle(Context c, boolean initial) {
            super(c);
            on = initial;
            p.snap(initial ? 1f : 0f);
            p.onUpdate = this::invalidate;
            press.onUpdate = this::invalidate;
            stroke.setStyle(Paint.Style.STROKE);
            setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(64), Ui.dp(28)));
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float w = getWidth();
            float thumbW = Ui.dpf(40);
            float pad = Ui.dpf(2);
            float travel = Math.max(1f, w - pad * 2f - thumbW);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    dragging = false;
                    press.to(1f);
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (Math.abs(e.getX() - downX) > Ui.dpf(5)) dragging = true;
                    if (dragging) {
                        float f = Ui.clamp((e.getX() - pad - thumbW / 2f) / travel, 0f, 1f);
                        p.snap(f);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    press.to(0f);
                    boolean next = dragging ? (p.value >= 0.5f) : !on;
                    boolean changed = next != on;
                    on = next;
                    p.to(on ? 1f : 0f);
                    if (changed && change != null) change.onChange(on);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    press.to(0f);
                    p.to(on ? 1f : 0f);
                    return true;
            }
            return super.onTouchEvent(e);
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float k = Ui.clamp(p.value, 0f, 1f);
            float pr = Ui.clamp(press.value, 0f, 1f);
            if (Ui.eStyle) {
                M3Expressive.drawSwitch(c, w, h, k, pr);
                return;
            }
            int offCol = Ui.dark ? 0xFF3A3A3F : 0xFFD4D4DC;
            int onCol = 0xFF34C759;
            paint.setColor(Ui.mix(offCol, onCol, k));
            r.set(0, 0, w, h);
            c.drawRoundRect(r, h / 2f, h / 2f, paint);

            float pad = Ui.dpf(2f);
            float baseW = Math.min(w * 0.64f, Ui.dpf(40));
            float th = h - pad * 2f;
            float stretch = pr * Ui.dpf(3.5f);
            float tw = Math.min(w - pad * 2f, baseW + stretch);
            float travel = Math.max(0f, w - pad * 2f - tw);
            float left = pad + travel * k;
            float top = pad - pr * Ui.dpf(1f);
            float bot = h - pad + pr * Ui.dpf(1f);
            r.set(left, Math.max(0.5f, top), left + tw, Math.min(h - 0.5f, bot));
            float rr = r.height() / 2f;

            // Refractive glass capsule thumb
            paint.setColor(pr > 0.15f ? (Ui.dark ? 0xD8F2F6FF : 0xE6FFFFFF) : 0xFFFFFFFF);
            paint.setShadowLayer(Ui.dpf(3f + pr * 2.5f), 0, Ui.dpf(1.2f), 0x3A000000);
            c.drawRoundRect(r, rr, rr, paint);
            paint.clearShadowLayer();

            stroke.setStrokeWidth(Ui.dpf(1f));
            stroke.setColor(pr > 0.15f ? 0xCCFFFFFF : 0x44FFFFFF);
            c.drawRoundRect(r, rr, rr, stroke);
        }
    }

    /** Smooth pill slider for glass transparency, subtitle size, audio boost, EQ, etc. */
    static final class Slider extends View {
        interface OnChange { void onChange(float value, boolean fromUser); }
        float value;
        OnChange change;
        boolean darkSurface;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Slider(Context c, float initial) {
            super(c);
            value = Ui.clamp(initial, 0f, 1f);
            setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(38)));
        }

        void setValue(float v) { value = Ui.clamp(v, 0f, 1f); invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float pad = Ui.dpf(12);
            float th = Ui.dpf(6);
            float cy = h / 2f;
            float usable = Math.max(1f, w - pad * 2);
            p.setColor(darkSurface ? 0x33FFFFFF : Ui.separator());
            c.drawRoundRect(pad, cy - th / 2f, w - pad, cy + th / 2f, th / 2f, th / 2f, p);
            float fillX = pad + usable * value;
            p.setColor(Ui.ACCENT);
            c.drawRoundRect(pad, cy - th / 2f, fillX, cy + th / 2f, th / 2f, th / 2f, p);
            p.setColor(0xFFFFFFFF);
            p.setShadowLayer(Ui.dpf(4), 0, Ui.dpf(1.5f), 0x44000000);
            c.drawCircle(fillX, cy, Ui.dpf(10.5f), p);
            p.clearShadowLayer();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN || e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                getParent().requestDisallowInterceptTouchEvent(true);
                float pad = Ui.dpf(12);
                float nv = Ui.clamp((e.getX() - pad) / Math.max(1f, getWidth() - pad * 2), 0f, 1f);
                if (Math.abs(nv - value) > 0.002f) {
                    value = nv;
                    invalidate();
                    if (change != null) change.onChange(value, true);
                }
                return true;
            }
            return super.onTouchEvent(e);
        }
    }

    /** Interactive glass slider with spring-lifted refracting thumb (matching Prism GlassSlider). */
    static final class GlassSlider extends View {
        interface OnChange { void onChange(float value); }
        private float v;
        private final OnChange cb;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF knob = new RectF();
        private final Ui.Spring lift = new Ui.Spring(520f, 0.72f, 0.002f);

        GlassSlider(Context c, float initial, OnChange cb) {
            super(c);
            this.v = Ui.clamp(initial, 0f, 1f);
            this.cb = cb;
            lift.onUpdate = this::invalidate;
            setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(40)));
        }

        void setValue(float nv) { v = Ui.clamp(nv, 0f, 1f); invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float l = lift.value;
            float pad = Ui.dpf(18);
            float cy = getHeight() / 2f;
            float th = Ui.gStyle ? Ui.lerp(Ui.dpf(6), Ui.dpf(10), l) : Ui.dpf(6);
            float usable = Math.max(1f, getWidth() - pad * 2);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Ui.separator());
            c.drawRoundRect(pad, cy - th / 2f, getWidth() - pad, cy + th / 2f, th / 2f, th / 2f, p);
            float kx = pad + usable * v;
            p.setColor(Ui.ACCENT);
            c.drawRoundRect(pad, cy - th / 2f, kx, cy + th / 2f, th / 2f, th / 2f, p);
            float kw = Ui.lerp(Ui.dpf(26), Ui.dpf(34), l);
            float kh = Ui.lerp(Ui.dpf(18), Ui.dpf(23), l);
            knob.set(kx - kw / 2f, cy - kh / 2f, kx + kw / 2f, cy + kh / 2f);
            p.setColor(Ui.alpha(0xFF000000, Ui.lerp(0.16f, 0.24f, l)));
            c.save();
            c.translate(0, Ui.dpf(1.5f + l));
            c.drawRoundRect(knob, kh / 2f, kh / 2f, p);
            c.restore();
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(knob, kh / 2f, kh / 2f, p);
            if (Ui.gStyle && l > 0.02f) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Ui.dpf(2f) * l);
                p.setColor(Ui.alpha(Ui.ACCENT, l));
                c.drawRoundRect(knob, kh / 2f, kh / 2f, p);
                p.setStyle(Paint.Style.FILL);
            }
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                if (a == MotionEvent.ACTION_DOWN) lift.to(1f);
                float pad = Ui.dpf(18);
                v = Ui.clamp((e.getX() - pad) / Math.max(1f, getWidth() - pad * 2), 0f, 1f);
                invalidate();
                if (cb != null) cb.onChange(v);
                return true;
            }
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                lift.to(0f);
                return true;
            }
            return super.onTouchEvent(e);
        }
    }

    /** Horizontal scrollable filter chips bar. */
    static final class Chips extends HorizontalScrollView {
        interface Listener { void onSelect(int index); }
        private final LinearLayout row;
        private final String[] items;
        private int selected;

        Chips(Context c, String[] items, int initial, Listener l) {
            super(c);
            this.items = items;
            this.selected = initial;
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setClipToPadding(false);
            row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(Ui.dp(18), Ui.dp(4), Ui.dp(18), Ui.dp(8));
            addView(row);
            rebuild(l);
        }

        private void rebuild(Listener l) {
            row.removeAllViews();
            for (int i = 0; i < items.length; i++) {
                final int idx = i;
                boolean on = i == selected;
                TextView ch = Ui.text(getContext(), items[i], 13.5f, on ? Ui.semibold : Ui.medium, on ? 0xFFFFFFFF : Ui.text());
                ch.setPadding(Ui.dp(15), Ui.dp(8), Ui.dp(15), Ui.dp(8));
                GradientDrawable bg = Ui.round(on ? Ui.ACCENT : Ui.chip(), 100);
                if (Ui.gStyle && !on) bg.setStroke(Ui.dp(0.8f), Ui.gStroke());
                ch.setBackground(bg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.rightMargin = Ui.dp(8);
                ch.setOnClickListener(v -> {
                    if (selected != idx) {
                        selected = idx;
                        rebuild(l);
                        if (l != null) l.onSelect(idx);
                    }
                });
                Ui.press(ch, 0.95f);
                row.addView(ch, lp);
            }
        }
    }

    /** Spacious rounded input field for bottom sheets. */
    static android.widget.EditText formField(Context c, String label, String hint, String initial, int inputType, LinearLayout parent) {
        if (label != null && !label.isEmpty()) {
            TextView lb = Ui.text(c, label, 13, Ui.semibold, Ui.text2());
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.setMargins(Ui.dp(4), Ui.dp(10), Ui.dp(4), Ui.dp(6));
            parent.addView(lb, llp);
        }
        android.widget.EditText et = new android.widget.EditText(c);
        et.setHint(hint);
        if (initial != null) et.setText(initial);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setIncludeFontPadding(false);
        et.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15.5f);
        et.setTextColor(Ui.text());
        et.setHintTextColor(Ui.text3());
        et.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        et.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(14));
        GradientDrawable bg = Ui.round(Ui.dark ? 0xFF28282E : 0xFFF2F3F7, 16);
        bg.setStroke(Ui.dp(1), Ui.separator());
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(52));
        lp.bottomMargin = Ui.dp(6);
        parent.addView(et, lp);
        return et;
    }

    /** Spacious bottom sheet with primary + cancel buttons. */
    static void showFormSheet(MainActivity m, String title, LinearLayout formBody, String okLabel, Runnable onOk) {
        LinearLayout wrap = new LinearLayout(m);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(Ui.dp(20), Ui.dp(4), Ui.dp(20), Ui.dp(14));
        wrap.addView(formBody, MW);

        LinearLayout btns = new LinearLayout(m);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(14);

        TextView cancel = Ui.text(m, m.getString(R.string.cancel), 15, Ui.semibold, Ui.text());
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(0, Ui.dp(14), 0, Ui.dp(14));
        cancel.setBackground(Ui.round(Ui.chip(), 100));
        cancel.setOnClickListener(v -> GlassMenu.dismissAny(m.root));
        Ui.press(cancel, 0.96f);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.rightMargin = Ui.dp(10);
        btns.addView(cancel, clp);

        TextView ok = Ui.text(m, okLabel, 15, Ui.semibold, 0xFFFFFFFF);
        ok.setGravity(Gravity.CENTER);
        ok.setPadding(0, Ui.dp(14), 0, Ui.dp(14));
        ok.setBackground(Ui.round(Ui.ACCENT, 100));
        ok.setOnClickListener(v -> {
            GlassMenu.dismissAny(m.root);
            if (onOk != null) onOk.run();
        });
        Ui.press(ok, 0.96f);
        btns.addView(ok, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        wrap.addView(btns, blp);
        RectF anchor = new RectF(Ui.screenW / 2f - Ui.dpf(40), Ui.screenH - Ui.dpf(80), Ui.screenW / 2f + Ui.dpf(40), Ui.screenH - Ui.dpf(40));
        GlassMenu.customSheet(m, anchor, title, wrap, null);
    }

    interface PickCb { void onPicked(int index); }

    /** Unified single-choice glass sheet replacing stock AlertDialog across all settings & pickers. */
    static void pickSheet(MainActivity m, View anchorView, String title, String[] labels, int selectedIdx, PickCb cb) {
        RectF anchor;
        if (anchorView != null && anchorView.getWidth() > 0) {
            float[] o = Glass.abs(anchorView);
            anchor = new RectF(o[0], o[1], o[0] + anchorView.getWidth(), o[1] + anchorView.getHeight());
        } else {
            anchor = new RectF(Ui.screenW / 2f - Ui.dpf(40), Ui.screenH - Ui.dpf(80), Ui.screenW / 2f + Ui.dpf(40), Ui.screenH - Ui.dpf(40));
        }
        java.util.List<GlassMenu.Entry> es = new java.util.ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            GlassMenu.Entry e = new GlassMenu.Entry(labels[i], 0, i == selectedIdx, () -> {
                if (cb != null) cb.onPicked(idx);
            });
            e.checkable = true;
            es.add(e);
        }
        GlassMenu.sheet(m, anchor, title, es, null);
    }
}
