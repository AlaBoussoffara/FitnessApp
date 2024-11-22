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
    Spinner typeSpinner, sportSpinner, hourSpinner; // Menus déroulants pour sélectionner type, sport et durée
    TextView caloriesText; // Texte affichant les calories brûlées
    Button saveButton, addButton, undoButton; // Boutons pour les actions utilisateur
    LinearLayout cardContainer; // Conteneur pour les cartes affichées
    int nbr_minutes = 0; // Nombre de minutes sélectionnées
    int MET1 = 0;
    int MET2 = 0; // MET1+MET2=MET : Metabolic Equivalent of Task
    int caloriesActivity,caloriesBurned; // Calories pour l'activité actuelle et totales
    int weightInKg=70; // Poids par défaut (modifiable par les SharedPreferences)
    int lastCaloriesAdded = 0; // Dernière valeur de calories ajoutée
    String selectedHour, selectedSport, selectedType; // Valeurs sélectionnées dans les spinners
    String sport, duration, type; // Détails des activités
    CustomProgressBar customProgressBar; // Barre de progression personnalisée

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sport_selection);

        // Initialisation des SharedPreferences pour sauvegarder les données persistantes
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        cardContainer = findViewById(R.id.card_container);
        String favoriteActivity = sharedPreferences.getString("FavActivity", "");

        // Si une activité favorite est sauvegardée, créer une carte correspondante
        if (!favoriteActivity.isEmpty()) {
            createCardFromFavorite(favoriteActivity);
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

        // Configurer les calories maximales et le poids
        int caloriesBurnedMax = sharedPreferences.getInt("CaloriesBurnedMax", 1000);
        caloriesBurned = sharedPreferences.getInt("CaloriesBurned", 0);
        String weight = sharedPreferences.getString("Weight", "70");
        weightInKg = Integer.parseInt(weight);

        // Configurer la barre de progression personnalisée
        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar.setMaxProgress(caloriesBurnedMax);
        customProgressBar.setOverflowColor(1);
        customProgressBar.animateProgress(0, caloriesBurned, 2000);

        caloriesText = findViewById(R.id.calories_text);
        cardContainer = findViewById(R.id.card_container);

        // Initialiser les spinners et leur contenu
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

        // Listener pour la sélection du type
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedType = parent.getItemAtPosition(position).toString();
                // Mise à jour de MET2 selon le type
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
                updateCalories(); // Mettre à jour les calories
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                MET2 = 0; // Pas de MET si rien n'est sélectionné
            }
        });


        // Listener pour le spinner des sports
        sportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSport = parent.getItemAtPosition(position).toString();
                // Définir MET1 selon le sport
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
                updateCalories(); // Mettre à jour les calories

                // Mettre à jour les types disponibles selon le sport sélectionné
                selectedSport = parent.getItemAtPosition(position).toString();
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

        // Listener pour le spinner des durées
        hourSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedHour = parent.getItemAtPosition(position).toString();
                // Définir le nombre de minutes selon l'option sélectionnée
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
                updateCalories(); // Mettre à jour les calories
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        undoButton = findViewById(R.id.undo_button);
        // Définir un listener pour le bouton d'annulation
        undoButton.setOnClickListener(v -> {
            if (lastCaloriesAdded > 0) {
                // Si des calories ont été ajoutées précédemment, on les soustrait du total
                caloriesBurned = Math.max(0, caloriesBurned - lastCaloriesAdded);

                // Mettre à jour l'affichage de la barre de progression
                customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesBurned, 2000);
                editor.putInt("CaloriesBurned", caloriesBurned); // Enregistrer le nouveau total dans les SharedPreferences
                editor.apply();

                // Réinitialiser les calories récemment ajoutées
                lastCaloriesAdded = 0;

                // Afficher un message à l'utilisateur pour confirmer l'annulation
                Toast.makeText(this, "Dernières calories annulées.", Toast.LENGTH_SHORT).show();
            } else {
                // Si aucune action n'a été effectuée auparavant, informer l'utilisateur
                Toast.makeText(this, "Aucune action à annuler.", Toast.LENGTH_SHORT).show();
            }
        });

        addButton = findViewById(R.id.add_button);
        // Définir un listener pour gérer les clics sur le bouton
        addButton.setOnClickListener(v -> {
            // Enregistrer les calories calculées comme les dernières ajoutées
            lastCaloriesAdded = caloriesActivity;

            // Ajouter les calories de l'activité actuelle au total
            caloriesBurned = caloriesBurned + caloriesActivity;
            customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesBurned, 2000);
            editor.putInt("CaloriesBurned", caloriesBurned); // Enregistrer les données mises à jour dans les SharedPreferences
            editor.apply();

            // Réinitialiser les sélections pour permettre une nouvelle entrée
            sportSpinner.setSelection(0);  // Réinitialiser le spinner des sports
            hourSpinner.setSelection(0);   // Réinitialiser le spinner des heures
            caloriesText.setText("Calories burned: 0");  // Réinitialiser l'affichage des calories
        });

        saveButton = findViewById(R.id.save_button);
        // Définir un listener pour gérer les clics sur le bouton
        saveButton.setOnClickListener(v -> {
            // Récupérer les valeurs sélectionnées dans les spinners
            sport = sportSpinner.getSelectedItem().toString();
            duration = hourSpinner.getSelectedItem().toString();
            type = typeSpinner.getSelectedItem().toString();

            // Vérifier si une carte avec ces valeurs existe déjà
            boolean cardExists = false;
            for (int i = 0; i < cardContainer.getChildCount(); i++) {
                View existingCard = cardContainer.getChildAt(i);
                // Extraire les informations des TextViews dans la carte
                String existingSport = ((TextView) existingCard.findViewById(R.id.sport_text))
                        .getText().toString().replace("Sport: ", "");
                String existingDuration = ((TextView) existingCard.findViewById(R.id.duration_text))
                        .getText().toString().replace("Duration: ", "");
                String existingType = ((TextView) existingCard.findViewById(R.id.type_text))
                        .getText().toString().replace("Type: ", "");

                // Si les valeurs correspondent à une carte existante, définir `cardExists` sur vrai
                if (existingSport.equals(sport) && existingDuration.equals(duration) && existingType.equals(type)) {
                    cardExists = true;
                    break;
                }
            }

            // Si la carte n'existe pas déjà et que les sélections sont valides
            if (!cardExists && !selectedHour.equals("Choose") && !selectedSport.equals("Choose")) {
                // Créer une nouvelle carte
                createCard(sport, duration, type);

                // Ajouter les informations de la carte aux SharedPreferences
                String currentCards = sharedPreferences.getString("SavedCards", ""); // Récupérer les cartes existantes
                String newCard = sport + "," + duration + "," + type; // Créer une nouvelle entrée
                if (!currentCards.isEmpty()) {
                    currentCards += ";"; // Ajouter un séparateur si nécessaire
                }
                currentCards += newCard; // Ajouter la nouvelle carte
                editor.putString("SavedCards", currentCards); // Enregistrer les nouvelles données
                editor.apply();
            } else {
                // Si la carte existe déjà, afficher un message à l'utilisateur
                if (cardExists) {
                    Toast.makeText(this, "La carte existe déjà.", Toast.LENGTH_SHORT).show();
                }
                // Si les sélections ne sont pas valides, afficher un message d'erreu
                else if (selectedHour.equals("Choose") || selectedSport.equals("Choose")) {
                    Toast.makeText(this, "Veuillez sélectionner une heure et un sport.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Crée la carte à partir de l'activité favorite
    private void createCardFromFavorite(String favoriteActivity) {
        String favduration = "30 minutes"; // Définir une durée par défaut pour l'activité favorite
        String favsport = favoriteActivity; // Récupérer le sport sélectionné comme favori
        String favtype = ""; // Initialiser le type à vide
        // Déterminer le type par défaut basé sur l'activité favorite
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
        // Appeler la méthode pour créer une carte avec les informations obtenues
        createCard(favsport, favduration, favtype);
    }

    // Méthode pour créer une carte d'activité
    private void createCard(final String sport, final String duration, final String type) {
        // Charger le layout de la carte
        View card = getLayoutInflater().inflate(R.layout.card_item, cardContainer, false);

        // Configurer les éléments de texte de la carte
        TextView sportText = card.findViewById(R.id.sport_text);
        TextView durationText = card.findViewById(R.id.duration_text);
        TextView typeText = card.findViewById(R.id.type_text);

        sportText.setText("Sport: " + sport); // Définir le texte pour le sport
        durationText.setText("Duration: " + duration); // Définir le texte pour la durée
        typeText.setText("Type: " + type); // Définir le texte pour le type

        // Configurer le bouton de suppression dans la carte
        Button deleteButton = card.findViewById(R.id.delete_button);
        deleteButton.setOnClickListener(deleteView -> {
            // Supprimer la carte du conteneur
            cardContainer.removeView(card);

            // Supprimer les données de la carte des SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String savedCards = sharedPreferences.getString("SavedCards", ""); // Récupérer les cartes sauvegardées
            String cardToRemove = sport + "," + duration + "," + type;  // Identifier la carte à supprimer

            // Supprimer la carte des données sauvegardées en nettoyant les séparateurs
            savedCards = savedCards.replace(cardToRemove, "").replace(";;", ";"); // Supprimer la carte et nettoyer
            if (savedCards.startsWith(";")) savedCards = savedCards.substring(1);
            if (savedCards.endsWith(";")) savedCards = savedCards.substring(0, savedCards.length() - 1);

            editor.putString("SavedCards", savedCards); // Mettre à jour les données sauvegardées
            editor.apply(); // Appliquer les modifications
        });

        // Ajouter un listener pour cliquer sur une carte et récupérer ses données
        card.setOnClickListener(cardView -> {
            // Extraire les informations directement des TextViews
            String sportValue = sportText.getText().toString().replace("Sport: ", "").trim();
            String durationValue = durationText.getText().toString().replace("Duration: ", "").trim();
            String typeValue = typeText.getText().toString().replace("Type: ", "").trim();

            // Mettre à jour les spinners avec les valeurs extraites
            setSpinnerSelection(sportSpinner, sportValue);
            sportSpinner.post(() -> {
                setSpinnerSelection(hourSpinner, durationValue);
                setSpinnerSelection(typeSpinner, typeValue);
            });
        });

        // Ajouter la carte au conteneur
        cardContainer.addView(card);
    }

    // Méthode pour mettre à jour l'affichage des calories
    private void updateCalories() {
        // Calculer les calories en fonction des METs, du poids et de la durée
        caloriesActivity = ((MET1+MET2) * weightInKg * nbr_minutes) / 60;
        // Mettre à jour l'affichage avec les calories calculées
        caloriesText.setText("Calories burned: " + caloriesActivity);
    }

    // Méthode pour définir la sélection d'un spinner à une valeur spécifique
    private void setSpinnerSelection(Spinner spinner, String value) {
        // Parcourir les éléments du spinner pour trouver la valeur correspondante
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            if (spinner.getAdapter().getItem(i).toString().equals(value)) {
                spinner.setSelection(i); // Définir la sélection sur l'indice correspondant
                break;
            }
        }
    }
}
