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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SportSelectionActivity extends AppCompatActivity {
    Spinner typeSpinner, sportSpinner, hourSpinner;
    TextView caloriesText;
    Button saveButton, addButton, undoButton;
    int nbr_minutes = 0;
    int MET1 = 0;
    int MET2 = 0;
    int caloriesActivity,caloriesBurned;
    String selectedHour, selectedSport, selectedType;
    LinearLayout cardContainer;
    CustomProgressBar customProgressBar;
    int weightInKg=70;
    int lastCaloriesAdded = 0;
    String sport, duration, type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sport_selection);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        cardContainer = findViewById(R.id.card_container);
        String favoriteActivity = sharedPreferences.getString("FavActivity", "");

        // Si l'activité favorite n'est pas vide, on vérifie si la carte existe déjà
        if (!favoriteActivity.isEmpty()) {
            createCardFromFavorite(favoriteActivity);  // Créer la carte si elle n'existe pas déjà
        }

        // Charger les cartes sauvegardées au démarrage
        String savedCards = sharedPreferences.getString("SavedCards", ""); // Récupérer les cartes sauvegardées
        if (!savedCards.isEmpty()) {
            String[] cards = savedCards.split(";"); // Chaque carte est séparée par un point-virgule
            for (String cardInfo : cards) {
                String[] details = cardInfo.split(","); // Chaque détail est séparé par une virgule
                if (details.length == 3) {
                    String sport = details[0];
                    String duration = details[1];
                    String type = details[2];
                    createCard(sport, duration, type);
                }
            }
        }

        int caloriesBurnedMax = sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        String weight = sharedPreferences.getString("Weight", "70");
        weightInKg = Integer.parseInt(weight);

        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar.setMaxProgress(caloriesBurnedMax);
        customProgressBar.setOverflowColor(1);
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
                    case "Sprint":
                        MET2 = 5;
                        break;
                    case "Trail":
                        MET2 = 2;
                        break;
                    case "Butterfly":
                        MET2 = 4;
                        break;
                    case "Breaststroke":
                        MET2 = 1;
                        break;
                    case "Road":
                        MET2 = 1;
                        break;
                    case "Mountain Biking":
                        MET2 = 2;
                        break;
                    case "Track":
                        MET2 = 4;
                        break;
                    case "Vinyasa":
                        MET2 = 1;
                        break;
                    case "Ashtanga":
                        MET2 = 2;
                        break;
                    case "Dumbbells":
                        MET2 = 3;
                        break;
                    case "Body Weight":
                        MET2 = 2;
                        break;
                    default:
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
                updateCalories();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        undoButton = findViewById(R.id.undo_button);
        undoButton.setOnClickListener(v -> {
            if (lastCaloriesAdded > 0) {
                // Supprimer les dernières calories ajoutées
                caloriesBurned = Math.max(0, caloriesBurned - lastCaloriesAdded);

                // Mettre à jour l'affichage
                customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesBurned, 2000);
                editor.putInt("CaloriesBurned", caloriesBurned);
                editor.apply();

                // Réinitialiser les calories récemment ajoutées
                lastCaloriesAdded = 0;

                // Afficher un message
                Toast.makeText(this, "Dernières calories annulées.", Toast.LENGTH_SHORT).show();
            } else {
                // Si aucune action à annuler
                Toast.makeText(this, "Aucune action à annuler.", Toast.LENGTH_SHORT).show();
            }
        });

        // The add button
        addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> {
            // Save the information
            lastCaloriesAdded = caloriesActivity;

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
            sport = sportSpinner.getSelectedItem().toString();
            duration = hourSpinner.getSelectedItem().toString();
            type = typeSpinner.getSelectedItem().toString();

            // Vérifier si la carte existe déjà
            boolean cardExists = false;
            for (int i = 0; i < cardContainer.getChildCount(); i++) {
                View existingCard = cardContainer.getChildAt(i);
                String existingSport = ((TextView) existingCard.findViewById(R.id.sport_text))
                        .getText().toString().replace("Sport: ", "");
                String existingDuration = ((TextView) existingCard.findViewById(R.id.duration_text))
                        .getText().toString().replace("Duration: ", "");
                String existingType = ((TextView) existingCard.findViewById(R.id.type_text))
                        .getText().toString().replace("Type: ", "");

                if (existingSport.equals(sport) && existingDuration.equals(duration) && existingType.equals(type)) {
                    cardExists = true;
                    break;
                }
            }

            if (!cardExists && !selectedHour.equals("Choose") && !selectedSport.equals("Choose")) {
                // Créer et afficher la carte
                createCard(sport, duration, type);

                // Ajouter la carte aux SharedPreferences
                String currentCards = sharedPreferences.getString("SavedCards", "");
                String newCard = sport + "," + duration + "," + type;
                if (!currentCards.isEmpty()) {
                    currentCards += ";";
                }
                currentCards += newCard;
                editor.putString("SavedCards", currentCards);
                editor.apply();
            } else {
                if (cardExists) {
                    Toast.makeText(this, "La carte existe déjà.", Toast.LENGTH_SHORT).show();
                } else if (selectedHour.equals("Choose") || selectedSport.equals("Choose")) {
                    Toast.makeText(this, "Veuillez sélectionner une heure et un sport.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Crée la carte à partir de l'activité favorite
    private void createCardFromFavorite(String favoriteActivity) {
        String favduration = "30 minutes";
        String favsport = favoriteActivity;
        String favtype = "";
        switch (favoriteActivity) {
            case "Running":
                favtype = "Jogging";
                break;
            case "Swimming":
                favtype = "Freestyle";
                break;
            case "Cycling":
                favtype = "Road";
                break;
            case "Yoga":
                favtype = "Hatha";
                break;
            case "Weight Training":
                favtype = "Dumbbells";
                break;
            default:
        }
        // Création de la carte avec ces informations
        createCard(favsport, favduration, favtype);
    }

    private void createCard(final String sport, final String duration, final String type) {
        View card = getLayoutInflater().inflate(R.layout.card_item, cardContainer, false);

        // Configurer les textes
        TextView sportText = card.findViewById(R.id.sport_text);
        TextView durationText = card.findViewById(R.id.duration_text);
        TextView typeText = card.findViewById(R.id.type_text);

        sportText.setText("Sport: " + sport);
        durationText.setText("Duration: " + duration);
        typeText.setText("Type: " + type);

        // Bouton de suppression
        Button deleteButton = card.findViewById(R.id.delete_button);
        deleteButton.setOnClickListener(deleteView -> {
            cardContainer.removeView(card);

            // Supprimer la carte des SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String savedCards = sharedPreferences.getString("SavedCards", "");
            String cardToRemove = sport + "," + duration + "," + type;  // Pas de réaffectation ici, utilisation directe
            savedCards = savedCards.replace(cardToRemove, "").replace(";;", ";"); // Supprimer la carte et nettoyer
            if (savedCards.startsWith(";")) savedCards = savedCards.substring(1);
            if (savedCards.endsWith(";")) savedCards = savedCards.substring(0, savedCards.length() - 1);
            editor.putString("SavedCards", savedCards);
            editor.apply();
        });

        // Ajouter l'OnClickListener pour la carte
        card.setOnClickListener(cardView -> {
            // Extraire les informations directement des TextViews
            String sportValue = sportText.getText().toString().replace("Sport: ", "").trim();
            String durationValue = durationText.getText().toString().replace("Duration: ", "").trim();
            String typeValue = typeText.getText().toString().replace("Type: ", "").trim();

            // Mettre à jour les spinners avec les informations de la carte
            setSpinnerSelection(sportSpinner, sportValue);
            sportSpinner.post(() -> {
                setSpinnerSelection(hourSpinner, durationValue);
                setSpinnerSelection(typeSpinner, typeValue);
            });
        });

        // Ajouter la carte au conteneur
        cardContainer.addView(card);
    }

    // Method to update the displayed calories
    private void updateCalories() {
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
