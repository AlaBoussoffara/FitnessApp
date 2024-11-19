package com.codingweeks.fitnessapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class CustomProgressBarHydratation extends View {

    private int progress = 50; // Valeur de progression initiale (50%)
    private Paint paintProgress, paintBackground, paintGraduations;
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
        // Initialisation des Paints pour dessiner la barre de progression et les graduations
        paintProgress = new Paint();
        paintProgress.setColor(Color.BLUE); // Couleur de la barre de progression
        paintProgress.setStyle(Paint.Style.FILL);

        paintBackground = new Paint();
        paintBackground.setColor(Color.LTGRAY); // Couleur de fond
        paintBackground.setStyle(Paint.Style.FILL);

        paintGraduations = new Paint();
        paintGraduations.setColor(Color.BLACK); // Couleur des graduations
        paintGraduations.setTextSize(20f); // Taille du texte des graduations
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Dessiner le fond
        canvas.drawRect(0, 0, getWidth(), getHeight(), paintBackground);

        // Calcul de la hauteur de la barre de progression en fonction du pourcentage
        float progressHeight = (getHeight() * progress) / 100f;

        // Dessiner la barre de progression
        canvas.drawRect(0, getHeight() - progressHeight, getWidth(), getHeight(), paintProgress);

        // Dessiner les graduations
        drawGraduations(canvas);
    }

    // Méthode pour dessiner les graduations
    private void drawGraduations(Canvas canvas) {
        int[] graduationValues = {0, 25, 50, 75, 100};
        float step = getHeight() / 5f;

        for (int i = 0; i < graduationValues.length; i++) {
            float y = getHeight() - (i * step) - 10; // Calcul de la position Y pour chaque graduation
            canvas.drawText(String.valueOf(graduationValues[i]), getWidth() + 10, y, paintGraduations);
        }
    }

    // Méthode pour mettre à jour la progression
    public void setProgress(int progress) {
        this.progress = progress;
        invalidate(); // Redessine la vue avec la nouvelle progression
    }

    // Méthode pour obtenir la valeur de la progression
    public int getProgress() {
        return progress;
    }
}
