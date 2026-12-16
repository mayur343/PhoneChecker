package com.example.checker;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    // Test list: yahan package names badal sakte hain
    private final List<String> banned = Arrays.asList(
        "com.whatsapp",
        "com.snapchat.android",
        "org.telegram.messenger");

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);
        Button scan = new Button(this);
        scan.setText("SCAN PHONE");
        TextView result = new TextView(this);
        result.setTextSize(20);
        box.addView(scan);
        box.addView(result);
        ScrollView page = new ScrollView(this);
        page.addView(box);
        setContentView(page);

        scan.setOnClickListener(v -> {
            PackageManager pm = getPackageManager();
            StringBuilder found = new StringBuilder();
            for (ApplicationInfo app : pm.getInstalledApplications(0)) {
                if (banned.contains(app.packageName)) {
                    found.append("\n• ").append(pm.getApplicationLabel(app));
                }
            }
            if (found.length() == 0) {
                result.setTextColor(Color.rgb(0, 130, 0));
                result.setText("CLEAR: koi banned app nahi mila");
            } else {
                result.setTextColor(Color.RED);
                result.setText("DETECTED:" + found);
            }
        });
    }
}
