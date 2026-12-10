package com.example.netguard;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        Button appList = findViewById(R.id.appList);
        appList.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AppSelectionList.class);
            startActivity(i);
        });
    }
}
