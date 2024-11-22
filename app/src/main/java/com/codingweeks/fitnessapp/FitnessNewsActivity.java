package com.codingweeks.fitnessapp;

import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
// Classe pour afficher des actualités fitness dans un WebView
public class FitnessNewsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fitness_news);

        WebView webView = findViewById(R.id.webView);
        // Activation de JavaScript dans le WebView pour permettre l'exécution de scripts sur les pages web
        webView.getSettings().setJavaScriptEnabled(true);

        webView.loadUrl("https://news.google.com/search?q=google+sports&qpvt=google+sports+news&FORM=EWRE&hl=fr&gl=FR&ceid=FR:fr");
        // Configuration d'un WebViewClient pour gérer les actions de navigation au sein du WebView
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Permet de gérer les clics sur les liens sans ouvrir un navigateur externe
                webView.loadUrl(url);
                return true;
            }
        });
    }
}
