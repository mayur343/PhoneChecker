package com.example.checker;

import android.app.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final int G = 0xFF00FF80, DIM = 0xFF00784A, RED = 0xFFFF3755,
            WHITE = 0xFFE1FFF0, BG = 0xFF000604, PANEL = 0xFF02140D;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private Set<String> banned;
    private LinearLayout page;
    private ScrollView scroll;
    private boolean onHome;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("data", MODE_PRIVATE);
        banned = new TreeSet<>(prefs.getStringSet("banned",
                new HashSet<>(Arrays.asList("WhatsApp", "Snapchat", "Telegram"))));
        FrameLayout root = new FrameLayout(this);
        root.addView(new Rain(this));
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(24), dp(40), dp(24), dp(32));
        scroll.addView(page);
        root.addView(scroll);
        setContentView(root);
        boot();
    }

    @Override
    public void onBackPressed() {
        if (onHome) super.onBackPressed(); else home();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void clear() {
        handler.removeCallbacksAndMessages(null);
        page.removeAllViews();
        scroll.scrollTo(0, 0);
        onHome = false;
    }

    // ---------- screens ----------

    private void boot() {
        clear();
        gap(24);
        add(new Hex(this, G, false), 200);
        TextView title = label("SCANIX", 52, G);
        title.setShadowLayer(1, dp(3), 0, RED);
        add(title, -2);
        add(label("by MAYURSINH", 16, WHITE), -2);
        gap(24);
        final TextView term = panel("root@scanix:~$ ./init", DIM);
        final String[] lines = {"[ OK ] core loaded", "[ OK ] app scanner",
                "[ OK ] banned list", "> booting..._"};
        for (int i = 0; i < lines.length; i++) {
            final String s = lines[i];
            handler.postDelayed(() -> term.append("\n" + s), 500L * (i + 1));
        }
        handler.postDelayed(this::home, 2800);
    }

    private void home() {
        clear();
        onHome = true;
        header();
        gap(20);
        Start start = new Start(this);
        start.setOnClickListener(v -> scan());
        start.setContentDescription("Start scan");
        add(start, 210);
        gap(16);
        panel("> status : ARMED\n> targets: " + banned.size() + " apps\n> last   : "
                + prefs.getString("last", "--"), DIM);
        button("// BANNED LIST", this::listScreen);
        button("// SCAN LOG", this::logScreen);
    }

    private void listScreen() {
        clear();
        header();
        final EditText name = new EditText(this);
        name.setHint("> app ka naam likhein");
        name.setSingleLine(true);
        name.setTextColor(G);
        name.setHintTextColor(DIM);
        name.setTypeface(Typeface.MONOSPACE);
        add(name, -2);
        button("+ ADD", () -> {
            String n = name.getText().toString().trim();
            if (!n.isEmpty()) banned.add(n);
            saveList();
        });
        button("- REMOVE", () -> {
            String n = name.getText().toString().trim();
            banned.removeIf(x -> x.equalsIgnoreCase(n));
            saveList();
        });
        panel("> banned_list:\n  " + TextUtils.join("\n  ", banned), DIM);
        button("// BACK", this::home);
    }

    private void saveList() {
        prefs.edit().putStringSet("banned", new HashSet<>(banned)).apply();
        listScreen();
    }

    private void logScreen() {
        clear();
        header();
        panel("> scan_log:\n\n" + prefs.getString("log", "(khali hai)"), DIM);
        button("// CLEAR LOG", () -> {
            prefs.edit().remove("log").apply();
            logScreen();
        });
        button("// BACK", this::home);
    }

    private void scan() {
        clear();
        header();
        add(label("SCANNING TARGET...", 18, WHITE), -2);
        add(new Hex(this, G, true), 190);
        final TextView percent = label("0%", 40, G);
        add(percent, -2);
        final ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(G));
        add(bar, 16);
        final TextView term = panel("$ read installed_apps", DIM);

        PackageManager pm = getPackageManager();
        final List<String> names = new ArrayList<>();
        final List<String> found = new ArrayList<>();
        for (ApplicationInfo app : pm.getInstalledApplications(0)) {
            String n = pm.getApplicationLabel(app).toString();
            names.add(n);
            for (String x : banned) {
                if (n.equalsIgnoreCase(x)) {
                    found.add(n);
                    break;
                }
            }
        }
        final int steps = 25;
        for (int i = 1; i <= steps; i++) {
            final int step = i;
            handler.postDelayed(() -> {
                percent.setText(step * 100 / steps + "%");
                bar.setProgress(step * 100 / steps);
                if (!names.isEmpty()) {
                    String now = names.get((names.size() - 1) * step / steps);
                    term.setText("$ read installed_apps\n  checking: " + now + "\n$ compare list_");
                }
            }, 130L * i);
        }
        handler.postDelayed(() -> resultScreen(names.size(), found), 130L * steps + 400);
    }

    private void resultScreen(int total, List<String> found) {
        clear();
        header();
        boolean bad = !found.isEmpty();
        int color = bad ? RED : G;
        add(new Hex(this, color, bad ? "!" : "OK"), 170);
        add(label(bad ? "ACCESS ALERT" : "ALL GOOD", 16, WHITE), -2);
        add(label(bad ? "THREAT DETECTED" : "PHONE CLEAR", 28, color), -2);
        gap(8);
        String time = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US).format(new Date());
        StringBuilder s = new StringBuilder("> apps scanned : " + total
                + "\n> threats      : " + found.size());
        for (String n : found) s.append("\n  [x] ").append(n);
        s.append("\n> ").append(time);
        panel(s.toString(), color);
        prefs.edit().putString("last", time).apply();
        button("// SCAN AGAIN", this::scan);
        button("// SAVE REPORT", () -> {
            String entry = time + " | threats: " + found.size()
                    + (bad ? " | " + TextUtils.join(", ", found) : "");
            String old = prefs.getString("log", "");
            if (!old.contains(entry)) prefs.edit().putString("log", entry + "\n\n" + old).apply();
            Toast.makeText(this, "Report save ho gayi", Toast.LENGTH_SHORT).show();
        });
        button("// HOME", this::home);
        if (bad) notifyUser(found.size());
        else getSystemService(NotificationManager.class).cancel(1);
    }

    private void notifyUser(int count) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        Notification.Builder n;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                    "scan", "Scan alerts", NotificationManager.IMPORTANCE_HIGH));
            n = new Notification.Builder(this, "scan");
        } else {
            n = new Notification.Builder(this);
        }
        n.setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Scanix alert")
                .setContentText(count + " banned app mile hain");
        nm.notify(1, n.build());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    // ---------- small helpers ----------

    private void add(View v, int heightDp) {
        page.addView(v, new LinearLayout.LayoutParams(-1, heightDp < 0 ? -2 : dp(heightDp)));
    }

    private void gap(int h) {
        add(new View(this), h);
    }

    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        return t;
    }

    private void header() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(new Hex(this, G, false), new LinearLayout.LayoutParams(dp(58), dp(58)));
        TextView t = label("  SCANIX", 28, G);
        row.addView(t);
        add(row, -2);
        gap(16);
    }

    private TextView panel(String s, int edge) {
        TextView t = label(s, 15, edge == RED ? WHITE : G);
        t.setGravity(Gravity.START);
        t.setBackground(new Cut(edge, edge == RED ? 0xFF1E040A : PANEL));
        t.setPadding(dp(18), dp(14), dp(18), dp(14));
        add(t, -2);
        gap(14);
        return t;
    }

    private void button(String s, Runnable action) {
        TextView t = label(s, 17, G);
        t.setBackground(new Cut(G, PANEL));
        t.setPadding(0, dp(15), 0, dp(15));
        t.setClickable(true);
        t.setFocusable(true);
        t.setOnClickListener(v -> action.run());
        add(t, -2);
        gap(12);
    }

    // ---------- drawings ----------

    static class Cut extends Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int edge, fill;

        Cut(int edge, int fill) {
            this.edge = edge;
            this.fill = fill;
        }

        @Override
        public void draw(Canvas c) {
            RectF r = new RectF(getBounds());
            r.inset(3, 3);
            float k = Math.min(30, r.height() / 3);
            Path path = new Path();
            path.moveTo(r.left + k, r.top);
            path.lineTo(r.right, r.top);
            path.lineTo(r.right, r.bottom - k);
            path.lineTo(r.right - k, r.bottom);
            path.lineTo(r.left, r.bottom);
            path.lineTo(r.left, r.top + k);
            path.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(fill);
            c.drawPath(path, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4);
            p.setColor(edge);
            c.drawPath(path, p);
        }

        @Override public void setAlpha(int a) { }
        @Override public void setColorFilter(ColorFilter f) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    static class Rain extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private float[] drop;

        Rain(Context c) {
            super(c);
            p.setTypeface(Typeface.MONOSPACE);
        }

        @Override
        protected void onDraw(Canvas c) {
            c.drawColor(BG);
            float cell = 16 * getResources().getDisplayMetrics().density;
            int cols = (int) (getWidth() / cell) + 1;
            if (drop == null || drop.length != cols) {
                drop = new float[cols];
                for (int i = 0; i < cols; i++) drop[i] = random.nextInt(60) - 20;
            }
            p.setTextSize(cell * 0.7f);
            String chars = "01ABCDEF<>/#$";
            for (int i = 0; i < cols; i++) {
                for (int j = 0; j < 12; j++) {
                    p.setColor(Color.argb(110 - j * 9, 0, 255, 128));
                    int at = random.nextInt(chars.length());
                    c.drawText(chars, at, at + 1, i * cell, (drop[i] - j) * cell, p);
                }
                drop[i] += 0.5f;
                if ((drop[i] - 12) * cell > getHeight()) drop[i] = -random.nextInt(20);
            }
            postInvalidateDelayed(90);
        }
    }

    static class Hex extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;
        private final boolean moving;
        private final String word;

        Hex(Context c, int color, boolean moving) {
            super(c);
            this.color = color;
            this.moving = moving;
            this.word = null;
        }

        Hex(Context c, int color, String word) {
            super(c);
            this.color = color;
            this.moving = false;
            this.word = word;
        }

        @Override
        protected void onDraw(Canvas c) {
            float x = getWidth() / 2f, y = getHeight() / 2f, r = Math.min(x, y) * 0.94f;
            Path h = new Path();
            for (int i = 0; i < 6; i++) {
                double a = Math.toRadians(60 * i + 30);
                float px = x + r * (float) Math.cos(a), py = y + r * (float) Math.sin(a);
                if (i == 0) h.moveTo(px, py); else h.lineTo(px, py);
            }
            h.close();
            p.setStyle(Paint.Style.FILL);
            p.setColor(color == RED ? 0xFF23040A : PANEL);
            c.drawPath(h, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(r / 18);
            p.setColor(color);
            c.drawPath(h, p);
            if (word != null) {
                p.setStyle(Paint.Style.FILL);
                p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(r * 0.7f);
                c.drawText(word, x, y + r * 0.25f, p);
                return;
            }
            float turn = moving ? (SystemClock.uptimeMillis() % 3000) * 0.12f : 0;
            p.setStrokeWidth(r / 30);
            for (int i = 0; i < 4; i++) {
                c.drawArc(x - r * .76f, y - r * .76f, x + r * .76f, y + r * .76f, i * 90 + turn, 55, false, p);
                c.drawArc(x - r * .58f, y - r * .58f, x + r * .58f, y + r * .58f, i * 90 + 40 - turn, 55, false, p);
            }
            float w = r * .22f, t = r * .38f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(BG);
            c.drawRoundRect(x - w, y - t, x + w, y + t, r * .08f, r * .08f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(r / 24);
            p.setColor(WHITE);
            c.drawRoundRect(x - w, y - t, x + w, y + t, r * .08f, r * .08f, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);
            p.setTypeface(Typeface.MONOSPACE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(r * .14f);
            c.drawText("101", x, y - r * .09f, p);
            c.drawText("011", x, y + r * .19f, p);
            float line = y;
            if (moving) line = y + t * (float) Math.sin(SystemClock.uptimeMillis() / 250.0);
            p.setColor(RED);
            c.drawRect(x - r * .36f, line - r / 60, x + r * .36f, line + r / 60, p);
            if (moving) postInvalidateDelayed(30);
        }
    }

    static class Start extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Start(Context c) {
            super(c);
            setClickable(true);
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas c) {
            float x = getWidth() / 2f, y = getHeight() / 2f, r = Math.min(x, y) / 1.05f;
            float u = r / 185f;
            p.setStyle(Paint.Style.FILL);
            p.setShader(new RadialGradient(x, y, r, new int[]{0x8800FF80, 0x0000FF80},
                    new float[]{0.65f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, r, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4 * u);
            float turn = (SystemClock.uptimeMillis() % 9000) * 0.04f;
            for (int i = 0; i < 60; i++) {
                double a = Math.toRadians(i * 6);
                float r1 = (i % 5 == 0 ? 162 : 170) * u, r2 = 185 * u;
                p.setColor(i % 5 == 0 ? G : DIM);
                c.drawLine(x + r1 * (float) Math.cos(a), y + r1 * (float) Math.sin(a),
                        x + r2 * (float) Math.cos(a), y + r2 * (float) Math.sin(a), p);
            }
            p.setColor(G);
            p.setStrokeWidth(9 * u);
            for (int i = 0; i < 3; i++) {
                c.drawArc(x - 152 * u, y - 152 * u, x + 152 * u, y + 152 * u, i * 120 + turn, 80, false, p);
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(isPressed() ? WHITE : G);
            c.drawCircle(x, y, 128 * u, p);
            p.setColor(BG);
            Path play = new Path();
            play.moveTo(x - 22 * u, y - 72 * u);
            play.lineTo(x - 22 * u, y - 4 * u);
            play.lineTo(x + 36 * u, y - 38 * u);
            play.close();
            c.drawPath(play, p);
            p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(42 * u);
            c.drawText("START", x, y + 46 * u, p);
            c.drawText("SCAN", x, y + 90 * u, p);
            postInvalidateDelayed(40);
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
    }
                    }
