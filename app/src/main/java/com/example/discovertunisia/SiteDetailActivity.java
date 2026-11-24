package com.example.discovertunisia;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class SiteDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Site site;
    private Button btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_site_detail);

        db = new DatabaseHelper(this);

        int siteId = getIntent().getIntExtra("site_id", -1);
        site = db.getSiteById(siteId);

        if (site == null) {
            Toast.makeText(this, "Site introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView img = findViewById(R.id.imgDetail);
        TextView name = findViewById(R.id.txtDetailName);
        TextView info = findViewById(R.id.txtDetailInfo);
        TextView desc = findViewById(R.id.txtDetailDescription);
        btnFavorite = findViewById(R.id.btnFavorite);
        Button btnAddItinerary = findViewById(R.id.btnAddItinerary);
        Button btnMaps = findViewById(R.id.btnMaps);

        name.setText(site.getName());
        info.setText(site.getGovernorate() + " • " + site.getCategory());
        desc.setText(site.getDescription());

        int resId = getResources().getIdentifier(
                site.getImageName(), "drawable", getPackageName());
        if (resId != 0) {
            img.setImageResource(resId);
        }

        updateFavoriteButton();

        btnFavorite.setOnClickListener(v -> {
            if (db.isFavorite(site.getId())) {
                db.removeFavorite(site.getId());
                Toast.makeText(this, "Retiré des favoris", Toast.LENGTH_SHORT).show();
            } else {
                db.addFavorite(site.getId());
                Toast.makeText(this, "Ajouté aux favoris", Toast.LENGTH_SHORT).show();
            }
            updateFavoriteButton();
        });

        btnAddItinerary.setOnClickListener(v -> showItineraryChooser());

        btnMaps.setOnClickListener(v -> {
            String url = "https://www.google.com/maps/search/?api=1&query="
                    + site.getLatitude() + "," + site.getLongitude();
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        });
    }

    private void showItineraryChooser() {
        List<Itinerary> itineraries = db.getItineraries();

        if (itineraries.isEmpty()) {
            Toast.makeText(this,
                    "Créez d'abord un itinéraire (écran Itinéraires)",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String[] names = new String[itineraries.size()];
        for (int i = 0; i < itineraries.size(); i++) {
            names[i] = itineraries.get(i).getName();
        }

        new AlertDialog.Builder(this)
                .setTitle("Ajouter à quel itinéraire ?")
                .setItems(names, (dialog, which) -> {
                    Itinerary chosen = itineraries.get(which);
                    if (db.isSiteInItinerary(chosen.getId(), site.getId())) {
                        Toast.makeText(this, "Déjà dans cet itinéraire",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        db.addSiteToItinerary(chosen.getId(), site.getId());
                        Toast.makeText(this, "Ajouté à " + chosen.getName(),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateFavoriteButton() {
        if (db.isFavorite(site.getId())) {
            btnFavorite.setText("Retirer des favoris");
        } else {
            btnFavorite.setText("Ajouter aux favoris");
        }
    }
}