package com.example.netguard;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    public interface OnAppClickListener {
        void onAppClick(AppItem app);
    }

    public record AppItem(String name, String packageName, Drawable icon) {}

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.rvApps);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<AppItem> apps = getLaunchableApps();
        recyclerView.setAdapter(new AppListAdapter(apps, app -> launchApp(app.packageName)));
    }
    private List<AppItem> getLaunchableApps() {
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolvedList;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            resolvedList = pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L));
        else
            resolvedList = pm.queryIntentActivities(mainIntent, 0);

        List<AppItem> result = new ArrayList<>();
        Set<String> seenPackages = new HashSet<>();

        for (ResolveInfo resolveInfo : resolvedList) {
            if (resolveInfo.activityInfo == null) continue;
            String pkgName = resolveInfo.activityInfo.packageName;

            if (!seenPackages.add(pkgName)) continue;
            CharSequence label = resolveInfo.loadLabel(pm);
            String appName = !label.isEmpty() ? label.toString() : pkgName;
            Drawable icon = resolveInfo.loadIcon(pm);
            result.add(new AppItem(appName, pkgName, icon));
        }

        result.sort(Comparator.comparing(item -> item.name.toLowerCase()));
        return result;
    }

    private void launchApp(String packageName) {
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent != null)
            startActivity(launchIntent);
        else
            Toast.makeText(this, "Cannotlaunchapp", Toast.LENGTH_SHORT).show();
    }

    private static class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.AppViewHolder> {

        private final List<AppItem> items;
        private final OnAppClickListener onItemClick;

        AppListAdapter(List<AppItem> items, OnAppClickListener onItemClick) {
            this.items = items;
            this.onItemClick = onItemClick;
        }

        static class AppViewHolder extends RecyclerView.ViewHolder {
            final ImageView icon;
            final TextView name;

            AppViewHolder(@NonNull View itemView) {
                super(itemView);
                icon = itemView.findViewById(R.id.ivAppIcon);
                name = itemView.findViewById(R.id.tvAppName);
            }
        }

        @NonNull
        @Override
        public AppListAdapter.AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
            return new AppListAdapter.AppViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AppListAdapter.AppViewHolder holder, int position) {
            AppItem item = items.get(position);
            holder.icon.setImageDrawable(item.icon);
            holder.name.setText(item.name);
            holder.itemView.setOnClickListener(v -> onItemClick.onAppClick(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
