package com.example.comentaris;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNom, editTextComentari;
    private Button buttonCrear, buttonVeure, buttonEliminar;
    private Spinner spinnerComentaris;
    private TextView textViewComentari;
    private ComentarisDbHelper dbHelper;
    private ArrayAdapter<Comentari> adapter;
    private List<Comentari> comentaris;
    private Comentari comentariSeleccionat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inicialitzarComponents();
        configurarListeners();
        carregarComentaris();
    }

    private void inicialitzarComponents() {
        editTextNom = findViewById(R.id.editTextNom);
        editTextComentari = findViewById(R.id.editTextComentari);
        buttonCrear = findViewById(R.id.buttonCrear);
        buttonVeure = findViewById(R.id.buttonVeure);
        buttonEliminar = findViewById(R.id.buttonEliminar);
        spinnerComentaris = findViewById(R.id.spinnerComentaris);
        textViewComentari = findViewById(R.id.textViewComentari);

        dbHelper = new ComentarisDbHelper(this);
        comentaris = new ArrayList<>();

        // Configurar adapter per al spinner
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, comentaris);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerComentaris.setAdapter(adapter);
    }

    private void configurarListeners() {
        // Listener per al botó crear
        buttonCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                crearComentari();
            }
        });

        // Listener per al botó veure
        buttonVeure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                veureComentari();
            }
        });

        // Listener per al botó eliminar
        buttonEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarComentari();
            }
        });

        // Listener per al spinner
        spinnerComentaris.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < comentaris.size()) {
                    comentariSeleccionat = comentaris.get(position);
                } else {
                    comentariSeleccionat = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                comentariSeleccionat = null;
            }
        });
    }

    private void crearComentari() {
        String nom = editTextNom.getText().toString().trim();
        String text = editTextComentari.getText().toString().trim();

        if (nom.isEmpty() || text.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        Comentari nouComentari = new Comentari(nom, text);
        long id = dbHelper.afegirComentari(nouComentari);

        if (id != -1) {
            Toast.makeText(this, R.string.comment_created, Toast.LENGTH_SHORT).show();
            editTextNom.setText("");
            editTextComentari.setText("");
            carregarComentaris();
        } else {
            Toast.makeText(this, "Error creant el comentari", Toast.LENGTH_SHORT).show();
        }
    }

    private void veureComentari() {
        if (comentariSeleccionat == null) {
            Toast.makeText(this, R.string.select_comment_to_view, Toast.LENGTH_SHORT).show();
            return;
        }

        String textComplet = "Nom: " + comentariSeleccionat.getNom() + "\n\n" +
                           "Text: " + comentariSeleccionat.getText();
        textViewComentari.setText(textComplet);
    }

    private void eliminarComentari() {
        if (comentariSeleccionat == null) {
            Toast.makeText(this, R.string.select_comment_to_delete, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.button_delete)
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    dbHelper.eliminarComentari(comentariSeleccionat.getId());
                    Toast.makeText(this, R.string.comment_deleted, Toast.LENGTH_SHORT).show();
                    textViewComentari.setText("");
                    carregarComentaris();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void carregarComentaris() {
        comentaris.clear();
        List<Comentari> comentarisDb = dbHelper.obtenirTotsComentaris();

        if (comentarisDb.isEmpty()) {
            // Afegir un element dummy per mostrar "No hi ha comentaris"
            Comentari dummy = new Comentari();
            dummy.setNom(getString(R.string.no_comments));
            comentaris.add(dummy);
        } else {
            comentaris.addAll(comentarisDb);
        }

        adapter.notifyDataSetChanged();
        comentariSeleccionat = null;
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}