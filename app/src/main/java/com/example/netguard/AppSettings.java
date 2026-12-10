package com.example.netguard;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AppSettings extends AppCompatActivity {

    private AppItem app;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.app_settings);

        String appName = getIntent().getStringExtra("name");
        String appPackageName = getIntent().getStringExtra("packageName");

        if (appPackageName == null) return;
        if (appName == null) {
            PackageManager pm = getPackageManager();
            ApplicationInfo ai;
            try {
                ai = pm.getApplicationInfo(appPackageName, PackageManager.ApplicationInfoFlags.of(0L));
            } catch (final PackageManager.NameNotFoundException e) {
                return;
            }
            appName = pm.getApplicationLabel(ai).toString();
        }

        Drawable appIcon;
        try {
             appIcon = getPackageManager().getApplicationIcon(appPackageName);
        } catch (PackageManager.NameNotFoundException e) {
            return;
        }

        app = new AppItem(appName, appPackageName, appIcon);

        ImageView image = findViewById(R.id.appIcon);
        image.setImageDrawable(app.icon());

        TextView text = findViewById(R.id.appName);
        text.setText(app.name());

        Button returnButton = findViewById(R.id.buttonSettingsReturn);
        returnButton.setOnClickListener(v -> {
            Intent i = new Intent(AppSettings.this, AppSelectionList.class);
            startActivity(i);
        });
    }
}
