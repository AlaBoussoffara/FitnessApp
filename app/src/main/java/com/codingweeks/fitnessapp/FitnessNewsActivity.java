package com.codingweeks.fitnessapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

public class FitnessNewsActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fitness_news);

        WebView webView = findViewById(R.id.webView);
        webView.loadUrl("https://news.google.com/search?q=google+sports&qpvt=google+sports+news&FORM=EWRE&hl=fr&gl=FR&ceid=FR:fr");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebViewClient(new WebViewClient());


        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
                return true;
            }
        });
    }


}