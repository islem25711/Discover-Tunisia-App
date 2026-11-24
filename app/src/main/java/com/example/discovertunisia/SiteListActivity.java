package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class SiteListActivity extends AppCompatActivity {

    private static final String ALL_GOV = "Tous les gouvernorats";
    private static final String ALL_CAT = "Toutes les catégories";

    private DatabaseHelper db;
    private SiteAdapter adapter;
    private EditText edtSearch;
    private Spinner spinGov;
    private Spinner spinCat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_site_list);

        db = new DatabaseHelper(this);

        edtSearch = findViewById(R.id.edtSearch);
        spinGov = findViewById(R.id.spinGov);
        spinCat = findViewById(R.id.spinCat);
        ListView listView = findViewById(R.id.listSites);
        TextView txtEmpty = findViewById(R.id.txtEmpty);
        Button btnFavorites = findViewById(R.id.btnFavorites);
        Button btnItineraries = findViewById(R.id.btnItineraries);

        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(SiteListActivity.this, FavoritesActivity.class)));

        btnItineraries.setOnClickListener(v ->
                startActivity(new Intent(SiteListActivity.this, ItinerariesActivity.class)));

        adapter = new SiteAdapter(new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setEmptyView(txtEmpty);

        // Remplir les listes déroulantes à partir de la base
        TreeSet<String> govs = new TreeSet<>();
        TreeSet<String> cats = new TreeSet<>();
        for (Site s : db.getAllSites()) {
            govs.add(s.getGovernorate());
            cats.add(s.getCategory());
        }

        List<String> govList = new ArrayList<>();
        govList.add(ALL_GOV);
        govList.addAll(govs);

        List<String> catList = new ArrayList<>();
        catList.add(ALL_CAT);
        catList.addAll(cats);

        ArrayAdapter<String> govAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, govList);
        govAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinGov.setAdapter(govAdapter);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, catList);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinCat.setAdapter(catAdapter);

        // Écouteurs: chaque changement relance la recherche
        AdapterView.OnItemSelectedListener spinnerListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view,
                                               int position, long id) {
                        refresh();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) { }
                };
        spinGov.setOnItemSelectedListener(spinnerListener);
        spinCat.setOnItemSelectedListener(spinnerListener);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Site site = adapter.getItem(position);
            if (site == null) return;
            Intent intent = new Intent(SiteListActivity.this, SiteDetailActivity.class);
            intent.putExtra("site_id", site.getId());
            startActivity(intent);
        });

        refresh();
    }

    private void refresh() {
        String query = edtSearch.getText().toString();

        String gov = null;
        if (spinGov.getSelectedItemPosition() > 0) {
            gov = spinGov.getSelectedItem().toString();
        }

        String cat = null;
        if (spinCat.getSelectedItemPosition() > 0) {
            cat = spinCat.getSelectedItem().toString();
        }

        List<Site> result = db.searchSites(query, gov, cat);
        adapter.clear();
        adapter.addAll(result);
        adapter.notifyDataSetChanged();
    }

    private class SiteAdapter extends ArrayAdapter<Site> {

        SiteAdapter(List<Site> list) {
            super(SiteListActivity.this, 0, list);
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