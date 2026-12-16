package com.example.checker;

import android.app.*;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private Set<String> banned;
    private TextView result, listView;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("data", MODE_PRIVATE);
        banned = new TreeSet<>(prefs.getStringSet("banned",
            new HashSet<>(Arrays.asList("WhatsApp", "Snapchat", "Telegram"))));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 48, 48, 48);
        Button scan = button("SCAN PHONE");
        result = new TextView(this);
        result.setTextSize(18);
        EditText name = new EditText(this);
        name.setHint("App ka naam (jaise Instagram)");
        name.setSingleLine(true);
        Button add = button("ADD TO LIST");
        Button remove = button("REMOVE FROM LIST");
        listView = new TextView(this);
        box.addView(scan);
        box.addView(result);
        box.addView(name);
        box.addView(add);
        box.addView(remove);
        box.addView(listView);
        ScrollView page = new ScrollView(this);
        page.addView(box);
        setContentView(page);
        showList();

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }

        scan.setOnClickListener(v -> scanPhone());
        add.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (!n.isEmpty()) banned.add(n);
            name.setText("");
            save();
        });
        remove.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            banned.removeIf(x -> x.equalsIgnoreCase(n));
            name.setText("");
            save();
        });
    }

    private Button button(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        return btn;
    }

    private void save() {
        prefs.edit().putStringSet("banned", new HashSet<>(banned)).apply();
        showList();
    }

    private void showList() {
        listView.setText("\nBanned list:\n" + String.join("\n", banned));
    }

    private void scanPhone() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(0);
        StringBuilder found = new StringBuilder();
        int count = 0;
        for (ApplicationInfo app : apps) {
            String label = pm.getApplicationLabel(app).toString();
            for (String x : banned) {
                if (label.equalsIgnoreCase(x)) {
                    found.append("\n• ").append(label);
                    count++;
                    break;
                }
            }
        }
        String time = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US).format(new Date());
        String report = "\nREPORT\nDate: " + time
            + "\nApps checked: " + apps.size()
            + "\nBanned found: " + count;
        if (count == 0) {
            result.setTextColor(Color.rgb(0, 130, 0));
            result.setText(report + "\nStatus: CLEAR\n");
        } else {
            result.setTextColor(Color.RED);
            result.setText(report + "\nStatus: DETECTED" + found + "\n");
            notifyUser(count);
        }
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
            .setContentTitle("Banned app detected")
            .setContentText(count + " app mile hain");
        nm.notify(1, n.build());
    }
}
