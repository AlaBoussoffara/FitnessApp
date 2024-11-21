package com.codingweeks.fitnessapp;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    private boolean doubleBackToExitPressedOnce = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        showStats();


        // Initialize the notification permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        Toast.makeText(this, "Notifications enabled!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Notifications permission denied.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        checkNotificationPermission();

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
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);


        float hydrationLevelMax = sharedPreferences.getFloat("HydrationLevelMax", 0);

        scheduleNotificationForHour(10);
        scheduleNotificationForHour(14);
        scheduleNotificationForHour(18);
        scheduleNotificationForHour(22);
    }

    private void checkNotificationPermission() {
        // Check if permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

            // If the user has denied the permission but hasn't checked "Don't ask again"
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                // Show rationale explaining why the permission is needed
                Snackbar.make(
                                findViewById(R.id.main), // Replace with the ID of your root layout
                                "Notification permission is required for reminders.",
                                Snackbar.LENGTH_INDEFINITE
                        )
                        .setAction("Grant Permission", v -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS))
                        .show();
            } else {
                // If the user has permanently denied the permission (selected "Don't ask again"),
                // show a message directing them to the settings to enable the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            // If the permission is already granted, show a toast or handle it as needed
            Toast.makeText(this, "Notifications enabled!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        showStats();
    }

    public void showStats() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        int caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        int caloriesIntakeMax = sharedPreferences.getInt("CaloriesIntakeMax", 0);
        int caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        int caloriesBurnedMax = sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        int steps = sharedPreferences.getInt("Steps", 0);
        int bmi = sharedPreferences.getInt("BMI", 0);

        CustomProgressBar caloriesIntakeProgressBar = findViewById(R.id.caloriesIntakeProgressBar);
        caloriesIntakeProgressBar.setMaxProgress(caloriesIntakeMax);
        caloriesIntakeProgressBar.animateProgress(0, caloriesIntake, 2000);

        CustomProgressBar caloriesBurnedProgressBar = findViewById(R.id.caloriesBurnedProgressBar);
        caloriesBurnedProgressBar.setMaxProgress(caloriesBurnedMax);
        caloriesBurnedProgressBar.animateProgress(0, caloriesBurned, 2000);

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
        SharedPreferences SharedPreferences=getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = SharedPreferences.edit();
        editor.putInt("lastNotificationHour", targetTime);
        editor.apply();
        float hydrationLevelMax = SharedPreferences.getFloat("HydrationLevelMax", 0);
        System.out.println(targetTime);
        Intent intent = new Intent(this, HydrationAlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, targetTime, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);



    }
}
