package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView imgHome = findViewById(R.id.imgHome);
        Button btnDiscover = findViewById(R.id.btnDiscover);
        Button btnFavorites = findViewById(R.id.btnHomeFavorites);
        Button btnItineraries = findViewById(R.id.btnHomeItineraries);

        // Photo d'accueil (optionnelle): drawable nommé home_cover
        int resId = getResources().getIdentifier(
                "home_cover", "drawable", getPackageName());
        if (resId != 0) {
            imgHome.setImageResource(resId);
        }

        btnDiscover.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SiteListActivity.class)));

        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoritesActivity.class)));

        btnItineraries.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ItinerariesActivity.class)));
    }
}