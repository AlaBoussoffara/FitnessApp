package com.codingweeks.fitnessapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);

        EditText FullName = findViewById(R.id.FullName);
        EditText DateOfBirth = findViewById(R.id.DateOfBirth);
        Spinner spinnerGender = findViewById(R.id.spinnerGender);
        TextView Age = findViewById(R.id.Age);
        EditText Weight = findViewById(R.id.Weight);
        EditText Height = findViewById(R.id.Height);
        Spinner spinnerDietType = findViewById(R.id.spinnerDietType);
        Spinner spinnerActivity = findViewById(R.id.spinnerActivity);
        Spinner spinnerFavActivity = findViewById(R.id.spinnerFavActivity);
        EditText emailField = findViewById(R.id.emailField);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);

        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(this,
                R.array.genders, android.R.layout.simple_spinner_item);
        spinnerGender.setAdapter(genderAdapter);
        ArrayAdapter<CharSequence> dietAdapter = ArrayAdapter.createFromResource(this,
                R.array.diet_types, android.R.layout.simple_spinner_item);
        spinnerDietType.setAdapter(dietAdapter);
        ArrayAdapter<CharSequence> activityAdapter = ArrayAdapter.createFromResource(this,
                R.array.Activity_types, android.R.layout.simple_spinner_item);
        spinnerActivity.setAdapter(activityAdapter);
        ArrayAdapter<CharSequence> FavActivityAdapter = ArrayAdapter.createFromResource(this,
                R.array.Activity_favtypes, android.R.layout.simple_spinner_item);
        spinnerFavActivity.setAdapter(FavActivityAdapter);

        // Date Picker for Date of Birth
        DateOfBirth.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ProfileActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        Calendar birthDate = Calendar.getInstance();
                        birthDate.set(selectedYear, selectedMonth, selectedDay);

                        Calendar today = Calendar.getInstance();
                        int calculatedAge = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR);

                        if (today.get(Calendar.MONTH) < selectedMonth ||
                                (today.get(Calendar.MONTH) == selectedMonth &&
                                        today.get(Calendar.DAY_OF_MONTH) < selectedDay)) {
                            calculatedAge--;
                        }
                        if (calculatedAge > 0) {
                            DateOfBirth.setText(selectedDate); // Update the date of birth
                            Age.setText(String.valueOf(calculatedAge)); // Update the age field
                        } else {
                            Toast.makeText(ProfileActivity.this, "Invalid date of birth!", Toast.LENGTH_SHORT).show();
                            DateOfBirth.setText("");
                            Age.setText("");
                        }
                    },
                    year,
                    month,
                    day
            );
            datePickerDialog.show();
        });


        btnSaveProfile.setOnClickListener(
                v -> {

                    String fullName = FullName.getText().toString().trim();
                    String gender = spinnerGender.getSelectedItem().toString();
                    int age = Integer.parseInt(Age.getText().toString().trim());
                    String dietType = spinnerDietType.getSelectedItem().toString();
                    String weight = Weight.getText().toString().trim();
                    String height = Height.getText().toString().trim();
                    String activity = spinnerActivity.getSelectedItem().toString();
                    String email = emailField.getText().toString();
                    String favActivity = spinnerFavActivity.getSelectedItem().toString();


                    if (fullName.isEmpty()) {
                        Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();

                    } else if (age <= 12 && age >= 0) {
                        Toast.makeText(this, "Sorry..You must be +12 Years old", Toast.LENGTH_SHORT).show();

                    } else if (age < 0) {
                        Toast.makeText(this, "Please enter a valid Date of birth", Toast.LENGTH_SHORT).show();


                    } else if (gender.equals("Select your gender")) {
                        Toast.makeText(this, "Please select a valid gender", Toast.LENGTH_SHORT).show();

                    } else if (weight.isEmpty()) {
                        Toast.makeText(this, "Please enter your weight", Toast.LENGTH_SHORT).show();

                    } else if (height.isEmpty()) {
                        Toast.makeText(this, "Please enter your height", Toast.LENGTH_SHORT).show();

                    } else if (dietType.equals("Select your diet")) {
                        Toast.makeText(this, "Please select a valid diet type", Toast.LENGTH_SHORT).show();

                    } else if (activity.equals("Select your daily activity")) {
                        Toast.makeText(this, "Please select a valid daily activity", Toast.LENGTH_SHORT).show();
                        } else if (favActivity.equals("Select your favourite activity")) {
                        Toast.makeText(this, "Please select a valid favourite activity", Toast.LENGTH_SHORT).show();
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();
                    } else {

                        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_LONG).show();

                        editor.putString("FullName", fullName);
                        editor.putString("DateOfBirth", DateOfBirth.getText().toString());
                        editor.putString("Gender", gender);
                        editor.putInt("Age", age);
                        editor.putString("Weight", weight);
                        editor.putString("Height", height);
                        editor.putString("DietType", dietType);
                        editor.putString("Activity", activity);
                        editor.putString("FavActivity", favActivity);
                        editor.putString("Email", email);

                        if (isFirstRun) {
                            editor.putBoolean("isFirstRun", false);
                        }



                        int bmi = (int)(Integer.parseInt(weight)/Math.pow(0.01*Integer.parseInt(height),2));
                        editor.putInt("BMI", bmi);
                        float hydrationLevelMax=Math.round(Integer.parseInt(weight)*0.3)/10;
                        hydrationLevelMax=hydrationLevelMax+(float)(0.5*Integer.parseInt(activity.replace("mins", ""))/60);


                        int caloriesBurnedMax = (int) (300*Integer.parseInt(activity.replace("mins", ""))/60);
                        if (activity.contains("+")) {caloriesBurnedMax = caloriesBurnedMax + 300;}
                        editor.putInt("CaloriesBurnedMax", caloriesBurnedMax);

                        int caloriesIntakeMax = (int) (10 * Integer.parseInt(weight) + 6.25 * Integer.parseInt(height) - 5 * age)+caloriesBurnedMax;

                        if (gender.equals("Male")) {
                            caloriesIntakeMax = caloriesIntakeMax + 5;
                            hydrationLevelMax=hydrationLevelMax+0.5f;
                        } else {
                            caloriesIntakeMax = caloriesIntakeMax - 161;
                        }
                        editor.putFloat("HydrationLevelMax", hydrationLevelMax);
                        if (dietType.equals("Bulk")) {
                            caloriesIntakeMax = caloriesIntakeMax + 350;
                        }
                        if (dietType.equals("On Cut")) {
                            caloriesIntakeMax = caloriesIntakeMax - 350;
                        }
                        editor.putInt("CaloriesIntakeMax", caloriesIntakeMax);
                        if (dietType=="On Cut") {
                            int proteinIntakeMax = (int) (0.35 * caloriesIntakeMax * 0.25);
                            editor.putInt("ProteinIntakeMax", proteinIntakeMax);
                            int carbsIntakeMax = (int) (0.5 * caloriesIntakeMax * 0.25);
                            editor.putInt("CarbsIntakeMax", carbsIntakeMax);
                            int fatIntakeMax = (int) (0.15 * caloriesIntakeMax * 0.11);
                            editor.putInt("FatIntakeMax", fatIntakeMax);
                        }else{
                            int proteinIntakeMax = (int) (0.33 * caloriesIntakeMax * 0.25);
                            editor.putInt("ProteinIntakeMax", proteinIntakeMax);
                            int carbsIntakeMax = (int) (0.5 * caloriesIntakeMax * 0.25);
                            editor.putInt("CarbsIntakeMax", carbsIntakeMax);
                            int fatIntakeMax = (int) (0.2 * caloriesIntakeMax * 0.11);
                            editor.putInt("FatIntakeMax", fatIntakeMax);
                        }


                        editor.apply();

                        Intent intent = new Intent(ProfileActivity.this, ScrollingActivity.class);
                        startActivity(intent);
                    }
                }
        );

        String fullName = sharedPreferences.getString("FullName", "");
        String dateOfBirth = sharedPreferences.getString("DateOfBirth", "");
        String gender = sharedPreferences.getString("Gender", "");
        String weight = sharedPreferences.getString("Weight", "");
        String height = sharedPreferences.getString("Height", "");
        String dietType = sharedPreferences.getString("DietType", "");
        String activity=sharedPreferences.getString("Activity", "");
        String email = sharedPreferences.getString("Email", "");
        String favActivity = sharedPreferences.getString("FavActivity", "");

        FullName.setText(fullName);
        DateOfBirth.setText(dateOfBirth);
        spinnerGender.setSelection(genderAdapter.getPosition(gender));
        Weight.setText(weight);
        Height.setText(height);
        spinnerDietType.setSelection(dietAdapter.getPosition(dietType));
        spinnerActivity.setSelection(activityAdapter.getPosition(activity));
        emailField.setText(email);
        spinnerFavActivity.setSelection(FavActivityAdapter.getPosition(favActivity));
        if (!TextUtils.isEmpty(dateOfBirth)) {

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = sdf.parse(dateOfBirth);
                if (date != null) {
                    Calendar birthDate = Calendar.getInstance();
                    birthDate.setTime(date);
                    Calendar today = Calendar.getInstance();

                    int calculatedAge = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR);

                    // Adjust age if the birthday hasn't occurred yet this year
                    if (today.get(Calendar.MONTH) < birthDate.get(Calendar.MONTH) ||
                            (today.get(Calendar.MONTH) == birthDate.get(Calendar.MONTH) &&
                                    today.get(Calendar.DAY_OF_MONTH) < birthDate.get(Calendar.DAY_OF_MONTH))) {
                        calculatedAge--;
                        Log.d("ProfileActivity", "Calculated Age+: " + calculatedAge);

                    }

                    if (calculatedAge > 0) {
                        Age.setText(String.valueOf(calculatedAge));
                        editor.putInt("Age", calculatedAge);
                        editor.apply();
                        Log.d("ProfileActivity", "Calculated Age+: " + calculatedAge);

                    } else {
                        Age.setText("");
                        Log.d("ProfileActivity", "Calculated Age:- " + calculatedAge);

                    }
                } else {
                    Age.setText("");
                }
            } catch (ParseException e) {
                e.printStackTrace();
                Age.setText("");
            }
        } else {
            Age.setText("");
        }

    }
}