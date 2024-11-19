package com.codingweeks.fitnessapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class CustomProgressBarHydratation extends View {

    private int progress = 50; // Valeur de progression initiale (50%)
    private Paint paintProgress, paintBackground, paintGraduations, paintLines;
    private int maxProgress = 100;

    public CustomProgressBarHydratation(Context context) {
        super(context);
        init();
    }

    public CustomProgressBarHydratation(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Peinture pour la barre de progression
        paintProgress = new Paint();
        paintProgress.setColor(Color.CYAN);
        paintProgress.setStyle(Paint.Style.FILL);

        // Peinture pour le fond
        paintBackground = new Paint();
        paintBackground.setColor(Color.LTGRAY);
        paintBackground.setStyle(Paint.Style.FILL);

        // Peinture pour les textes de graduation
        paintGraduations = new Paint();
        paintGraduations.setColor(Color.BLACK);
        paintGraduations.setTextSize(30f); // Taille du texte
        paintGraduations.setAntiAlias(true);

        // Peinture pour les lignes de graduation
        paintLines = new Paint();
        paintLines.setColor(Color.DKGRAY);
        paintLines.setStrokeWidth(2f); // Épaisseur des lignes
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Dessiner le fond
        canvas.drawRect(0, 0, getWidth(), getHeight(), paintBackground);

        // Calculer la hauteur de la barre de progression
        float progressHeight = (getHeight() * progress) / (float) maxProgress;

        // Dessiner la barre de progression
        canvas.drawRect(0, getHeight() - progressHeight, getWidth(), getHeight(), paintProgress);

        // Dessiner les graduations
        drawGraduations(canvas);
    }

    private void drawGraduations(Canvas canvas) {
        int[] graduationValues = {0, 25, 50, 75, 100}; // Valeurs des graduations
        float step = getHeight() / (float) (graduationValues.length - 1); // Distance entre graduations

        for (int i = 0; i < graduationValues.length; i++) {
            // Calculer la position Y pour chaque graduation
            float y = getHeight() - (i * step);

            // Dessiner la ligne de graduation
            canvas.drawLine(0, y, getWidth(), y, paintLines);

            // Dessiner le texte de graduation à droite
            if(i!=0) {
                canvas.drawText(
                        String.valueOf(graduationValues[i]) + "%", // Le texte à dessiner
                        getWidth() - 120, // Position X légèrement avant la fin de la vue
                        y + 25, // Position Y avec un ajustement pour centrer
                        paintGraduations
                );
            }
            else{
                canvas.drawText(
                        String.valueOf(graduationValues[i]) + "%", // Le texte à dessiner
                        getWidth() - 120, // Position X légèrement avant la fin de la vue
                        y - 15, // Position Y avec un ajustement pour centrer
                        paintGraduations
                );

            }

        }

    }

    // Méthode pour mettre à jour la progression
    public void setProgress(int progress) {
        this.progress = Math.max(0, Math.min(progress, maxProgress)); // Limiter la progression entre 0 et 100
        invalidate(); // Forcer le redessin
    }

    // Méthode pour obtenir la progression actuelle
    public int getProgress() {
        return progress;
    }
}

