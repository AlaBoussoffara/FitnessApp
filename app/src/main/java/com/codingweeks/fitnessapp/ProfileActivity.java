package com.codingweeks.fitnessapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class ProfileActivity extends AppCompatActivity {

    private int calculatedAge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        EditText FullName = findViewById(R.id.FullName);
        EditText DateOfBirth = findViewById(R.id.DateOfBirth);
        Spinner spinnerGender = findViewById(R.id.spinnerGender);
        Spinner spinnerDietType = findViewById(R.id.spinnerDietType);
        Spinner spinnerActivity=findViewById(R.id.spinnerActivity);
        EditText Weight = findViewById(R.id.Weight);
        EditText Height = findViewById(R.id.Height);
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

        // Date Picker for Date of Birth
        DateOfBirth.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ProfileActivity.this,(view, selectedYear, selectedMonth, selectedDay) -> {
                String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                DateOfBirth.setText(selectedDate);

                Calendar today = Calendar.getInstance();
                calculatedAge = today.get(Calendar.YEAR) - selectedYear;

                if (today.get(Calendar.DAY_OF_YEAR) < calendar.get(Calendar.DAY_OF_YEAR)) {
                    calculatedAge--;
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
                    String dietType = spinnerDietType.getSelectedItem().toString();
                    String weight = Weight.getText().toString().trim();
                    String height = Height.getText().toString().trim();
                    String activity=spinnerActivity.getSelectedItem().toString();
                    EditText emailField = findViewById(R.id.emailField);
                    String email = emailField.getText().toString();



                    if (fullName.equals("")) {
                        Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();

                    }
                     else if (calculatedAge <= 12 && calculatedAge>=0) {
                        Toast.makeText(this, "Sorry..You must be +12 Years old", Toast.LENGTH_SHORT).show();

                    } else if (calculatedAge <0) {
                        Toast.makeText(this, "Please enter a valid Date of birth", Toast.LENGTH_SHORT).show();


                    }
                    else if (gender.equals("Select your gender")) {
                        Toast.makeText(this, "Please select a valid gender", Toast.LENGTH_SHORT).show();

                    }
                    else if (weight.equals("")) {
                        Toast.makeText(this, "Please enter your weight", Toast.LENGTH_SHORT).show();

                    } else if (height.equals("")) {
                        Toast.makeText(this, "Please enter your height", Toast.LENGTH_SHORT).show();

                    } else if (dietType.equals("Select your diet")) {
                        Toast.makeText(this, "Please select a valid diet type", Toast.LENGTH_SHORT).show();

                    } else if (activity.equals("Select your daily activity")) {
                        Toast.makeText(this, "Please select a valid daily activity", Toast.LENGTH_SHORT).show();}
                    else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
                            Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();
                        }
                     else {

                        Toast.makeText(this, "Saved Profile \nName: " + fullName, Toast.LENGTH_LONG).show();
                        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);
                        editor.putString("name", fullName);
                        editor.putString("gender", gender);
                        editor.putString("dietType", dietType);
                        editor.putString("weight", weight);
                        editor.putString("height", height);
                        editor.putString("activity", activity);
                        editor.apply();
                        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                        startActivity(intent);
                        if (isFirstRun) {
                            editor.putBoolean("isFirstRun", false);
                            editor.apply();
                        }

                    }
                });
    }
}