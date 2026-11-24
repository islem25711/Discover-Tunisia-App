package com.example.discovertunisia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ItinerariesActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ArrayAdapter<Itinerary> adapter;
    private EditText edtName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_itineraries);

        db = new DatabaseHelper(this);

        edtName = findViewById(R.id.edtItName);
        Button btnCreate = findViewById(R.id.btnCreateIt);
        ListView listView = findViewById(R.id.listItineraries);
        TextView txtEmpty = findViewById(R.id.txtEmptyIt);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new ArrayList<Itinerary>());
        listView.setAdapter(adapter);
        listView.setEmptyView(txtEmpty);

        btnCreate.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Entrez un nom", Toast.LENGTH_SHORT).show();
                return;
            }
            db.createItinerary(name);
            edtName.setText("");
            reload();
        });

        // Clic: ouvrir l'itinéraire
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Itinerary it = adapter.getItem(position);
            if (it == null) return;
            Intent intent = new Intent(ItinerariesActivity.this, ItineraryDetailActivity.class);
            intent.putExtra("itinerary_id", it.getId());
            startActivity(intent);
        });

        // Clic long: supprimer l'itinéraire
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Itinerary it = adapter.getItem(position);
            if (it == null) return true;
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer l'itinéraire ?")
                    .setMessage(it.getName())
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        db.deleteItinerary(it.getId());
                        reload();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<Itinerary> list = db.getItineraries();
        adapter.clear();
        adapter.addAll(list);
        adapter.notifyDataSetChanged();
    }
}