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

        EditText FullName = findViewById(R.id.FullName);
        EditText DateOfBirth = findViewById(R.id.DateOfBirth);
        Spinner spinnerGender = findViewById(R.id.spinnerGender);
        Spinner spinnerDietType = findViewById(R.id.spinnerDietType);
        Spinner spinnerActivity = findViewById(R.id.spinnerActivity);
        EditText Weight = findViewById(R.id.Weight);
        EditText Height = findViewById(R.id.Height);
        TextView Age = findViewById(R.id.Age);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);
        EditText EmailField = findViewById(R.id.emailField);

        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(this,
                R.array.genders, android.R.layout.simple_spinner_item);
        spinnerGender.setAdapter(genderAdapter);

        ArrayAdapter<CharSequence> dietAdapter = ArrayAdapter.createFromResource(this,
                R.array.diet_types, android.R.layout.simple_spinner_item);
        spinnerDietType.setAdapter(dietAdapter);

        ArrayAdapter<CharSequence> activityAdapter = ArrayAdapter.createFromResource(this,
                R.array.Activity_types, android.R.layout.simple_spinner_item);
        spinnerActivity.setAdapter(activityAdapter);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String storedName = sharedPreferences.getString("name", "");
        String storedGender = sharedPreferences.getString("gender", "");
        String storedDietType = sharedPreferences.getString("dietType", "");
        String storedWeight = sharedPreferences.getString("weight", "");
        String storedHeight = sharedPreferences.getString("height", "");
        String storedActivity = sharedPreferences.getString("activity", "");
        String storedEmail = sharedPreferences.getString("email", "");
        String storedDate = sharedPreferences.getString("date", "");
        int storedAge = sharedPreferences.getInt("age", 0);

        FullName.setText(storedName);
        spinnerGender.setSelection(genderAdapter.getPosition(storedGender));
        spinnerDietType.setSelection(dietAdapter.getPosition(storedDietType));
        Weight.setText(storedWeight);
        Height.setText(storedHeight);
        spinnerActivity.setSelection(activityAdapter.getPosition(storedActivity));
        EmailField.setText(storedEmail);
        DateOfBirth.setText(storedDate);
        if (storedAge > 0) {
            Age.setText(String.valueOf(storedAge));
        } else {
            Age.setText("");
        }


        if (!TextUtils.isEmpty(storedDate)) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = sdf.parse(storedDate);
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

        Age.setText(storedAge > 0 ? String.valueOf(storedAge) : "");
        DateOfBirth.setText(storedDate);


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

        btnSaveProfile.setOnClickListener(v -> {
            String fullName = FullName.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();
            String dietType = spinnerDietType.getSelectedItem().toString();
            String weight = Weight.getText().toString().trim();
            String height = Height.getText().toString().trim();
            String activity = spinnerActivity.getSelectedItem().toString();
            String email = EmailField.getText().toString().trim();
            String dateOfBirth = DateOfBirth.getText().toString();

            if (TextUtils.isEmpty(fullName)) {
                showToast("Please enter your name");
            } else if (calculatedAge <= 12 && calculatedAge >= 0) {
                showToast("Sorry..You must be +12 Years old");
            } else if (calculatedAge < 0) {
                showToast("Please enter a valid Date of Birth");
            } else if (gender.equals("Select your gender")) {
                showToast("Please select a valid gender");
            } else if (TextUtils.isEmpty(weight)) {
                showToast("Please enter your weight");
            } else if (TextUtils.isEmpty(height)) {
                showToast("Please enter your height");
            } else if (dietType.equals("Select your diet")) {
                showToast("Please select a valid diet type");
            } else if (activity.equals("Select your daily activity")) {
                showToast("Please select a valid daily activity");
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showToast("Invalid email");
            } else {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("name", fullName);
                editor.putString("gender", gender);
                editor.putString("dietType", dietType);
                editor.putString("weight", weight);
                editor.putString("height", height);
                editor.putString("activity", activity);
                editor.putString("email", email);
                editor.putInt("age", calculatedAge);
                editor.putString("date", dateOfBirth);
                editor.apply();

                showToast("Profile saved successfully!");
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
