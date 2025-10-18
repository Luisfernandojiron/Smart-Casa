package com.example.smartcasa;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

public class MainActivity extends AppCompatActivity {

    private ImageView logoUjcv;
    private CardView cardCasa, cardPiso1, cardPiso2, cardPiso3, cardExterior;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupClickListeners();
    }

    /**
     * 🔹 Inicializa los elementos de la interfaz de usuario.
     */
    private void initializeViews() {
        logoUjcv = findViewById(R.id.logo_ujcv);
        cardCasa = findViewById(R.id.card_casa);
        cardPiso1 = findViewById(R.id.card_piso1);
        cardPiso2 = findViewById(R.id.card_piso2);
        cardPiso3 = findViewById(R.id.card_piso3);
        cardExterior = findViewById(R.id.card_exterior);
    }

    /**
     * 🔹 Configura los listeners para los botones y el logo.
     */
    private void setupClickListeners() {

        // 🔸 Click largo en el logo → mostrar información de la app
        logoUjcv.setOnLongClickListener(v -> {
            mostrarInformacionApp();
            return true;
        });

        // 🔸 Navegación a cada pantalla
        cardCasa.setOnClickListener(v -> abrirActividad(CasaActivity.class));
        cardPiso1.setOnClickListener(v -> abrirActividad(Piso1Activity.class));
        cardPiso2.setOnClickListener(v -> abrirActividad(Piso2Activity.class));
        cardPiso3.setOnClickListener(v -> abrirActividad(Piso3Activity.class));
        cardExterior.setOnClickListener(v -> abrirActividad(ExteriorActivity.class));
    }

    /**
     * 🔹 Método auxiliar para abrir una actividad fácilmente.
     */
    private void abrirActividad(Class<?> claseDestino) {
        Intent intent = new Intent(MainActivity.this, claseDestino);
        startActivity(intent);
    }

    /**
     * 🔹 Muestra un cuadro de diálogo con la información de la app.
     */
    private void mostrarInformacionApp() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("💡 Información de Smart Casa")
                .setMessage("Versión: 1.0\n\n" +
                        "Desarrollador: Luis Fernando Jirón Isaula\n" +
                        "Materia: Programación de Dispositivos Móviles\n" +
                        "Universidad José Cecilio del Valle (UJCV)\n" +
                        "Año: 2025")
                .setPositiveButton("Aceptar", null)
                .setIcon(android.R.drawable.ic_dialog_info)
                .create()
                .show();
    }
}