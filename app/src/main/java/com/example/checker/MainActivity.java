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
        page
