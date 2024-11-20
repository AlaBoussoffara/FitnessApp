package com.codingweeks.fitnessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MoreInfoActivity extends AppCompatActivity {
    CustomProgressBarHydration customProgressBarHydration;
    TextView hydration_title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_info);

        customProgressBarHydration =findViewById(R.id.customProgressBarHydration);
        hydration_title=findViewById(R.id.hydration_title);
        CustomProgressBar customProgressBar_protein = findViewById(R.id.customProgressBar_Protein);
        CustomProgressBar customProgressBar_fat = findViewById(R.id.customProgressBar_Fat);
        CustomProgressBar customProgressBar_carbs = findViewById(R.id.customProgressBar_Carbs);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        int hydrationLevel = sharedPreferences.getInt("HydrationLevel", 0);
        float hydrationLevelMax = sharedPreferences.getFloat("HydrationLevelMax", 0);
        int proteinIntake = sharedPreferences.getInt("ProteinIntake", 0);
        int carbsIntake = sharedPreferences.getInt("CarbsIntake", 0);
        int fatIntake = sharedPreferences.getInt("FatIntake", 0);
        int proteinIntakeMax = sharedPreferences.getInt("ProteinIntakeMax", 100);
        int carbsIntakeMax = sharedPreferences.getInt("CarbsIntakeMax", 500);
        int fatIntakeMax = sharedPreferences.getInt("FatIntakeMax", 100);
        hydration_title.setText(hydrationLevelMax+"L for today");

        customProgressBarHydration.setProgress(hydrationLevel);

        customProgressBar_protein.setGradientType(1);
        customProgressBar_protein.setOverflowColor(1);
        customProgressBar_protein.setMaxProgress(proteinIntakeMax);
        customProgressBar_protein.animateProgress(0, proteinIntake,2000);

        customProgressBar_carbs.setGradientType(0);
        customProgressBar_carbs.setOverflowColor(0);
        customProgressBar_carbs.setMaxProgress(carbsIntakeMax);
        customProgressBar_carbs.animateProgress(0, carbsIntake,2000);

        customProgressBar_fat.setGradientType(2);
        customProgressBar_fat.setOverflowColor(2);
        customProgressBar_fat.setMaxProgress(fatIntakeMax);
        customProgressBar_fat.animateProgress(0, fatIntake,2000);

    }
}