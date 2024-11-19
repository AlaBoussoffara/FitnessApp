package com.codingweeks.fitnessapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private int calculatedAge;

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

        // Date Picker for Date of Birth
        DateOfBirth.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ProfileActivity.this, (view, selectedYear, selectedMonth, selectedDay) -> {
                String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                DateOfBirth.setText(selectedDate);
                Calendar today = Calendar.getInstance();
                calculatedAge = today.get(Calendar.YEAR) - selectedYear;
                if ((today.get(Calendar.MONTH) < selectedMonth) ||
                        (today.get(Calendar.MONTH) == selectedMonth && today.get(Calendar.DAY_OF_MONTH) < selectedDay)) {
                    calculatedAge--;
                }
                Age.setText(String.valueOf(calculatedAge));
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
                    String activity = spinnerActivity.getSelectedItem().toString();
                    String email = emailField.getText().toString();


                    if (fullName.equals("")) {
                        Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();

                    } else if (calculatedAge <= 12 && calculatedAge >= 0) {
                        Toast.makeText(this, "Sorry..You must be +12 Years old", Toast.LENGTH_SHORT).show();

                    } else if (calculatedAge < 0) {
                        Toast.makeText(this, "Please enter a valid Date of birth", Toast.LENGTH_SHORT).show();


                    } else if (gender.equals("Select your gender")) {
                        Toast.makeText(this, "Please select a valid gender", Toast.LENGTH_SHORT).show();

                    } else if (weight.equals("")) {
                        Toast.makeText(this, "Please enter your weight", Toast.LENGTH_SHORT).show();

                    } else if (height.equals("")) {
                        Toast.makeText(this, "Please enter your height", Toast.LENGTH_SHORT).show();

                    } else if (dietType.equals("Select your diet")) {
                        Toast.makeText(this, "Please select a valid diet type", Toast.LENGTH_SHORT).show();

                    } else if (activity.equals("Select your daily activity")) {
                        Toast.makeText(this, "Please select a valid daily activity", Toast.LENGTH_SHORT).show();
                    } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();
                    } else {

                        Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_LONG).show();

                        editor.putString("FullName", fullName);
                        editor.putString("DateOfBirth", DateOfBirth.getText().toString());
                        editor.putString("Gender", gender);
                        editor.putInt("Age", calculatedAge);
                        editor.putString("Weight", weight);
                        editor.putString("Height", height);
                        editor.putString("DietType", dietType);
                        editor.putString("Activity", activity);
                        editor.putString("Email", email);

                        if (isFirstRun) {
                            editor.putBoolean("isFirstRun", false);
                        }

                        int caloriesIntakeMax = (int) (10 * Integer.parseInt(weight) + 6.25 * Integer.parseInt(height) - 5 * calculatedAge);
                        if (gender.equals("Male")) {
                            caloriesIntakeMax = caloriesIntakeMax + 5;
                        } else {
                            caloriesIntakeMax = caloriesIntakeMax - 161;
                        }
                        if (dietType.equals("Bulk")) {
                            caloriesIntakeMax = caloriesIntakeMax + 350;
                        }
                        if (dietType.equals("On Cut")) {
                            caloriesIntakeMax = caloriesIntakeMax - 350;
                        }
                        editor.putInt("CaloriesIntakeMax", caloriesIntakeMax);

                        int bmi = (int)(Integer.parseInt(weight)/Math.pow(0.01*Integer.parseInt(height),2));
                        editor.putInt("BMI", bmi);

                        editor.apply();

                        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                        startActivity(intent);
                    }
                }
        );

        String fullName = sharedPreferences.getString("FullName", "");
        String dateOfBirth = sharedPreferences.getString("DateOfBirth", "");
        String gender = sharedPreferences.getString("Gender", "");
        int age = sharedPreferences.getInt("Age", 0);
        String weight = sharedPreferences.getString("Weight", "");
        String height = sharedPreferences.getString("Height", "");
        String dietType = sharedPreferences.getString("DietType", "");
        String activity=sharedPreferences.getString("Activity", "");
        String email = sharedPreferences.getString("Email", "");

        FullName.setText(fullName);
        DateOfBirth.setText(dateOfBirth);
        spinnerGender.setSelection(genderAdapter.getPosition(gender));
        Weight.setText(weight);
        Height.setText(height);
        spinnerDietType.setSelection(dietAdapter.getPosition(dietType));
        spinnerActivity.setSelection(activityAdapter.getPosition(activity));
        emailField.setText(email);
        if (age > 0) {
            Age.setText(String.valueOf(age));
        } else {
            Age.setText("");
        }
        if (!TextUtils.isEmpty(dateOfBirth)) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = sdf.parse(dateOfBirth);
                if (date != null) {
                    Calendar birthDate = Calendar.getInstance();
                    birthDate.setTime(date);

                    Calendar today = Calendar.getInstance();
                    calculatedAge = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR);
                    if ((today.get(Calendar.MONTH) < birthDate.get(Calendar.MONTH)) ||
                            (today.get(Calendar.MONTH) == birthDate.get(Calendar.MONTH) &&
                                    today.get(Calendar.DAY_OF_MONTH) < birthDate.get(Calendar.DAY_OF_MONTH))) {
                        calculatedAge--;
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }
}