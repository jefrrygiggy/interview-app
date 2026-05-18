package com.interview.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

/** Warm Learning style — shared UI helpers with consistent look across all pages */
public class UiUtils {

    // ============ Color Palette (Warm Learning) ============

    // Primary: Warm sage green
    public static final int PRIMARY         = Color.parseColor("#66A580");
    public static final int PRIMARY_DARK    = Color.parseColor("#4D8A5A");
    public static final int PRIMARY_LIGHT   = Color.parseColor("#E8F5EB");

    // Accent: Warm amber
    public static final int ACCENT          = Color.parseColor("#FFB300");
    public static final int ACCENT_LIGHT    = Color.parseColor("#FFF8E1");

    // Secondary: Muted olive
    public static final int SECONDARY       = Color.parseColor("#7B8C6F");
    public static final int SECONDARY_LIGHT = Color.parseColor("#F0F3EC");

    // Surface / Background
    public static final int BG              = Color.parseColor("#F8F6F3");
    public static final int SURFACE         = Color.WHITE;
    public static final int SURFACE_VARIANT = Color.parseColor("#F0EDE8");

    // Text
    public static final int TEXT_PRIMARY    = Color.parseColor("#2C2C2C");
    public static final int TEXT_SECONDARY  = Color.parseColor("#6B6B6B");
    public static final int TEXT_HINT       = Color.parseColor("#9E9E9E");

    // Semantic
    public static final int SUCCESS         = Color.parseColor("#43A047");
    public static final int SUCCESS_LIGHT   = Color.parseColor("#E8F5E9");
    public static final int WARNING         = Color.parseColor("#FFB300");
    public static final int WARNING_LIGHT   = Color.parseColor("#FFF8E1");
    public static final int ERROR           = Color.parseColor("#D32F2F");
    public static final int ERROR_LIGHT     = Color.parseColor("#FFEBEE");
    public static final int INFO            = Color.parseColor("#5C9BD5");
    public static final int INFO_LIGHT      = Color.parseColor("#E3F2FD");

    // Backward-compat aliases for existing fragments (will phase out)
    public static final int BLUE       = PRIMARY;
    public static final int BLUE_DARK  = PRIMARY_DARK;
    public static final int BLUE_LIGHT = PRIMARY_LIGHT;
    public static final int GREEN      = SUCCESS;
    public static final int GREEN_LIGHT= SUCCESS_LIGHT;
    public static final int RED        = ERROR;
    public static final int RED_LIGHT  = ERROR_LIGHT;
    public static final int ORANGE     = WARNING;
    public static final int ORANGE_LIGHT= WARNING_LIGHT;
    public static final int CARD       = SURFACE;

    // ============ Density ============

    private static float density = 0f;
    private static android.content.Context appContext;

    public static void init(android.content.Context ctx) {
        appContext = ctx.getApplicationContext();
        density = ctx.getResources().getDisplayMetrics().density;
    }

    public static int dp(int dp) {
        if (density == 0f) return dp;
        return Math.round(dp * density);
    }

    // ============ Legacy helpers (keep working for existing fragments) ============

    public static LinearLayout page(android.content.Context ctx) {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setBackgroundColor(BG);
        r.setPadding(dp(16), dp(20), dp(16), dp(24));
        return r;
    }

