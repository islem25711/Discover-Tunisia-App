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
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private FavAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        db = new DatabaseHelper(this);

        ListView listView = findViewById(R.id.listFavorites);
        TextView txtEmpty = findViewById(R.id.txtEmptyFav);

        adapter = new FavAdapter(new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setEmptyView(txtEmpty);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Site site = adapter.getItem(position);
            if (site == null) return;
            Intent intent = new Intent(FavoritesActivity.this, SiteDetailActivity.class);
            intent.putExtra("site_id", site.getId());
            startActivity(intent);
        });
    }

    // Recharge la liste à chaque retour sur l'écran (après ajout/retrait d'un favori)
    @Override
    protected void onResume() {
        super.onResume();
        List<Site> favorites = db.getFavorites();
        adapter.clear();
        adapter.addAll(favorites);
        adapter.notifyDataSetChanged();
    }

    private class FavAdapter extends ArrayAdapter<Site> {

        FavAdapter(List<Site> list) {
            super(FavoritesActivity.this, 0, list);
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

            name.setText(site.getName());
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
