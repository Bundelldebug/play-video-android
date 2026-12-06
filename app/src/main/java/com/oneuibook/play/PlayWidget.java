package com.oneuibook.play;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;

/**
 * Style-aware multi-size home-screen widgets (4x3 Full, 4x1 Mini, 2x2 Compact) for Play Video Player.
 */
public class PlayWidget extends AppWidgetProvider {

    public static final class Mini extends PlayWidget {
        @Override int mode() { return 1; }
    }

    public static final class Compact extends PlayWidget {
        @Override int mode() { return 2; }
    }

    int mode() { return 0; }

    @Override public void onUpdate(Context context, AppWidgetManager mgr, int[] appWidgetIds) {
        RemoteViews rv = build(context, mode());
        for (int id : appWidgetIds) {
            mgr.updateAppWidget(id, rv);
        }
    }

    static void updateAll(Context context) {
        if (context == null) return;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            if (mgr == null) return;
            updateProvider(context, mgr, PlayWidget.class, 0);
            updateProvider(context, mgr, Mini.class, 1);
            updateProvider(context, mgr, Compact.class, 2);
        } catch (Throwable ignored) {}
    }

    private static void updateProvider(Context c, AppWidgetManager mgr, Class<?> cls, int mode) {
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, cls));
        if (ids != null && ids.length > 0) {
            mgr.updateAppWidget(ids, build(c, mode));
        }
    }

    static RemoteViews build(Context c) { return build(c, 0); }

    static RemoteViews build(Context c, int mode) {
        if (VideoLibrary.allVideos.isEmpty() && VideoLibrary.history.isEmpty() && VideoLibrary.streams.isEmpty()) {
            try { VideoLibrary.init(c); } catch (Throwable ignored) {}
        }

        int layout = mode == 1 ? R.layout.widget_play_mini
                : (mode == 2 ? R.layout.widget_play_compact : R.layout.widget_play);
        RemoteViews rv = new RemoteViews(c.getPackageName(), layout);
        applyStyle(c, rv, mode);

        List<VideoLibrary.Video> cw = VideoLibrary.continueWatching();
        VideoLibrary.Video featured = VideoPlayer.current;
        if (featured == null && !cw.isEmpty()) featured = cw.get(0);
        if (featured == null && !VideoLibrary.allVideos.isEmpty()) featured = VideoLibrary.allVideos.get(0);
        if (featured == null && !VideoLibrary.streams.isEmpty()) featured = VideoLibrary.streams.get(0);

        // Collect up to 2 up-next items excluding featured
        List<VideoLibrary.Video> upNext = new ArrayList<>();
        for (VideoLibrary.Video v : cw) {
            if (featured == null || !v.key().equals(featured.key())) upNext.add(v);
            if (upNext.size() >= 2) break;
        }
        if (upNext.size() < 2) {
            for (VideoLibrary.Video v : VideoLibrary.allVideos) {
                if ((featured == null || !v.key().equals(featured.key())) && !upNext.contains(v)) {
                    upNext.add(v);
                }
                if (upNext.size() >= 2) break;
            }
        }

        if (featured != null) {
            rv.setTextViewText(R.id.pw_title, featured.title);
            String res = featured.resolutionBadge();
            StringBuilder meta = new StringBuilder();
            if (featured.folder != null && !featured.folder.isEmpty()) meta.append(featured.folder);
            if (!res.isEmpty()) {
                if (meta.length() > 0) meta.append(" · ");
                meta.append(res);
            }
            if (featured.hasSubtitle) {
                if (meta.length() > 0) meta.append(" · ");
                meta.append("CC");
            }
            if (meta.length() == 0) meta.append(c.getString(R.string.app_name));
            rv.setTextViewText(R.id.pw_meta, meta.toString());

            long pos = VideoPlayer.current != null && VideoPlayer.current.key().equals(featured.key())
                    ? Math.max(VideoPlayer.positionMs(), VideoLibrary.getResume(featured.key()))
                    : VideoLibrary.getResume(featured.key());
            long dur = featured.durationMs > 0 ? featured.durationMs : VideoPlayer.durationMs;
            int prog = dur > 0 ? Math.min(1000, Math.max(0, (int) Math.round((pos * 1000.0) / dur))) : 0;
            if (prog == 0 && !cw.isEmpty()) prog = 120;
            rv.setImageViewResource(R.id.pw_play_btn,
                    VideoPlayer.playing && VideoPlayer.current != null && VideoPlayer.current.key().equals(featured.key())
                            ? R.drawable.ic_stat_pause : R.drawable.ic_stat_play);

            PendingIntent playFeaturedPi = openPlayIntent(c, 101 + mode * 20, featured.key());
            rv.setOnClickPendingIntent(R.id.pw_card, playFeaturedPi);
            rv.setOnClickPendingIntent(R.id.pw_play_btn, playFeaturedPi);
            if (mode == 0) {
                rv.setTextViewText(R.id.pw_time_cur, Ui.time(pos));
                rv.setTextViewText(R.id.pw_time_dur, dur > 0 ? Ui.time(dur) : "--:--");
                rv.setProgressBar(R.id.pw_progress, 1000, prog, false);
            }
        } else {
            rv.setTextViewText(R.id.pw_title, c.getString(R.string.app_name));
            rv.setTextViewText(R.id.pw_meta, c.getString(R.string.widget_empty));
            rv.setImageViewResource(R.id.pw_play_btn, R.drawable.ic_stat_play);
            PendingIntent openAppPi = openAppIntent(c, 101 + mode * 20);
            rv.setOnClickPendingIntent(R.id.pw_card, openAppPi);
            rv.setOnClickPendingIntent(R.id.pw_play_btn, openAppPi);
            if (mode == 0) {
                rv.setTextViewText(R.id.pw_time_cur, "0:00");
                rv.setTextViewText(R.id.pw_time_dur, "0:00");
                rv.setProgressBar(R.id.pw_progress, 1000, 0, false);
            }
        }

        rv.setOnClickPendingIntent(R.id.pw_root, openAppIntent(c, 100 + mode * 20));
        if (mode != 0) return rv;

        // Quick action PendingIntents (Full 4x3)
        rv.setOnClickPendingIntent(R.id.pw_search, openExtraIntent(c, 102, "open_search"));
        rv.setOnClickPendingIntent(R.id.pw_open_file, openExtraIntent(c, 103, "open_file"));
        rv.setOnClickPendingIntent(R.id.pw_all, openAppIntent(c, 104));
        if (!upNext.isEmpty()) {
            rv.setOnClickPendingIntent(R.id.pw_next_btn, openPlayIntent(c, 105, upNext.get(0).key()));
        } else {
            rv.setOnClickPendingIntent(R.id.pw_next_btn, openPlayIntent(c, 105, "__recent__"));
        }

        // Up Next rows
        if (upNext.isEmpty()) {
            rv.setViewVisibility(R.id.pw_up_next_label, View.GONE);
            rv.setViewVisibility(R.id.pw_row1, View.GONE);
            rv.setViewVisibility(R.id.pw_row_sep, View.GONE);
            rv.setViewVisibility(R.id.pw_row2, View.GONE);
        } else {
            rv.setViewVisibility(R.id.pw_up_next_label, View.VISIBLE);
            bindRow(c, rv, upNext.get(0), R.id.pw_row1, R.id.pw_r1_title, R.id.pw_r1_sub, R.id.pw_r1_badge, 110);
            if (upNext.size() > 1) {
                rv.setViewVisibility(R.id.pw_row_sep, View.VISIBLE);
                bindRow(c, rv, upNext.get(1), R.id.pw_row2, R.id.pw_r2_title, R.id.pw_r2_sub, R.id.pw_r2_badge, 111);
            } else {
                rv.setViewVisibility(R.id.pw_row_sep, View.GONE);
                rv.setViewVisibility(R.id.pw_row2, View.GONE);
            }
        }
        return rv;
    }

    private static void bindRow(Context c, RemoteViews rv, VideoLibrary.Video v,
                                int rowId, int titleId, int subId, int badgeId, int reqCode) {
        rv.setViewVisibility(rowId, View.VISIBLE);
        rv.setTextViewText(titleId, v.title);
        String sub = v.folder + (v.durationMs > 0 ? " · " + Ui.time(v.durationMs) : "");
        rv.setTextViewText(subId, sub);
        String res = v.resolutionBadge();
        String badge = !res.isEmpty() ? res : (v.durationMs > 0 ? Ui.time(v.durationMs) : "HD");
        rv.setTextViewText(badgeId, badge);
        rv.setOnClickPendingIntent(rowId, openPlayIntent(c, reqCode, v.key()));
    }

    private static PendingIntent openAppIntent(Context c, int req) {
        Intent i = new Intent(c, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent openExtraIntent(Context c, int req, String extraKey) {
        Intent i = new Intent(c, MainActivity.class)
                .putExtra(extraKey, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void applyStyle(Context c, RemoteViews rv, int mode) {
        SharedPreferences p = MainActivity.prefs(c);
        String style = p.getString("ui_style", "prism");
        boolean isE = "google".equals(style);
        boolean isG = "oneui".equals(style);
        String theme = p.getString("theme", "system");
        boolean dark;
        if ("dark".equals(theme)) dark = true;
        else if ("light".equals(theme)) dark = false;
        else if (isE) dark = true;
        else dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int bgRes = isE ? (dark ? R.drawable.widget_bg_android_dark : R.drawable.widget_bg_android_light)
                : (isG ? (dark ? R.drawable.widget_bg_oneui_dark : R.drawable.widget_bg_oneui_light)
                : R.drawable.widget_glass_bg);
        rv.setInt(R.id.pw_root, "setBackgroundResource", bgRes);

        if (isE || isG) {
            int fg = dark ? 0xFFE3E7EE : 0xFF1A1C1E;
            int fg2 = dark ? 0xFFA2ABB8 : 0xFF5F6368;
            rv.setTextColor(R.id.pw_title, fg);
            rv.setTextColor(R.id.pw_meta, fg2);
        }
    }

    private static PendingIntent openPlayIntent(Context c, int req, String key) {
        Intent i = new Intent(c, MainActivity.class)
                .putExtra("play_video_key", key)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
