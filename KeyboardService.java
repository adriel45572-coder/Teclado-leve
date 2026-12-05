package com.leve.teclado;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

/** Teclado minimalista: so texto, sem animacoes, sem servicos extras. */
public class KeyboardService extends InputMethodService {

    private static final int BG = 0xFF101010, KEY = 0xFF2A2A2A, FN = 0xFF1C1C1C;
    private static final int ON = 0xFF5A5A5A, SEL = 0xFF3D3D6B, TXT = 0xFFFFFFFF;
    private static final int LETTERS = 0, SYM1 = 1, SYM2 = 2, EMOJI = 3, CLIP = 4;

    private static final String[] LET = {"qwertyuiop", "asdfghjkl\u00e7", "zxcvbnm"};
    private static final String[] S1 = {"1234567890", "@#$_&-+()/", "*\"':;!?"};
    private static final String[] S2 = {
            "~`|\u2022\u221a\u03c0\u00f7\u00d7\u00b6\u2206",
            "\u00a3\u00a2\u20ac\u00a5^\u00b0={}\\",
            "%\u00a9\u00ae\u2122[]<>"};
    private static final String EMOJIS = "\ud83d\ude00 \ud83d\ude03 \ud83d\ude04 \ud83d\ude01 \ud83d\ude06 \ud83d\ude05 \ud83d\ude02 \ud83e\udd23 \ud83d\ude0a \ud83d\ude07 \ud83d\ude42 \ud83d\ude43 \ud83d\ude09 \ud83d\ude0c \ud83d\ude0d \ud83e\udd70 \ud83d\ude18 \ud83d\ude17 \ud83d\ude19 \ud83d\ude1a \ud83d\ude0b \ud83d\ude1b \ud83d\ude1c \ud83e\udd2a \ud83d\ude1d \ud83e\udd11 \ud83e\udd17 \ud83e\udd2d \ud83e\udd2b \ud83e\udd14 \ud83e\udd10 \ud83e\udd28 \ud83d\ude10 \ud83d\ude11 \ud83d\ude36 \ud83d\ude0f \ud83d\ude12 \ud83d\ude44 \ud83d\ude2c \ud83d\ude14 \ud83d\ude2a \ud83e\udd24 \ud83d\ude34 \ud83d\ude37 \ud83e\udd12 \ud83e\udd15 \ud83e\udd22 \ud83e\udd2e \ud83e\udd27 \ud83e\udd75 \ud83e\udd76 \ud83e\udd74 \ud83d\ude35 \ud83e\udd2f \ud83e\udd20 \ud83e\udd73 \ud83d\ude0e \ud83e\udd13 \ud83e\uddd0 \ud83d\ude15 \ud83d\ude1f \ud83d\ude41 \ud83d\ude2e \ud83d\ude2f \ud83d\ude32 \ud83d\ude33 \ud83e\udd7a \ud83d\ude26 \ud83d\ude27 \ud83d\ude28 \ud83d\ude30 \ud83d\ude25 \ud83d\ude22 \ud83d\ude2d \ud83d\ude31 \ud83d\ude16 \ud83d\ude23 \ud83d\ude1e \ud83d\ude13 \ud83d\ude29 \ud83d\ude2b \ud83e\udd71 \ud83d\ude24 \ud83d\ude21 \ud83d\ude20 \ud83e\udd2c \ud83d\ude08 \ud83d\udc7f \ud83d\udc80 \ud83d\udca9 \ud83e\udd21 \ud83d\udc7b \ud83d\udc7d \ud83e\udd16 \ud83d\udc4d \ud83d\udc4e \ud83d\udc4c \ud83e\udd1e \ud83e\udd1f \ud83e\udd18 \ud83e\udd19 \ud83d\udc48 \ud83d\udc49 \ud83d\udc46 \ud83d\udc47 \ud83d\udc4b \ud83e\udd1a \u270b \ud83d\udd96 \ud83d\udc4f \ud83d\ude4c \ud83e\udd1d \ud83d\ude4f \ud83d\udcaa \u2764\ufe0f \ud83e\udde1 \ud83d\udc9b \ud83d\udc9a \ud83d\udc99 \ud83d\udc9c \ud83d\udda4 \ud83e\udd0d \ud83e\udd0e \ud83d\udc94 \ud83d\udc95 \ud83d\udc96 \ud83d\udc97 \ud83d\udc98 \ud83d\udc9d \ud83d\udd25 \u2728 \u2b50 \ud83c\udf1f \ud83d\udca5 \ud83d\udcaf \u2705 \u274c \u2753 \u2757 \ud83c\udf89 \ud83c\udf8a \ud83c\udf81 \ud83c\udf82 \ud83c\udf55 \ud83c\udf54 \ud83c\udf5f \ud83c\udf2e \ud83c\udf7a \ud83c\udf7b \u2615 \u26bd \ud83c\udfc0 \ud83d\ude97 \ud83d\ude80 \ud83c\udfe0 \ud83d\udcf1 \ud83d\udcbb \ud83d\udcf7 \ud83c\udfb5 \ud83c\udfb6 \ud83d\udcb0 \ud83d\udccc \ud83d\udc36 \ud83d\udc31 \ud83d\udc2d \ud83d\udc39 \ud83d\udc30 \ud83e\udd8a \ud83d\udc3b \ud83d\udc3c \ud83d\udc28 \ud83d\udc2f \ud83e\udd81 \ud83d\udc2e \ud83d\udc37 \ud83d\udc38 \ud83d\udc35 \ud83d\ude48 \ud83d\ude49 \ud83d\ude4a \ud83d\udc14 \ud83d\udc27 \ud83d\udc26 \ud83e\udd84 \ud83d\udc1d \ud83e\udd8b \ud83c\udf38 \ud83c\udf39 \ud83c\udf3b \ud83c\udf08 \ud83c\udf19 \ud83d\udc40 \ud83d\udc76 \ud83e\udd37 \ud83e\udd26 \ud83d\ude4b \ud83d\udc83 \ud83d\udd7a";

