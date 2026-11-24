package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ItineraryDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long itineraryId;
    private ItSiteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_itinerary_detail);

        db = new DatabaseHelper(this);
        itineraryId = getIntent().getLongExtra("itinerary_id", -1);

        TextView title = findViewById(R.id.txtItTitle);
        title.setText(db.getItineraryName(itineraryId));

        ListView listView = findViewById(R.id.listItSites);
        TextView txtEmpty = findViewById(R.id.txtEmptyItSites);

        adapter = new ItSiteAdapter(new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setEmptyView(txtEmpty);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Site site = adapter.getItem(position);
            if (site == null) return;

            String[] options = {
                    "Voir les détails",
                    "Monter",
                    "Descendre",
                    "Retirer de l'itinéraire"
            };

            new AlertDialog.Builder(this)
                    .setTitle(site.getName())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(this, SiteDetailActivity.class);
                            intent.putExtra("site_id", site.getId());
                            startActivity(intent);
                        } else if (which == 1) {
                            db.moveSiteInItinerary(itineraryId, site.getId(), -1);
                            reload();
                        } else if (which == 2) {
                            db.moveSiteInItinerary(itineraryId, site.getId(), 1);
                            reload();
                        } else if (which == 3) {
                            db.removeSiteFromItinerary(itineraryId, site.getId());
                            reload();
                        }
                    })
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<Site> list = db.getItinerarySites(itineraryId);
        adapter.clear();
        adapter.addAll(list);
        adapter.notifyDataSetChanged();
    }

    private class ItSiteAdapter extends ArrayAdapter<Site> {

        ItSiteAdapter(List<Site> list) {
            super(ItineraryDetailActivity.this, 0, list);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_site, parent, false);
            }

            Site site = getItem(position);

            ImageView img = convertView.findViewById(R.id.imgSite);
            TextView name = convertView.findViewById(R.id.txtName);
            TextView gov = convertView.findViewById(R.id.txtGovernorate);
            TextView cat = convertView.findViewById(R.id.txtCategory);

            name.setText((position + 1) + ". " + site.getName());
            gov.setText(site.getGovernorate());
            cat.setText(site.getCategory());

            int resId = getResources().getIdentifier(
                    site.getImageName(), "drawable", getPackageName());
            if (resId != 0) {
                img.setImageResource(resId);
            } else {
                img.setImageDrawable(null);
            }

            return convertView;
        }
    }
}