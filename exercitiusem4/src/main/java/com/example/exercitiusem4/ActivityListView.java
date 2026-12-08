package com.example.exercitiusem4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class ActivityListView extends AppCompatActivity {

    private GeantaAdapter adapter = null;
    private int idModificat = 0;
    private ArrayList<Geanta> listaPrimita = null;
    private static GeantaDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_view);

        database = Room.databaseBuilder(this, GeantaDatabase.class, "GeantaDatabase").
                allowMainThreadQueries().build();

        ListView listViewGenti = findViewById(R.id.listViewGenti);
        Intent intent = getIntent();

       listaPrimita = intent.getParcelableArrayListExtra("listaGenti");

        listaPrimita = (ArrayList<Geanta>) database.geantaDAO().getAllGenti();

        Toast.makeText(this, listaPrimita.toString(), Toast.LENGTH_SHORT).show();
        if (listaPrimita != null) {
            adapter = new GeantaAdapter(listaPrimita, getApplicationContext(), R.layout.layout_list_view);
            listViewGenti.setAdapter(adapter);

            EditText etCautaBrand = findViewById(R.id.etCautaBrand);
            Button btnCauta = findViewById(R.id.btnCauta);

            btnCauta.setOnClickListener(v -> {
                String brandCautat = etCautaBrand.getText().toString().trim();

                List<Geanta> rezultate;
                if (brandCautat.isEmpty()) {
                    rezultate = database.geantaDAO().getAllGenti();
                } else {
                    rezultate = database.geantaDAO().getGentiDupaBrand(brandCautat);
                }

                listaPrimita.clear();
                listaPrimita.addAll(rezultate);
                adapter.notifyDataSetChanged();

                Toast.makeText(this, "Găsite: " + rezultate.size(), Toast.LENGTH_SHORT).show();
            });

            listViewGenti.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    Intent intentModifica = new Intent(getApplicationContext(), exercitiuSem4.class);
                    intentModifica.putExtra("geanta", listaPrimita.get(i));
                    idModificat = i;
                    startActivityForResult(intentModifica, 209);
                    Toast.makeText(getApplicationContext(), listaPrimita.get(i).toString(), Toast.LENGTH_SHORT).show();
                }
            });

            listViewGenti.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                @Override
                public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                    Geanta g = listaPrimita.get(position);
                    database.geantaDAO().delete(g);
                    listaPrimita.remove(position);
                    adapter.notifyDataSetChanged();

                    Toast.makeText(ActivityListView.this, "Geanta stearsa", Toast.LENGTH_SHORT).show();
                    return true;

                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == 209 && data != null) {
                Geanta geantaModificata = data.getParcelableExtra("GEANTA_MEA");
                if (geantaModificata != null) {
                    listaPrimita.set(idModificat, geantaModificata);
                    adapter.notifyDataSetChanged();
                }
            }
        }
    }
}