    private final Handler h = new Handler(Looper.getMainLooper());
    private final ArrayList<String> clips = new ArrayList<>();
    private final ArrayList<TextView> letterKeys = new ArrayList<>();
    private final Runnable renderR = new Runnable() { public void run() { render(); } };
    private final ClipboardManager.OnPrimaryClipChangedListener cl =
            new ClipboardManager.OnPrimaryClipChangedListener() {
                public void onPrimaryClipChanged() { grabClip(); }
            };

    private ClipboardManager cm;
    private SharedPreferences prefs;
    private LinearLayout root, toolbar;
    private TextView shiftKey;
    private int mode = LETTERS, shift = 0, scale = 10;
    private long lastShift;
    private String alt;
    private boolean secret;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("k", 0);
        scale = prefs.getInt("s", 10);
        cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.addPrimaryClipChangedListener(cl);
    }

    @Override
    public void onDestroy() {
        cm.removePrimaryClipChangedListener(cl);
        super.onDestroy();
    }

    @Override
    public boolean onEvaluateFullscreenMode() { return false; }

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        render();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        secret = (cls == InputType.TYPE_CLASS_TEXT
                && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
                || (cls == InputType.TYPE_CLASS_NUMBER
                && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        grabClip();
        mode = (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) ? SYM1 : LETTERS;
        shift = 0;
        alt = null;
        render();
        autoCaps();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        h.removeCallbacksAndMessages(null);
        secret = false;
        if (root != null) root.removeAllViews();
    }

    // ---------- area de transferencia ----------

    private void grabClip() {
        if (secret) return;
        try {
            ClipData d = cm.getPrimaryClip();
            if (d == null || d.getItemCount() == 0) return;
            PersistableBundle ex = d.getDescription().getExtras();
            if (ex != null && ex.getBoolean("android.content.extra.IS_SENSITIVE")) return;
            CharSequence t = d.getItemAt(0).coerceToText(this);
            if (t == null) return;
            String s = t.toString();
            if (s.trim().isEmpty()) return;
            if (s.length() > 2000) s = s.substring(0, 2000);
            clips.remove(s);
            clips.add(0, s);
            if (clips.size() > 20) clips.remove(clips.size() - 1);
        } catch (Exception ignored) { }
    }

    // ---------- montagem das telas ----------

    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    private int keyH() { return dp(46f * scale / 10f); }

    private void render() {
        if (root == null) return;
        root.removeAllViews();
        letterKeys.clear();
        shiftKey = null;
        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        fillToolbar();
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(38)));
        View body = mode == EMOJI ? emojiBody() : (mode == CLIP ? clipBody() : keysBody());
        root.addView(body, new LinearLayout.LayoutParams(-1, keyH() * 4));
    }

    private TextView key(String label, float w, int color, int size, Runnable act) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(TXT);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setBackgroundColor(color);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, w);
        int m = dp(1.5f);
        p.setMargins(m, m, m, m);
        t.setLayoutParams(p);
        if (act != null) t.setOnTouchListener(new Tap(color, act));
        return t;
    }

    private void fillToolbar() {
        toolbar.removeAllViews();
        if (alt != null) {
            for (int i = 0; i < alt.length(); i++) {
                final String s = alt.substring(i, i + 1);
                toolbar.addView(key(s, 1f, KEY, 20, new Runnable() {
                    public void run() {
                        commit(s);
                        alt = null;
                        if (shift == 1) { shift = 0; updateCase(); }
                        h.post(new Runnable() { public void run() { fillToolbar(); } });
                    }
                }));
            }
            return;
        }
        boolean keys = mode == LETTERS || mode == SYM1 || mode == SYM2;
        toolbar.addView(key("ABC", 1f, keys ? SEL : FN, 14, new Runnable() {
            public void run() { setMode(LETTERS); } }));
        toolbar.addView(key("Clip", 1f, mode == CLIP ? SEL : FN, 14, new Runnable() {
            public void run() { setMode(CLIP); } }));
        toolbar.addView(key(":)", 1f, mode == EMOJI ? SEL : FN, 14, new Runnable() {
            public void run() { setMode(EMOJI); } }));
        toolbar.addView(key("\u2212", 1f, FN, 16, new Runnable() {
            public void run() { resize(-1); } }));
        toolbar.addView(key("+", 1f, FN, 16, new Runnable() {
            public void run() { resize(1); } }));
        if (mode == CLIP) {
            toolbar.addView(key("Limpar", 1.3f, FN, 14, new Runnable() {
                public void run() { clips.clear(); h.post(renderR); } }));
        }
    }

    private void setMode(int m) {
        mode = m;
        alt = null;
        h.post(renderR);
    }

    private void resize(int d) {
        scale = Math.max(6, Math.min(16, scale + d));
        prefs.edit().putInt("s", scale).apply();
        h.post(renderR);
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private View keysBody() {
        LinearLayout kv = new LinearLayout(this);
        kv.setOrientation(LinearLayout.VERTICAL);
        String[] rows = mode == LETTERS ? LET : (mode == SYM1 ? S1 : S2);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = row();
            String cs = rows[r];
            float side = (10 - cs.length()) / 2f;
            if (r == 2) row.addView(leftKey(side));
            for (int i = 0; i < cs.length(); i++) row.addView(charKey(cs.charAt(i)));
            if (r == 2) {
                TextView d = key("\u2190", side, FN, 18, null);
                d.setOnTouchListener(new DelKey());
                row.addView(d);
            }
            kv.addView(row, new LinearLayout.LayoutParams(-1, 0, 1f));
        }
        LinearLayout b = row();
        b.addView(key(mode == LETTERS ? "?123" : "ABC", 1.5f, FN, 15, new Runnable() {
            public void run() { setMode(mode == LETTERS ? SYM1 : LETTERS); } }));
        b.addView(charKey(','));
        b.addView(key("", 5f, KEY, 14, new Runnable() {
            public void run() { commit(" "); autoCaps(); } }));
        b.addView(charKey('.'));
        b.addView(key("Enter", 1.5f, FN, 13, new Runnable() {
            public void run() { enter(); } }));
        kv.addView(b, new LinearLayout.LayoutParams(-1, 0, 1f));
        return kv;
    }

    private View leftKey(float side) {
        if (mode == LETTERS) {
            shiftKey = key("Aa", side, FN, 15, new Runnable() {
                public void run() { toggleShift(); } });
            updateCase();
            return shiftKey;
        }
        final int target = mode == SYM1 ? SYM2 : SYM1;
        return key(mode == SYM1 ? "=\\<" : "?123", side, FN, 14, new Runnable() {
            public void run() { setMode(target); } });
    }

    private TextView charKey(char c) {
        TextView t = key(String.valueOf(c), 1f, KEY, 18, null);
        if (mode == LETTERS && Character.isLetter(c)) {
            t.setTag(Character.valueOf(c));
            letterKeys.add(t);
            t.setText(String.valueOf(shift == 0 ? c : Character.toUpperCase(c)));
        }
        t.setOnTouchListener(new CharKey(c));
        return t;
    }

    private View emojiBody() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        String[] e = EMOJIS.split(" ");
        LinearLayout row = null;
        for (int i = 0; i < e.length; i++) {
            if (i % 8 == 0) {
                row = row();
                col.addView(row, new LinearLayout.LayoutParams(-1, dp(46)));
            }
            final String s = e[i];
            row.addView(key(s, 1f, BG, 24, new Runnable() {
                public void run() { commit(s); } }));
        }
        for (int i = e.length % 8; i != 0 && i < 8; i++) {
            row.addView(key("", 1f, BG, 24, null));
        }
        sv.addView(col);
        return sv;
    }

    private View clipBody() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int m = dp(1.5f);
        if (secret || clips.isEmpty()) {
            TextView t = new TextView(this);
            t.setText(secret ? "Indispon\u00edvel em campos de senha" : "Nada copiado ainda");
            t.setTextColor(0xFF999999);
            t.setTextSize(15);
            t.setPadding(dp(14), dp(14), dp(14), dp(14));
            col.addView(t);
        }
        for (final String s : new ArrayList<>(secret ? new ArrayList<String>() : clips)) {
            TextView t = new TextView(this);
            t.setText(s);
            t.setTextColor(TXT);
            t.setTextSize(15);
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(dp(12), dp(10), dp(12), dp(10));
            t.setBackgroundColor(KEY);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(m, m, m, m);
            t.setLayoutParams(p);
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { commit(s); } });
            t.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    clips.remove(s);
                    h.post(renderR);
                    return true;
                } });
            col.addView(t);
        }
        sv.addView(col);
        return sv;
    }

    // ---------- digitacao ----------

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void typeChar(char c) {
        if (alt != null) { alt = null; fillToolbar(); }
        String s = String.valueOf(c);
        boolean letter = Character.isLetter(c);
        if (mode == LETTERS && letter && shift != 0) s = s.toUpperCase(Locale.ROOT);
        commit(s);
        if (shift == 1 && letter) { shift = 0; updateCase(); }
    }

    private void del() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else ic.deleteSurroundingTextInCodePoints(1, 0);
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        EditorInfo ei = getCurrentInputEditorInfo();
        int a = ei == null ? 0 : (ei.imeOptions & EditorInfo.IME_MASK_ACTION);
        if (ei != null && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && a != EditorInfo.IME_ACTION_NONE && a != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(a);
        } else {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
        autoCaps();
    }

    private void toggleShift() {
        long n = System.currentTimeMillis();
        if (shift == 2) shift = 0;
        else if (shift == 1 && n - lastShift < 350) shift = 2;
        else shift = shift == 0 ? 1 : 0;
        lastShift = n;
        updateCase();
    }

    private void autoCaps() {
        EditorInfo ei = getCurrentInputEditorInfo();
        InputConnection ic = getCurrentInputConnection();
        if (ei == null || ic == null || ei.inputType == 0 || shift == 2 || mode != LETTERS) return;
        int s = ic.getCursorCapsMode(ei.inputType) != 0 ? 1 : 0;
        if (s != shift) { shift = s; updateCase(); }
    }

    private void updateCase() {
        for (TextView t : letterKeys) {
            char c = ((Character) t.getTag()).charValue();
            t.setText(String.valueOf(shift == 0 ? c : Character.toUpperCase(c)));
        }
        if (shiftKey != null) {
            shiftKey.setBackgroundColor(shift == 0 ? FN : (shift == 1 ? SEL : 0xFF7A3D3D));
        }
    }

    private String altsFor(char c) {
        if (c == '.') return "!?:;\u2026";
        if (mode != LETTERS) return null;
        switch (c) {
            case 'a': return "\u00e1\u00e0\u00e2\u00e3\u00e4";
            case 'e': return "\u00e9\u00e8\u00ea\u00eb";
            case 'i': return "\u00ed\u00ec\u00ee\u00ef";
            case 'o': return "\u00f3\u00f2\u00f4\u00f5\u00f6";
            case 'u': return "\u00fa\u00f9\u00fb\u00fc";
            case 'c': return "\u00e7";
            case 'n': return "\u00f1";
            default: return null;
        }
    }

    // ---------- toques ----------

    private class Tap implements View.OnTouchListener {
        final int color;
        final Runnable act;
        Tap(int c, Runnable a) { color = c; act = a; }
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: v.setBackgroundColor(ON); break;
                case MotionEvent.ACTION_UP: v.setBackgroundColor(color); act.run(); break;
                case MotionEvent.ACTION_CANCEL: v.setBackgroundColor(color); break;
            }
            return true;
        }
    }

    private class CharKey implements View.OnTouchListener, Runnable {
        final char c;
        boolean fired;
        CharKey(char c) { this.c = c; }
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    fired = false;
                    v.setBackgroundColor(ON);
                    if (altsFor(c) != null) h.postDelayed(this, 350);
                    break;
                case MotionEvent.ACTION_UP:
                    h.removeCallbacks(this);
                    v.setBackgroundColor(KEY);
                    if (!fired) typeChar(c);
                    break;
                case MotionEvent.ACTION_CANCEL:
                    h.removeCallbacks(this);
                    v.setBackgroundColor(KEY);
                    break;
            }
            return true;
        }
        public void run() {
            fired = true;
            String a = altsFor(c);
            if (a == null) return;
            if (mode == LETTERS && shift != 0) a = a.toUpperCase(Locale.ROOT);
            alt = a;
            fillToolbar();
        }
    }

    private class DelKey implements View.OnTouchListener, Runnable {
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.setBackgroundColor(ON);
                    del();
                    h.postDelayed(this, 400);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.setBackgroundColor(FN);
                    h.removeCallbacks(this);
                    break;
            }
            return true;
        }
        public void run() {
            del();
            h.postDelayed(this, 55);
        }
    }
}
