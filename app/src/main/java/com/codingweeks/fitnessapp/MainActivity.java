package com.codingweeks.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        CustomProgressBar customProgressBar1 = findViewById(R.id.customProgressBar1);
        customProgressBar1.setMaxProgress(2900);
        customProgressBar1.setProgress(3559);
        customProgressBar1.animateProgress(2000);

        CustomProgressBar customProgressBar2 = findViewById(R.id.customProgressBar2);
        customProgressBar2.setMaxProgress(1800);
        customProgressBar2.setProgress(1249);
        customProgressBar2.animateProgress(2000);
    }
    public void moreInfo(View view) {
        Intent intent = new Intent(this, MoreInfoActivity.class);
        startActivity(intent);
    }
    public void profile(View view) {
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
    }
    public void nutrition(View view) {
        Intent intent = new Intent(this, NutritionActivity.class);
        startActivity(intent);
    }
    public void nearMe(View view) {
        Intent intent = new Intent(this, NearMeActivity.class);
        startActivity(intent);
    }
    public void fitnessNews(View view) {
        Intent intent = new Intent(this, FitnessNewsActivity.class);
        startActivity(intent);
    }
    public void sportSelection(View view) {
        Intent intent = new Intent(this, SportSelectionActivity.class);
        startActivity(intent);
    }
}
