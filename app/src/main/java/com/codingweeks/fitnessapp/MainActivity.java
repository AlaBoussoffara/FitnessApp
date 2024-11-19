package com.codingweeks.fitnessapp;

import android.app.SearchManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        showStats();
        }

    @Override
    protected void onResume() {
        super.onResume();
        showStats();
    }
    public void showStats(){
        SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences sharedPreferences1 = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        int caloriesIntakeMax_Value=(int)(10*Integer.parseInt(sharedPreferences1.getString("weight",""))+6.25*Integer.parseInt(sharedPreferences1.getString("height",""))-5*sharedPreferences1.getInt("age",-1));
        if(sharedPreferences1.getString("gender","").equals("Homme")){
            caloriesIntakeMax_Value=caloriesIntakeMax_Value+5;
        }
        else{
            caloriesIntakeMax_Value=caloriesIntakeMax_Value-161;
        }
        if (sharedPreferences1.getString("dietType","").equals("Bulk")){
            caloriesIntakeMax_Value=caloriesIntakeMax_Value+350;
        }
        if (sharedPreferences1.getString("dietType","").equals("On Cut")){
            caloriesIntakeMax_Value=caloriesIntakeMax_Value-350;
        }



        int caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        int caloriesIntakeMax= sharedPreferences.getInt("CaloriesIntakeMax", caloriesIntakeMax_Value);
        int caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        int caloriesBurnedMax= sharedPreferences.getInt("CaloriesBurnedMax", 1500);
        int steps = sharedPreferences.getInt("Steps", 0);
        int bmi = sharedPreferences.getInt("BMI",(int)(Integer.parseInt(sharedPreferences1.getString("weight",""))/Math.pow(0.01*Integer.parseInt(sharedPreferences1.getString("height","")),2)));

        CustomProgressBar caloriesIntakeProgressBar = findViewById(R.id.caloriesIntakeProgressBar);
        caloriesIntakeProgressBar.setMaxProgress(caloriesIntakeMax);
        caloriesIntakeProgressBar.animateProgress(0,caloriesIntake,2000);

        CustomProgressBar caloriesBurnedProgressBar = findViewById(R.id.caloriesBurnedProgressBar);
        caloriesBurnedProgressBar.setMaxProgress(caloriesBurnedMax);
        caloriesBurnedProgressBar.animateProgress(0,caloriesBurned,2000);

        TextView textViewStepsValue = findViewById(R.id.textViewStepsValue);
        textViewStepsValue.setText(String.valueOf(steps));

        TextView textViewBMIValue = findViewById(R.id.textViewBMIValue);
        textViewBMIValue.setText(String.valueOf(bmi));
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
