package com.example.checker;

import android.Manifest;
import android.app.*;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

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
        banned = new TreeSet<>(prefs.getStringSet("banned", new HashSet<>(Arrays.asList(
                // Messaging
                "WeChat", "QQ", "Kik", "ooVoo", "Nimbuzz", "Helo", "Qzone", "ShareChat",
                "Viber", "Line", "IMO", "Snow", "ToTok", "Hike",
                // Social
                "Facebook", "Snapchat", "Instagram", "Tumblr", "Reddit",
                // Dating
                "Tinder", "TrulyMadly", "Happn", "Aisle", "Coffee Meets Bagel", "Woo",
                "OkCupid", "Hinge", "Badoo", "Azar", "Bumble", "Tantan", "Elite Singles", "Tagged",
                // File sharing
                "ShareIt", "Xender", "Zapya",
                // Video
                "TikTok", "Likee", "Samosa", "Kwai", "LiveMe", "BigoLive", "Zoom",
                "Fast Films", "VMate", "Uplive", "Vigo Video",
                // Shopping
                "Club Factory", "AliExpress", "Chinabrands", "Gearbest", "Banggood",
                "MiniInTheBox", "TinyDeal", "DHgate", "LightInTheBox", "DX", "EricDress",
                "Zaful", "Tbdress", "Modlily", "Rosegal", "Shein", "Romwe",
                // Games
                "PUBG", "NONO Live", "Clash of Kings", "Mobile Legends",
                // Utility
                "CamScanner", "Beauty Plus", "Truecaller", "360 Security",
                // Browser & News
                "UC Browser", "UC Browser Mini", "News Dog", "Daily Hunt",
                // Other
                "Yelp", "Vokal", "Hungama", "Songs.pk"
        ))));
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
        button("// CONTACT SCAN", this::contactScanStart);
        button("// USAGE SCAN", this::usageScanStart);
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
        button("- REMOVE", () -> askPin(() -> {
            String n = name.getText().toString().trim();
            banned.removeIf(x -> x.equalsIgnoreCase(n));
            saveList();
        }));
        panel("> banned_list:\n  " + TextUtils.join("\n  ", banned), DIM);
        button("// CHANGE PASSWORD", this::changePin);
        button("// BACK", this::home);
    }

    /** Asks for the 4-digit PIN before a remove/delete action. Default PIN: 0101. */
    private void askPin(Runnable onCorrect) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("PIN");
        input.setTextColor(G);
        new AlertDialog.Builder(this)
                .setTitle("Password chahiye")
                .setMessage("Remove/delete ke liye PIN likhein")
                .setView(input)
                .setPositiveButton("OK", (d, w) -> {
                    String entered = input.getText().toString().trim();
                    String real = prefs.getString("pin", "0101");
                    if (entered.equals(real)) {
                        onCorrect.run();
                    } else {
                        Toast.makeText(this, "Galat PIN", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void changePin() {
        askPin(() -> {
            final EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            input.setHint("Naya 4-digit PIN");
            input.setTextColor(G);
            new AlertDialog.Builder(this)
                    .setTitle("Naya password likhein")
                    .setView(input)
                    .setPositiveButton("Save", (d, w) -> {
                        String np = input.getText().toString().trim();
                        if (np.length() >= 4) {
                            prefs.edit().putString("pin", np).apply();
                            Toast.makeText(this, "Password badal gaya", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Kam se kam 4 digit likhein", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void saveList() {
        prefs.edit().putStringSet("banned", new HashSet<>(banned)).apply();
        listScreen();
    }

    private void logScreen() {
        clear();
        header();
        panel("> scan_log:\n\n" + prefs.getString("log", "(khali hai)"), DIM);
        button("// CLEAR LOG", () -> askPin(() -> {
            prefs.edit().remove("log").apply();
            logScreen();
        }));
        button("// BACK", this::home);
    }

    // ---------- contact rank-name scan ----------

    /** Rank abbreviations/words that must not appear as a contact's saved name.
     *  Sorted longest-first so "NB SUB" matches before "SUB". */
    private static final String[] RANK_TOKENS;
    static {
        String[] raw = {
                // Army officers
                "FIELD MARSHAL", "GEN", "LT GEN", "MAJ GEN", "BRIG", "COL", "LT COL",
                "MAJ", "CAPT", "LT",
                // JCOs
                "SUBEDAR MAJOR", "RISALDAR MAJOR", "SUB MAJ", "RIS MAJ",
                "NAIB SUBEDAR", "NAIB RISALDAR", "NB SUB", "NB RIS",
                "SUBEDAR", "RISALDAR", "SUB", "RIS",
                // NCOs / other ranks
                "HAVILDAR", "HAV(L)", "HAV", "NAIK", "NK(L)", "NK",
                "LANCE NAIK", "L/NK", "LNK",
                "LANCE HAVILDAR", "LHAV(L)", "L HAV", "LHAV",
                "SEPOY", "SEP",
                // Corps-specific other ranks
                "GUNNER", "GNR", "SAPPER", "SPR", "SIGNALMAN", "SIGMN",
                "CRAFTSMAN", "CFN", "RIFLEMAN", "RFN", "GUARDSMAN", "GDSM",
                "TROOPER", "TPR", "SOWAR", "SWR",
                // Paramilitary / CAPF
                "DIRECTOR GENERAL", "ADDL DG", "DG",
                "INSPECTOR GENERAL", "DEPUTY INSPECTOR GENERAL", "DIG", "IG",
                "COMMANDANT", "COMDT", "DY COMDT",
                "ASSISTANT COMMANDANT", "AC",
                "ASSISTANT SUB INSPECTOR", "ASI",
                "SUB INSPECTOR", "SI",
                "INSPECTOR", "INSP",
                "HEAD CONSTABLE", "HC", "CONSTABLE", "CT"
        };
        Arrays.sort(raw, (a, b) -> b.length() - a.length());
        RANK_TOKENS = raw;
    }

    private String matchRank(String name) {
        if (name == null) return null;
        String up = name.trim().toUpperCase(Locale.US);
        for (String tok : RANK_TOKENS) {
            if (up.equals(tok) || up.startsWith(tok + " ") || up.startsWith(tok + ".")) return tok;
        }
        return null;
    }

    /** True only if bannedWord appears in label as a whole word, not buried inside
     *  another word — e.g. "Zoom" matches "Zoom" or "Zoom Cloud Meetings" but not
     *  "Zoomcar". Prevents false positives from plain substring matching. */
    private boolean matchesBannedWord(String label, String bannedWord) {
        String pattern = "\\b" + Pattern.quote(bannedWord.toLowerCase(Locale.US)) + "\\b";
        return Pattern.compile(pattern).matcher(label.toLowerCase(Locale.US)).find();
    }

    private void contactScanStart() {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, 2);
        } else {
            contactScanRun();
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == 2) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                contactScanRun();
            } else {
                Toast.makeText(this, "Contacts permission ke bina scan nahi ho sakta", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void contactScanRun() {
        clear();
        header();
        add(label("SCANNING CONTACTS...", 18, WHITE), -2);

        int total = 0;
        List<String[]> matches = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Cursor cur = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER},
                null, null, null);
        if (cur != null) {
            while (cur.moveToNext()) {
                String name = cur.getString(0);
                String number = cur.getString(1);
                if (name == null) continue;
                String key = name + "|" + number;
                if (seen.contains(key)) continue;
                seen.add(key);
                total++;
                String tok = matchRank(name);
                if (tok != null) matches.add(new String[]{name, number == null ? "" : number, tok});
            }
            cur.close();
        }

        boolean bad = !matches.isEmpty();
        int color = bad ? RED : G;
        add(new Hex(this, color, bad ? "!" : "OK"), 170);
        add(label(bad ? "NAMING VIOLATION" : "ALL CLEAR", 16, WHITE), -2);
        add(label(bad ? "RANK NAME FOUND" : "NO RANK NAMES", 26, color), -2);
        gap(8);
        StringBuilder s = new StringBuilder("> contacts checked : " + total
                + "\n> rank-named       : " + matches.size());
        for (String[] m : matches) s.append("\n  [x] ").append(m[0]).append("  (").append(m[2]).append(")");
        panel(s.toString(), color);
        button("// SCAN AGAIN", this::contactScanStart);
        button("// HOME", this::home);
    }

    // ---------- usage-history scan (catches uninstalled banned apps) ----------

    /** Known package-name substrings for common banned apps, lowercase.
     *  Used only to flag a removed app as "looks like a known banned app" —
     *  this is a best-effort hint, not an exact match against the banned list,
     *  because the OS reports uninstalled apps only by package name, not by
     *  their display name. */
    private static final String[] SUSPECT_PACKAGE_HINTS = {
            "whatsapp", "facebook", "instagram", "snapchat", "telegram", "musical",
            "trill", "zhiliaoapp", "wechat", "tencent", "tinder", "bumble", "badoo",
            "okcupid", "hinge", "shareit", "xender", "zapya", "likee", "kwai",
            "bigolive", "vmate", "ucweb", "ucbrowser", "newsdog", "dailyhunt",
            "pubg", "mobilelegends", "moonton", "clashofkings", "camscanner",
            "truecaller", "360security", "aliexpress", "shein", "romwe",
            "clubfactory", "gearbest", "banggood", "yelp", "songspk", "hungama",
            "kik", "viber", "line", "imo", "hike", "zoom", "liveme", "azar",
            "tantan", "woo", "aisle", "happn", "trulymadly"
    };

    private boolean looksSuspect(String pkg) {
        String p = pkg.toLowerCase(Locale.US);
        for (String s : SUSPECT_PACKAGE_HINTS) if (p.contains(s)) return true;
        return false;
    }

    private boolean usageAccessGranted() {
        AppOpsManager aom = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = aom.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void usageScanStart() {
        if (!usageAccessGranted()) {
            clear();
            header();
            add(label("USAGE ACCESS CHAHIYE", 16, WHITE), -2);
            panel("> Scanix ko 'Usage Access' permission chahiye,\n"
                    + "> taaki uninstall ki gayi app ka istemaal\n"
                    + "> history mein dikh sake.\n"
                    + "> Settings khulegi -> us mein Scanix ko ON karo\n"
                    + "> -> fir yahan wapas aao.", DIM);
            button("// OPEN SETTINGS", () -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
            button("// BACK", this::home);
            return;
        }
        usageScanRun();
    }

    private void usageScanRun() {
        clear();
        header();
        add(label("CHECKING USAGE HISTORY...", 18, WHITE), -2);

        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long end = System.currentTimeMillis();
        long start = end - 30L * 24 * 60 * 60 * 1000;
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, start, end);

        PackageManager pm = getPackageManager();
        List<String[]> removed = new ArrayList<>();
        int totalUsed = 0;
        if (stats != null) {
            for (UsageStats u : stats) {
                if (u.getLastTimeUsed() <= 0) continue;
                totalUsed++;
                String pkg = u.getPackageName();
                boolean installedNow;
                try {
                    pm.getApplicationInfo(pkg, 0);
                    installedNow = true;
                } catch (PackageManager.NameNotFoundException e) {
                    installedNow = false;
                }
                if (!installedNow) {
                    String date = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date(u.getLastTimeUsed()));
                    removed.add(new String[]{pkg, date, looksSuspect(pkg) ? "1" : "0"});
                }
            }
        }
        removed.sort((a, b) -> b[1].compareTo(a[1]));

        boolean bad = false;
        for (String[] r : removed) if (r[2].equals("1")) { bad = true; break; }
        int color = bad ? RED : G;
        add(new Hex(this, color, bad ? "!" : "OK"), 170);
        add(label(bad ? "REMOVED-APP ALERT" : "NOTHING SUSPICIOUS", 16, WHITE), -2);
        gap(8);
        StringBuilder s = new StringBuilder("> apps used (30 din)   : " + totalUsed
                + "\n> ab uninstall hai     : " + removed.size());
        for (String[] r : removed) {
            s.append("\n  ").append(r[2].equals("1") ? "[!] " : "[ ] ")
                    .append(r[0]).append("  (last used: ").append(r[1]).append(")");
        }
        if (removed.isEmpty()) s.append("\n  (koi uninstalled app ka recent use nahi mila)");
        s.append("\n\n> [!] = jaana-pehchana banned app jaisa package naam");
        panel(s.toString(), color);
        button("// SCAN AGAIN", this::usageScanRun);
        button("// HOME", this::home);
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
                if (matchesBannedWord(n, x)) {
                    String installed = "?";
                    try {
                        long t = pm.getPackageInfo(app.packageName, 0).firstInstallTime;
                        installed = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date(t));
                    } catch (Exception ignored) {
                    }
                    found.add(n + "  [installed: " + installed + "]");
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

    /** Hexagon logo: with a phone inside, or with a word like "!" or "OK". */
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

    /** Round START SCAN button with a dial. */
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
