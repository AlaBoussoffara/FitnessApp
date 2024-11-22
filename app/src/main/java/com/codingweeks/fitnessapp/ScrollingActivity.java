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
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;


public class ScrollingActivity extends AppCompatActivity {

    // ProgressBars in the Toolbar (TableLayout)
    private CustomProgressBar caloriesIntakeProgressBar;
    private CustomProgressBar caloriesBurnedProgressBar;

    // ProgressBars and TextViews in Expanded Section
    private CustomProgressBar customProgressBarProtein;
    private CustomProgressBar customProgressBarCarbs;
    private CustomProgressBar customProgressBarFat;
    private CustomProgressBarHydration customProgressBarHydration;

    //textViews in Expanded Section
    private TextView customBarTextProtein;
    private TextView customBarTextCarbs;
    private TextView customBarTextFat;
    private TextView hydrationTitle;
    private TextView textViewBMI;
    private TextView textViewBMIValue;

    private boolean doubleBackToExitPressedOnce = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scrolling);

        // Initialize AppBarLayout
        AppBarLayout appBarLayout1 = findViewById(R.id.app_bar);
        // Set AppBarLayout initially collapsed
        appBarLayout1.setExpanded(false, false);

        // Initialize ProgressBars in the Toolbar
        caloriesIntakeProgressBar = findViewById(R.id.caloriesIntakeProgressBar);
        caloriesBurnedProgressBar = findViewById(R.id.caloriesBurnedProgressBar);

        // Initialize ProgressBars in the Expanded Section
        customProgressBarProtein = findViewById(R.id.customProgressBar_Protein);
        customProgressBarCarbs = findViewById(R.id.customProgressBar_Carbs);
        customProgressBarFat = findViewById(R.id.customProgressBar_Fat);
        customProgressBarHydration = findViewById(R.id.customProgressBarHydration);

        // Initialize TextViews in the Expanded Section
        customBarTextProtein = findViewById(R.id.custom_bar_text_1);
        customBarTextCarbs = findViewById(R.id.custom_bar_text_2);
        customBarTextFat = findViewById(R.id.custom_bar_text_3);
        hydrationTitle = findViewById(R.id.hydration_title);
        textViewBMI = findViewById(R.id.textViewBMI);
        textViewBMIValue = findViewById(R.id.textViewBMIValue);



        appBarLayout1.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            int totalScrollRange = appBarLayout.getTotalScrollRange();
            float progress = Math.abs((float) verticalOffset / totalScrollRange);

             // Control expanded CustomProgressBar visibility

             customProgressBarProtein.setAlpha(1 - progress);
             customProgressBarCarbs.setAlpha(1 - progress);
             customProgressBarFat.setAlpha(1 - progress);
             customProgressBarHydration.setAlpha(1 - progress);

             customBarTextProtein.setAlpha(1 - progress);
             customBarTextCarbs.setAlpha(1 - progress);
             customBarTextFat.setAlpha(1 - progress);
             hydrationTitle.setAlpha(1 - progress);

             textViewBMI.setAlpha(1 - progress);
             textViewBMIValue.setAlpha(1 - progress);


        });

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

        // Handle the back button press
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (doubleBackToExitPressedOnce) {
                    finish(); // Exit the app
                } else {
                    doubleBackToExitPressedOnce = true;
                    Toast.makeText(ScrollingActivity.this, "Tap back again to exit", Toast.LENGTH_SHORT).show();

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
    }
    public void showStats() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        int caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        int caloriesIntakeMax = sharedPreferences.getInt("CaloriesIntakeMax", 2000);
        int caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        int caloriesBurnedMax = sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        int hydrationLevel = sharedPreferences.getInt("HydrationLevel", 0);
        float hydrationLevelMax = sharedPreferences.getFloat("HydrationLevelMax", 0);
        int proteinIntake = sharedPreferences.getInt("ProteinIntake", 0);
        int carbsIntake = sharedPreferences.getInt("CarbsIntake", 0);
        int fatIntake = sharedPreferences.getInt("FatIntake", 0);
        int proteinIntakeMax = sharedPreferences.getInt("ProteinIntakeMax", 100);
        int carbsIntakeMax = sharedPreferences.getInt("CarbsIntakeMax", 500);
        int fatIntakeMax = sharedPreferences.getInt("FatIntakeMax", 100);

        int bmi = sharedPreferences.getInt("BMI", 0);

        //save the hydration level
        hydrationLevel = getHydrationLevel();
        editor.putInt("HydrationLevel", hydrationLevel);
        editor.apply();

        caloriesIntakeProgressBar.setMaxProgress(caloriesIntakeMax);
        caloriesIntakeProgressBar.setTextColor(0xFFFFFFFF);
        caloriesIntakeProgressBar.animateProgress(0, caloriesIntake, 2000);

        caloriesBurnedProgressBar.setMaxProgress(caloriesBurnedMax);
        caloriesBurnedProgressBar.setTextColor(0xFFFFFFFF);
        caloriesBurnedProgressBar.setOverflowColor(1);
        caloriesBurnedProgressBar.animateProgress(0, caloriesBurned, 2000);

        customProgressBarProtein.setMaxProgress(proteinIntakeMax);
        customProgressBarProtein.setTextColor(0xFFFFFFFF);
        customProgressBarProtein.setUnit("g");
        customProgressBarProtein.setGradientType(1);
        customProgressBarProtein.setOverflowColor(1);
        customProgressBarProtein.animateProgress(0, proteinIntake, 2000);

        customProgressBarCarbs.setMaxProgress(carbsIntakeMax);
        customProgressBarCarbs.setTextColor(0xFFFFFFFF);
        customProgressBarCarbs.setUnit("g");
        customProgressBarCarbs.setGradientType(0);
        customProgressBarCarbs.setOverflowColor(0);
        customProgressBarCarbs.animateProgress(0, carbsIntake, 2000);

        customProgressBarFat.setMaxProgress(fatIntakeMax);
        customProgressBarFat.setTextColor(0xFFFFFFFF);
        customProgressBarFat.setUnit("g");
        customProgressBarFat.setGradientType(2);
        customProgressBarFat.setOverflowColor(2);
        customProgressBarFat.animateProgress(0, fatIntake, 2000);

        customProgressBarHydration.setProgress(hydrationLevel);

        textViewBMIValue.setText(String.valueOf(bmi));
        hydrationTitle.setText(hydrationLevelMax+"L for today");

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

    public void sportActivities(View view) {
        Intent intent = new Intent(this, SportSelectionActivity.class);
        startActivity(intent);
    }
    // Method to check if the app has notification permission
    private void checkNotificationPermission() {
        // Check if permission is granted
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

            // If the user has denied the permission but hasn't checked "Don't ask again"
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, android.Manifest.permission.POST_NOTIFICATIONS)) {
                // Show rationale explaining why the permission is needed
                Snackbar.make(
                                findViewById(R.id.main), // Replace with the ID of your root layout
                                "Notification permission is required for reminders.",
                                Snackbar.LENGTH_INDEFINITE
                        )
                        .setAction("Grant Permission", v -> requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS))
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

    // Method to schedule notifications for specific hours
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
        Intent intent = new Intent(this, HydrationAlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, targetTime, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);



    }
    private int getHydrationLevel() {
        // Get Current Hour
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY); // Heure en format 24h (0-23)
        // Verify if the current hour is in the range (10 AM, 2 PM, 6 PM, 10 PM)
        if (10<=currentHour && currentHour<14) {
            return 25;
        } else if (14<=currentHour && currentHour<18) {
            return 50;
        } else if (18<=currentHour && currentHour<22) {
            return 75;
        } else if (22<=currentHour) {
            return 100;
        } else{
            return 0;
        }
    }


}

