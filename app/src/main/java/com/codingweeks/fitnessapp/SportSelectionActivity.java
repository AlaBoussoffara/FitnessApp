package com.codingweeks.fitnessapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SportSelectionActivity extends AppCompatActivity {
    Spinner typeSpinner, sportSpinner, hourSpinner;
    TextView caloriesText;
    Button saveButton, addButton;
    int nbr_minutes = 0;
    int MET1 = 0;
    int MET2 = 0;
    int caloriesActivity, caloriesBurned;
    String selectedHour, selectedSport, selectedType;
    LinearLayout cardContainer;
    CustomProgressBar customProgressBar;
    int weightInKg=70;
    double intensityfactor=1.0;
    double waterNeed;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sport_selection);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        int caloriesBurnedMax = sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        String weight = sharedPreferences.getString("Weight", "70");
        weightInKg = Integer.parseInt(weight);

        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar.setMaxProgress(caloriesBurnedMax);
        customProgressBar.animateProgress(0, caloriesBurned, 2000);

        caloriesText = findViewById(R.id.calories_text);
        cardContainer = findViewById(R.id.card_container);

        sportSpinner = findViewById(R.id.sport_spinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.sports_array,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sportSpinner.setAdapter(adapter);

        hourSpinner = findViewById(R.id.hour_spinner);
        ArrayAdapter<CharSequence> hourAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.hours_array,
                android.R.layout.simple_spinner_item);
        hourAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        hourSpinner.setAdapter(hourAdapter);

        typeSpinner = findViewById(R.id.type_spinner);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedType = parent.getItemAtPosition(position).toString();

                // Définir MET2 en fonction du type sélectionné
                switch (selectedType) {
                    case "Jogging":
                        MET2 = 0;
                        intensityfactor=1.2;
                        break;
                    case "Sprint":
                        intensityfactor=2.5;
                        MET2 = 5;
                        break;
                    case "Trail":
                        intensityfactor=2.0;
                        MET2 = 2;
                        break;
                    case "Freestyle":
                        intensityfactor=1.5;
                        MET2 = 0;
                        break;
                    case "Butterfly":
                        intensityfactor=3.0;
                        MET2 = 4;
                        break;
                    case "Breaststroke":
                        intensityfactor=2.5;
                        MET2 = 1;
                        break;
                    case "Road":
                        intensityfactor=1.2;
                        MET2 = 1;
                        break;
                    case "Mountain Biking":
                        intensityfactor=2.2;
                        MET2 = 2;
                        break;
                    case "Track":
                        intensityfactor=2.0;
                        MET2 = 4;
                        break;
                    case "Hatha":
                        intensityfactor=1.1;
                        MET2 = 0;
                        break;
                    case "Vinyasa":
                        intensityfactor=1.8;
                        MET2 = 1;
                        break;
                    case "Ashtanga":
                        intensityfactor=2.5;
                        MET2 = 2;
                        break;
                    case "Dumbbells":
                        intensityfactor=2.0;
                        MET2 = 3;
                        break;
                    case "Body Weight":
                        intensityfactor=1.5;
                        MET2 = 2;
                        break;
                    case "Machines":
                        intensityfactor=2.2;
                        MET2 = 0;
                        break;
                    default:
                        intensityfactor=1.0;
                        MET2 = 0;
                }
                updateCalories(); // Mettre à jour les calories affichées
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                MET2 = 0; // Par défaut, pas de MET
            }
        });


        // Add a listener to capture selections
        sportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSport = parent.getItemAtPosition(position).toString();
                if ("Running".equals(selectedSport)) {
                    MET1 = 7;
                } else if ("Swimming".equals(selectedSport)) {
                    MET1 = 7;
                } else if ("Cycling".equals(selectedSport)) {
                    MET1 = 6;
                } else if ("Yoga".equals(selectedSport)) {
                    MET1 = 2;
                } else if ("Weight Training".equals(selectedSport)) {
                    MET1 = 3;
                } else {
                    MET1 = 0;
                }
                updateCalories();

                selectedSport = parent.getItemAtPosition(position).toString();

                // Update types based on selected sport
                typeAdapter.clear();
                switch (selectedSport) {
                    case "Running":
                        typeAdapter.addAll("Jogging", "Sprint", "Trail");
                        break;
                    case "Swimming":
                        typeAdapter.addAll("Freestyle", "Butterfly", "Breaststroke");
                        break;
                    case "Cycling":
                        typeAdapter.addAll("Road", "Mountain Biking", "Track");
                        break;
                    case "Yoga":
                        typeAdapter.addAll("Hatha", "Vinyasa", "Ashtanga");
                        break;
                    case "Weight Training":
                        typeAdapter.addAll("Dumbbells", "Body Weight", "Machines");
                        break;
                    default:
                        typeAdapter.addAll("No type available");
                }
                typeAdapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });

        hourSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedHour = parent.getItemAtPosition(position).toString();

                switch (selectedHour) {
                    case "15 minutes":
                        nbr_minutes = 15;
                        break;
                    case "30 minutes":
                        nbr_minutes = 30;
                        break;
                    case "45 minutes":
                        nbr_minutes = 45;
                        break;
                    case "1 hour":
                        nbr_minutes = 60;
                        break;
                    case "1 and a half hours":
                        nbr_minutes = 90;
                        break;
                    default:
                        nbr_minutes = 0;
                }
                // Update the display
                System.out.println(nbr_minutes);
                updateCalories();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // The add button
        addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> {
            // Save the information

            // Update the total
            caloriesBurned = caloriesBurned + caloriesActivity;
            customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesBurned, 2000);
            editor.putInt("CaloriesBurned", caloriesBurned);
            editor.apply();

            // Reset the selections to choose another sport
            sportSpinner.setSelection(0);  // Reset the sport
            hourSpinner.setSelection(0);   // Reset the duration
            caloriesText.setText("Calories burned: 0");  // Reset the calorie display
        });

        // The save button
        saveButton = findViewById(R.id.save_button);
        saveButton.setOnClickListener(v -> {
            // Check if a card with the same sport, duration, and type already exists
            View card = getLayoutInflater().inflate(R.layout.card_item, cardContainer, false);

            // Set up the card texts
            TextView sportText = card.findViewById(R.id.sport_text);
            TextView durationText = card.findViewById(R.id.duration_text);
            TextView typeText = card.findViewById(R.id.type_text);

            sportText.setText("Sport: " + sportSpinner.getSelectedItem().toString());
            durationText.setText("Duration: " + hourSpinner.getSelectedItem().toString());
            typeText.setText("Type: " + typeSpinner.getSelectedItem().toString());

            // Add a button to delete the card
            Button deleteButton = card.findViewById(R.id.delete_button);
            deleteButton.setOnClickListener(deleteView -> {
                cardContainer.removeView(card);
            });
            boolean cardExists = false;
            for (int i = 0; i < cardContainer.getChildCount(); i++) {
                View existingCard = cardContainer.getChildAt(i);
                String existingSport = ((TextView) existingCard.findViewById(R.id.sport_text))
                        .getText().toString().replace("Sport: ", "");
                String existingDuration = ((TextView) existingCard.findViewById(R.id.duration_text))
                        .getText().toString().replace("Duration: ", "");
                String existingType = ((TextView) existingCard.findViewById(R.id.type_text))
                        .getText().toString().replace("Type: ", "");

                if (existingSport.equals(sportSpinner.getSelectedItem().toString())
                        && existingDuration.equals(hourSpinner.getSelectedItem().toString())
                        && existingType.equals(typeSpinner.getSelectedItem().toString())) {
                    cardExists = true;
                    break;
                }
            }
            card.setOnClickListener(cardView -> {
                // Extract the sport, duration, and type from the card
                String sport = sportText.getText().toString().replace("Sport: ", "").trim();
                String duration = durationText.getText().toString().replace("Duration: ", "").trim();
                String type = typeText.getText().toString().replace("Type: ", "").trim();

                // Set the selections in the spinners
                setSpinnerSelection(sportSpinner, sport);
                sportSpinner.post(() -> {
                    // Set the selection for hourSpinner and typeSpinner
                    setSpinnerSelection(hourSpinner, duration);
                    setSpinnerSelection(typeSpinner, type);
                });
            });
            if (!cardExists && !selectedHour.equals("Choose") && !selectedSport.equals("Choose")){
                // If the card already exists, do not add it again
                cardContainer.addView(card);
            }
            else {
                if (cardExists) {
                    Toast.makeText(this, "La carte existe déjà.", Toast.LENGTH_SHORT).show();
                } else if (selectedHour.equals("Choose") || selectedSport.equals("Choose")) {
                    Toast.makeText(this, "Veuillez sélectionner une heure et un sport.", Toast.LENGTH_SHORT).show();
                }
            }

        });
    }

    // Method to update the displayed calories
    private void updateCalories() {
        waterNeed= weightInKg * 0.3 * nbr_minutes * intensityfactor/60;
        caloriesActivity = ((MET1+MET2) * weightInKg * nbr_minutes) / 60; // Calculation
        caloriesText.setText("Calories burned: " + caloriesActivity);
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            if (spinner.getAdapter().getItem(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}
