package com.codingweeks.fitnessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SportSelectionActivity extends AppCompatActivity {
    Spinner typeSpinner, sportSpinner, hourSpinner;
    TextView caloriesText;
    Button saveButton, addButton;
    int nbr_minutes= 0;
    int calories_par_heure=0;
    int caloriesActivity;
    int caloriesBurned ;
    LinearLayout cardContainer;
    CustomProgressBar customProgressBar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sport_selection);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        int caloriesBurnedMax = sharedPreferences.getInt("caloriesBurnedMax", 1000);
        caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);

        customProgressBar = findViewById(R.id.customProgressBarActivity);
        customProgressBar.setMaxProgress(caloriesBurnedMax);
        customProgressBar.animateProgress(0,caloriesBurned,2000);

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

        // Ajouter un écouteur pour capturer les sélections
        sportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSport = parent.getItemAtPosition(position).toString();
                if ("Course à pied".equals(selectedSport)) {
                    calories_par_heure = 800;
                } else if ("Natation".equals(selectedSport)) {
                    calories_par_heure = 900;
                } else if ("Cyclisme".equals(selectedSport)) {
                    calories_par_heure = 850;
                } else if ("Yoga".equals(selectedSport)) {
                    calories_par_heure = 200;
                } else if ("Musculation".equals(selectedSport)) {
                    calories_par_heure = 300;
                } else {
                    calories_par_heure = 0;
                }
                updateCalories();

                selectedSport = parent.getItemAtPosition(position).toString();

                // Mise à jour des types selon le sport sélectionné
                typeAdapter.clear();
                switch (selectedSport) {
                    case "Course à pied":
                        typeAdapter.addAll("Jogging", "Sprint", "Trail");
                        break;
                    case "Natation":
                        typeAdapter.addAll("Crawl", "Papillon", "Brasse");
                        break;
                    case "Cyclisme":
                        typeAdapter.addAll("Route", "VTT", "Piste");
                        break;
                    case "Yoga":
                        typeAdapter.addAll("Hatha", "Vinyasa", "Ashtanga");
                        break;
                    case "Musculation":
                        typeAdapter.addAll("Haltères", "Poids de corps", "Machines");
                        break;
                    default:
                        typeAdapter.addAll("Aucun type disponible");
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
                String selectedHour = parent.getItemAtPosition(position).toString();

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
                    case "1 heure":
                        nbr_minutes = 60;
                        break;
                    case "1 heure et demi":
                        nbr_minutes = 90;
                        break;
                    default:
                        nbr_minutes = 0;
                }
                // mise à jour de l'affichage
                System.out.println(nbr_minutes);
                updateCalories();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        // Le bouton add
        addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> {
            // Enregistrer les informations

            //mise à jour du total
            caloriesBurned = caloriesBurned + caloriesActivity;
            customProgressBar.animateProgress(customProgressBar.getProgress(),caloriesBurned,2000);
            editor.putInt("CaloriesBurned",caloriesBurned);
            editor.apply();

            // Réinitialiser les sélections pour choisir un autre sport
            sportSpinner.setSelection(0);  // Réinitialiser le sport
            hourSpinner.setSelection(0);   // Réinitialiser la durée
            caloriesText.setText("Calories dépensées: 0");  // Réinitialiser l'affichage des calories
        });

        // Le bouton save
        saveButton = findViewById(R.id.save_button);
        saveButton.setOnClickListener(v -> {
            // Check if a card with the same sport, duration, and type already exists

            // Ajouter une nouvelle carte
            View card = getLayoutInflater().inflate(R.layout.card_item, cardContainer, false);

            // Configurer les textes de la carte
            TextView sportText = card.findViewById(R.id.sport_text);
            TextView durationText = card.findViewById(R.id.duration_text);
            TextView typeText = card.findViewById(R.id.type_text);

            sportText.setText("Sport : " + sportSpinner.getSelectedItem().toString());
            durationText.setText("Durée : " + hourSpinner.getSelectedItem().toString());
            typeText.setText("Type : " + typeSpinner.getSelectedItem().toString());

            // Ajouter un bouton pour supprimer la carte
            Button deleteButton = card.findViewById(R.id.delete_button);
            deleteButton.setOnClickListener(deleteView -> {
                cardContainer.removeView(card);
            });
            boolean cardExists = false;
            for (int i = 0; i < cardContainer.getChildCount(); i++) {
                View existingCard = cardContainer.getChildAt(i);
                String existingSport = ((TextView) existingCard.findViewById(R.id.sport_text))
                        .getText().toString().replace("Sport : ", "");
                String existingDuration = ((TextView) existingCard.findViewById(R.id.duration_text))
                        .getText().toString().replace("Durée : ", "");
                String existingType = ((TextView) existingCard.findViewById(R.id.type_text))
                        .getText().toString().replace("Type : ", "");

                if (existingSport.equals(sportSpinner.getSelectedItem().toString())
                        && existingDuration.equals(hourSpinner.getSelectedItem().toString())
                        && existingType.equals(typeSpinner.getSelectedItem().toString())) {
                    cardExists = true;
                    break;
                }
            }
            card.setOnClickListener(cardView -> {
                // Extract the sport, duration, and type from the card
                String sport = sportText.getText().toString().replace("Sport : ", "").trim();
                String duration = durationText.getText().toString().replace("Durée : ", "").trim();
                String type = typeText.getText().toString().replace("Type : ", "").trim();

                // Set the selections in the spinners
                setSpinnerSelection(sportSpinner, sport);
                sportSpinner.post(() -> {
                    // Set the selection for hourSpinner and typeSpinner
                    setSpinnerSelection(hourSpinner, duration);
                    setSpinnerSelection(typeSpinner, type);
                });
            });
            if (!cardExists) {
                // If the card already exists, do not add it again
                cardContainer.addView(card);
            }


        });
    }
    // Méthode pour mettre à jour les calories affichées
    private void updateCalories() {
        caloriesActivity = (calories_par_heure * nbr_minutes) / 60; // Calcul
        caloriesText.setText("Calories dépensées: " + caloriesActivity);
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