    public static TextView title(String text, android.content.Context ctx) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(20);
        t.setTextColor(TEXT_PRIMARY);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(dp(4), 0, 0, dp(4));
        return t;
    }

    public static TextView subtitle(String text, android.content.Context ctx) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(12);
        t.setTextColor(TEXT_HINT);
        t.setPadding(dp(4), 0, 0, dp(16));
        return t;
    }

    /** Legacy card — use materialCard() in new code */
    public static LinearLayout card(android.content.Context ctx) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundColor(SURFACE);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setElevation(dp(2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        c.setLayoutParams(lp);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor(SURFACE);
        c.setBackground(bg);
        return c;
    }

    /** Legacy chip — use statusChip() in new code */
    public static TextView chip(String text, int bg, int fg, android.content.Context ctx) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(10);
        t.setTextColor(fg);
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setCornerRadius(dp(10));
        chipBg.setColor(bg);
        t.setBackground(chipBg);
        t.setPadding(dp(10), dp(4), dp(10), dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(6), 0);
        t.setLayoutParams(lp);
        return t;
    }

    // ============ Material Card helpers ============

    /** Standard rounded card with subtle shadow */
    public static MaterialCardView materialCard(android.content.Context ctx) {
        MaterialCardView card = new MaterialCardView(ctx);
        card.setRadius(dp(12));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(SURFACE);
        card.setUseCompatPadding(true);
        card.setContentPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(lp);
        return card;
    }

    /** Highlight card with primary-light background */
    public static MaterialCardView highlightCard(android.content.Context ctx) {
        MaterialCardView card = new MaterialCardView(ctx);
        card.setRadius(dp(12));
        card.setCardElevation(0);
        card.setStrokeWidth(0);
        card.setCardBackgroundColor(PRIMARY_LIGHT);
        card.setContentPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(lp);
        return card;
    }

    // ============ Button helpers ============

    public static MaterialButton primaryButton(String text, View.OnClickListener listener,
                                               android.content.Context ctx) {
        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(text);
        btn.setTextSize(14);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(PRIMARY);
        btn.setCornerRadius(dp(8));
        btn.setPadding(dp(20), 0, dp(20), 0);
        btn.setMinimumHeight(dp(44));
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        btn.setLayoutParams(lp);
        return btn;
    }

    public static MaterialButton smallButton(String text, int bgColor, int textColor,
                                             View.OnClickListener listener, android.content.Context ctx) {
        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(text);
        btn.setTextSize(12);
        btn.setTextColor(textColor);
        btn.setBackgroundColor(bgColor);
        btn.setCornerRadius(dp(6));
        btn.setPadding(dp(12), 0, dp(12), 0);
        btn.setMinimumHeight(dp(32));
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        btn.setLayoutParams(lp);
        return btn;
    }

    // ============ Chip helpers (Material) ============

    public static Chip materialChip(String text, int bgColor, int textColor, android.content.Context ctx) {
        Chip c = new Chip(ctx);
        c.setText(text);
        c.setTextSize(10);
        c.setTextColor(textColor);
        c.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(bgColor));
        c.setChipCornerRadius(dp(12));
        c.setChipMinHeight(dp(22));
        c.setEnsureMinTouchTargetSize(false);
        c.setClickable(false);
        c.setCheckable(false);
        c.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(6), 0);
        c.setLayoutParams(lp);
        return c;
    }

    public static Chip statusChip(String status, android.content.Context ctx) {
        int bg, fg;
        String label;
        switch (status != null ? status.toUpperCase() : "") {
            case "MASTERED": case "PASS":
                bg = SUCCESS_LIGHT; fg = SUCCESS; label = "已掌握"; break;
            case "UNKNOWN": case "FAIL":
                bg = ERROR_LIGHT; fg = ERROR; label = "不会"; break;
            case "LEARNING":
                bg = ACCENT_LIGHT; fg = ACCENT; label = "学习中"; break;
            default:
                bg = SURFACE_VARIANT; fg = TEXT_SECONDARY; label = status != null ? status : ""; break;
        }
        return materialChip(label, bg, fg, ctx);
    }

    /** Filter tab — pill shape, active/inactive states */
    public static MaterialButton filterTab(String text, boolean active, View.OnClickListener listener,
                                           android.content.Context ctx) {
        MaterialButton btn = new MaterialButton(ctx);
        btn.setText(text);
        btn.setTextSize(12);
        btn.setTextColor(active ? Color.WHITE : TEXT_SECONDARY);
        btn.setBackgroundColor(active ? PRIMARY : SURFACE_VARIANT);
        btn.setCornerRadius(dp(20));
        btn.setPadding(dp(16), 0, dp(16), 0);
        btn.setMinimumHeight(dp(32));
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        btn.setLayoutParams(lp);
        return btn;
    }

    // ============ Typography helpers ============

    public static TextView pageTitle(String text, android.content.Context ctx) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(22);
        t.setTextColor(TEXT_PRIMARY);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 0, 0, dp(4));
        return t;
    }

    public static TextView sectionTitle(String text, android.content.Context ctx) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(17);
        t.setTextColor(TEXT_PRIMARY);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, 0, 0, dp(8));
        return t;
    }

    // ============ Layout helpers ============

    public static View divider(android.content.Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(SURFACE_VARIANT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(0, dp(12), 0, dp(12));
        v.setLayoutParams(lp);
        return v;
    }

    public static LinearLayout metricColumn(String value, String label, int color,
                                            android.content.Context ctx) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView v = new TextView(ctx);
        v.setText(value);
        v.setTextSize(28);
        v.setTextColor(color);
        v.setTypeface(null, Typeface.BOLD);
        v.setGravity(Gravity.CENTER);
        col.addView(v);

        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTextSize(11);
        l.setTextColor(TEXT_HINT);
        l.setGravity(Gravity.CENTER);
        col.addView(l);
        return col;
    }

    public static LinearLayout emptyState(String message, String emoji, android.content.Context ctx) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(16), dp(48), dp(16), dp(48));

        TextView e = new TextView(ctx);
        e.setText(emoji != null ? emoji : "📭");
        e.setTextSize(36);
        e.setGravity(Gravity.CENTER);
        e.setPadding(0, 0, 0, dp(12));
        box.addView(e);

        TextView m = new TextView(ctx);
        m.setText(message);
        m.setTextSize(14);
        m.setTextColor(TEXT_HINT);
        m.setGravity(Gravity.CENTER);
        m.setLineSpacing(dp(4), 1.2f);
        box.addView(m);
        return box;
    }

    // ============ Legacy helpers for non-Material components ============

    // ---------- Code-block colors ----------
    public static final int CODE_BG   = Color.parseColor("#1E1E2E");
    public static final int CODE_TEXT = Color.parseColor("#CDD6F4");
    public static final int CODE_LANG = Color.parseColor("#89B4FA");

    /**
     * Parse markdown-like text and render with styled code blocks.
     * Even-indexed parts (between fences) = normal text.
     * Odd-indexed parts (inside fences) = code block with dark bg + monospace.
     */
    public static LinearLayout renderMarkdown(String content, android.content.Context ctx) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);

        if (content == null || content.isEmpty()) {
            TextView empty = new TextView(ctx);
            empty.setText("");
            empty.setTextSize(14);
            empty.setTextColor(TEXT_PRIMARY);
            box.addView(empty);
            return box;
        }

        String[] parts = content.split("```");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) continue;

            if (i % 2 == 0) {
                // Regular text — clean up stray bold markers etc.
                String cleaned = part.replaceAll("\\*\\*(.+?)\\*\\*", "$1");
                TextView tv = new TextView(ctx);
                tv.setText(cleaned);
                tv.setTextSize(14);
                tv.setTextColor(TEXT_PRIMARY);
                tv.setLineSpacing(dp(4), 1.3f);
                tv.setPadding(0, dp(6), 0, dp(6));
                box.addView(tv);
            } else {
                // Code block — extract optional language hint on first line
                String lang = "";
                String codeBody = part;
                int nl = part.indexOf('\n');
                if (nl > 0) {
                    String first = part.substring(0, nl).trim();
                    // If first line looks like a language tag (short, no spaces)
                    if (first.length() < 20 && !first.contains(" ")) {
                        lang = first;
                        codeBody = part.substring(nl + 1);
                    }
                }

                // Language label
                if (!lang.isEmpty()) {
                    TextView langLabel = new TextView(ctx);
                    langLabel.setText(lang);
                    langLabel.setTextSize(10);
                    langLabel.setTextColor(CODE_LANG);
                    langLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                    langLabel.setPadding(dp(4), dp(4), 0, dp(6));
                    box.addView(langLabel);
                }

                // Code block container
                LinearLayout codeBox = new LinearLayout(ctx);
                codeBox.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable codeBg = new GradientDrawable();
                codeBg.setCornerRadius(dp(10));
                codeBg.setColor(CODE_BG);
                codeBox.setBackground(codeBg);
                codeBox.setPadding(dp(14), dp(12), dp(14), dp(12));
                LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cblp.setMargins(0, dp(4), 0, dp(10));
                codeBox.setLayoutParams(cblp);

                TextView codeTv = new TextView(ctx);
                codeTv.setText(codeBody);
                codeTv.setTextSize(13);
                codeTv.setTextColor(CODE_TEXT);
                codeTv.setTypeface(android.graphics.Typeface.MONOSPACE);
                codeTv.setLineSpacing(dp(3), 1.15f);
                codeTv.setHorizontallyScrolling(true);
                codeBox.addView(codeTv);
                box.addView(codeBox);
            }
        }
        return box;
    }

    /** Convenience overload without Context (for fragments that don't pass ctx) */
    public static TextView actionBtn(String text, int color, View.OnClickListener listener) {
        return actionBtn(text, color, listener, (android.content.Context) null);
    }

    public static TextView actionBtn(String text, int color, View.OnClickListener listener,
                                     android.content.Context ctx) {
        android.content.Context c = ctx != null ? ctx : appContext;
        TextView btn = new TextView(c);
        btn.setText(text);
        btn.setTextSize(13);
        btn.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(8));
        bg.setColor(color);
        btn.setBackground(bg);
        btn.setPadding(dp(16), dp(12), dp(16), dp(12));
        btn.setGravity(Gravity.CENTER);
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        btn.setLayoutParams(lp);
        return btn;
    }
}
