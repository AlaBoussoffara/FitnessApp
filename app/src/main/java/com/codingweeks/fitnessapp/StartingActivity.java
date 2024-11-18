package com.codingweeks.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;


import androidx.appcompat.app.AppCompatActivity;

public class StartingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_starting);
        new Handler().postDelayed(() -> {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);
            if (isFirstRun) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
            } else{
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
            }
        }, 4000);


    }
}