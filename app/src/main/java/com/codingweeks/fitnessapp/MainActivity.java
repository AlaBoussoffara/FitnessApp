package com.codingweeks.fitnessapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;


public class MainActivity extends AppCompatActivity {
    private boolean doubleBackToExitPressedOnce = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        showStats();
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (doubleBackToExitPressedOnce) {
                    finish(); // Exit the app
                } else {
                    doubleBackToExitPressedOnce = true;
                    Toast.makeText(MainActivity.this, "Tap back again to exit", Toast.LENGTH_SHORT).show();

                    // Reset the flag after 2 seconds
                    new Handler().postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
                }
            }
        };

        // Add the callback to the OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, callback);

        scheduleNotificationForHour(10);
        scheduleNotificationForHour(14);
        scheduleNotificationForHour(18);
        scheduleNotificationForHour(22);
        }

    @Override
    protected void onResume() {
        super.onResume();
        showStats();
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (doubleBackToExitPressedOnce) {
                    finish(); // Exit the app
                } else {
                    doubleBackToExitPressedOnce = true;
                    Toast.makeText(MainActivity.this, "Tap back again to exit", Toast.LENGTH_SHORT).show();

                    // Reset the flag after 2 seconds
                    new Handler().postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
                }
            }
        };
    }
    public void showStats(){
        SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);

        int caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        int caloriesIntakeMax= sharedPreferences.getInt("CaloriesIntakeMax", 0);
        int caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        int caloriesBurnedMax= sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        int steps = sharedPreferences.getInt("Steps", 0);
        int bmi = sharedPreferences.getInt("BMI",0);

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
    public void scheduleNotificationForHour(int targetTime) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, targetTime);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        Intent intent = new Intent(this, HydrationAlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, targetTime, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
    }
}
