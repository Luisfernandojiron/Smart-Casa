package com.example.smartcasa;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.skydoves.colorpickerview.ColorPickerView;
import com.skydoves.colorpickerview.listeners.ColorListener;

public class CasaActivity extends AppCompatActivity {

    // Variables de estado para todos los dispositivos
    private boolean[] lightsOn = new boolean[4];
    private boolean[] socketsOn = new boolean[4];

    // Colores personalizados para cada bombillo
    private String[] lightColors = new String[] {
            "#FFFF00", // Amarillo por defecto - Planta Baja
            "#FFFF00", // Amarillo por defecto - Primer Piso
            "#FFFF00", // Amarillo por defecto - Segundo Piso
            "#FFFF00"  // Amarillo por defecto - Tercer Piso
    };

    // Estados globales
    private boolean allLightsOn = false;
    private boolean allSocketsOn = false;

    // Elementos UI - Botones globales
    private Button btnAllLights, btnAllSockets;

    // Elementos UI por piso
    private ImageView btnLightPB, btnSocketPB, btnLightP1, btnSocketP1, btnLightP2, btnSocketP2, btnLightP3, btnSocketP3;
    private TextView statusLightPB, statusSocketPB, statusLightP1, statusSocketP1, statusLightP2, statusSocketP2, statusLightP3, statusSocketP3;

    // TAG para logs
    private static final String TAG = "CasaActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_casa);

        Log.d(TAG, "onCreate: Iniciando actividad");

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        Log.d(TAG, "initializeViews: Inicializando vistas");

        btnAllLights = findViewById(R.id.btn_all_lights);
        btnAllSockets = findViewById(R.id.btn_all_sockets);

        btnLightPB = findViewById(R.id.btn_light_pb);
        btnSocketPB = findViewById(R.id.btn_socket_pb);
        statusLightPB = findViewById(R.id.status_light_pb);
        statusSocketPB = findViewById(R.id.status_socket_pb);

        btnLightP1 = findViewById(R.id.btn_light_p1);
        btnSocketP1 = findViewById(R.id.btn_socket_p1);
        statusLightP1 = findViewById(R.id.status_light_p1);
        statusSocketP1 = findViewById(R.id.status_socket_p1);

        btnLightP2 = findViewById(R.id.btn_light_p2);
        btnSocketP2 = findViewById(R.id.btn_socket_p2);
        statusLightP2 = findViewById(R.id.status_light_p2);
        statusSocketP2 = findViewById(R.id.status_socket_p2);

        btnLightP3 = findViewById(R.id.btn_light_p3);
        btnSocketP3 = findViewById(R.id.btn_socket_p3);
        statusLightP3 = findViewById(R.id.status_light_p3);
        statusSocketP3 = findViewById(R.id.status_socket_p3);
    }

    private void setupClickListeners() {
        btnAllLights.setOnClickListener(v -> toggleAllLights());
        btnAllSockets.setOnClickListener(v -> toggleAllSockets());

        // Planta Baja
        btnLightPB.setOnClickListener(v -> toggleLight(0, btnLightPB, statusLightPB));
        btnSocketPB.setOnClickListener(v -> toggleSocket(0, btnSocketPB, statusSocketPB));
        btnLightPB.setOnLongClickListener(v -> { mostrarControlColor(0); return true; });

        // Primer Piso
        btnLightP1.setOnClickListener(v -> toggleLight(1, btnLightP1, statusLightP1));
        btnSocketP1.setOnClickListener(v -> toggleSocket(1, btnSocketP1, statusSocketP1));
        btnLightP1.setOnLongClickListener(v -> { mostrarControlColor(1); return true; });

        // Segundo Piso
        btnLightP2.setOnClickListener(v -> toggleLight(2, btnLightP2, statusLightP2));
        btnSocketP2.setOnClickListener(v -> toggleSocket(2, btnSocketP2, statusSocketP2));
        btnLightP2.setOnLongClickListener(v -> { mostrarControlColor(2); return true; });

        // Tercer Piso
        btnLightP3.setOnClickListener(v -> toggleLight(3, btnLightP3, statusLightP3));
        btnSocketP3.setOnClickListener(v -> toggleSocket(3, btnSocketP3, statusSocketP3));
        btnLightP3.setOnLongClickListener(v -> { mostrarControlColor(3); return true; });
    }

    // 🔹 Encender o apagar una luz individual CON ICONOS DE BOMBILLO
    private void toggleLight(int piso, ImageView btn, TextView status) {
        lightsOn[piso] = !lightsOn[piso];
        if (lightsOn[piso]) {
            // Bombillo ENCENDIDO - Usamos el icono encendido y aplicamos color
            btn.setImageResource(R.drawable.ic_bombillo_on);
            aplicarColorBombillo(btn, lightColors[piso], true);
            status.setText("Encendido");
            status.setTextColor(getResources().getColor(R.color.green));
        } else {
            // Bombillo APAGADO - Usamos el icono apagado sin color
            btn.setImageResource(R.drawable.ic_bombillo_off);
            btn.clearColorFilter(); // Removemos cualquier filtro de color
            status.setText("Apagado");
            status.setTextColor(getResources().getColor(R.color.red));
        }
    }

    // 🔹 Encender o apagar un enchufe individual
    private void toggleSocket(int piso, ImageView btn, TextView status) {
        socketsOn[piso] = !socketsOn[piso];
        if (socketsOn[piso]) {
            // Enchufe CONECTADO
            btn.setImageResource(R.drawable.ic_enchufe_on);
            btn.setColorFilter(getResources().getColor(R.color.green), PorterDuff.Mode.SRC_IN);
            status.setText("Conectado");
            status.setTextColor(getResources().getColor(R.color.green));
        } else {
            // Enchufe DESCONECTADO
            btn.setImageResource(R.drawable.ic_enchufe_off);
            btn.clearColorFilter();
            status.setText("Desconectado");
            status.setTextColor(getResources().getColor(R.color.red));
        }
    }

    // 🔹 Aplicar color a un bombillo manteniendo la transparencia del SVG
    private void aplicarColorBombillo(ImageView bombillo, String colorHex, boolean encendido) {
        if (encendido && colorHex != null) {
            try {
                int color = Color.parseColor(colorHex);
                bombillo.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            } catch (Exception e) {
                // Color por defecto si hay error
                bombillo.setColorFilter(Color.YELLOW, PorterDuff.Mode.SRC_IN);
            }
        } else {
            bombillo.clearColorFilter();
        }
    }

    // 🔹 Actualizar el color de un bombillo específico
    private void actualizarColorBombillo(int piso, String nuevoColor) {
        lightColors[piso] = nuevoColor;

        // Si el bombillo está encendido, actualizamos el color visualmente
        if (lightsOn[piso]) {
            ImageView bombillo = obtenerBombilloPorPiso(piso);
            if (bombillo != null) {
                aplicarColorBombillo(bombillo, nuevoColor, true);
            }
        }
    }

    // 🔹 Obtener el ImageView del bombillo según el piso
    private ImageView obtenerBombilloPorPiso(int piso) {
        switch (piso) {
            case 0: return btnLightPB;
            case 1: return btnLightP1;
            case 2: return btnLightP2;
            case 3: return btnLightP3;
            default: return null;
        }
    }

    // ✅ Enciende o apaga todas las luces
    private void toggleAllLights() {
        allLightsOn = !allLightsOn;

        for (int i = 0; i < lightsOn.length; i++) {
            lightsOn[i] = allLightsOn;
        }

        // Actualiza cada luz visualmente
        toggleLight(0, btnLightPB, statusLightPB);
        toggleLight(1, btnLightP1, statusLightP1);
        toggleLight(2, btnLightP2, statusLightP2);
        toggleLight(3, btnLightP3, statusLightP3);
    }

    // ✅ Enciende o apaga todos los enchufes
    private void toggleAllSockets() {
        allSocketsOn = !allSocketsOn;

        for (int i = 0; i < socketsOn.length; i++) {
            socketsOn[i] = allSocketsOn;
        }

        // Actualiza cada enchufe visualmente
        toggleSocket(0, btnSocketPB, statusSocketPB);
        toggleSocket(1, btnSocketP1, statusSocketP1);
        toggleSocket(2, btnSocketP2, statusSocketP2);
        toggleSocket(3, btnSocketP3, statusSocketP3);
    }

    // 🔹 Control de color COMPLETO con círculo cromático y intensidad
    private void mostrarControlColor(final int piso) {
        // Crear el diálogo personalizado
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_intensidad_color, null);
        builder.setView(dialogView);

        // Obtener las vistas del layout
        ColorPickerView colorPickerView = dialogView.findViewById(R.id.colorPickerView);
        SeekBar seekBarIntensidad = dialogView.findViewById(R.id.seekbar_intensidad);
        TextView txtIntensidad = dialogView.findViewById(R.id.txt_intensidad_valor);
        Button btnAceptar = dialogView.findViewById(R.id.btnAceptar);
        Button btnCancelar = dialogView.findViewById(R.id.btnCancelar);

        // Variable para almacenar el color seleccionado
        final String[] colorSeleccionado = {lightColors[piso]};

        // 🔹 CONFIGURAR COLOR PICKER (Círculo Cromático)
        colorPickerView.setColorListener(new ColorListener() {
            @Override
            public void onColorSelected(int color, boolean fromUser) {
                if (fromUser) {
                    // Convertir color int a hexadecimal
                    String hexColor = String.format("#%06X", (0xFFFFFF & color));
                    colorSeleccionado[0] = hexColor;

                    // Aplicar el color inmediatamente al bombillo
                    actualizarColorBombillo(piso, hexColor);

                    Log.d(TAG, "Color seleccionado: " + hexColor);
                }
            }
        });

        // Configurar color inicial del picker basado en el color actual (CON TRY-CATCH)
        try {
            int colorInicial = Color.parseColor(lightColors[piso]);
            try {
                colorPickerView.selectByHsvColor(colorInicial);
            } catch (IllegalAccessException e) {
                Log.e(TAG, "Error al seleccionar color inicial: " + e.getMessage());
                // Si falla, usar un método alternativo
                colorPickerView.setPureColor(colorInicial);
            }
        } catch (Exception e) {
            // Si el color actual es inválido, usar amarillo por defecto
            try {
                colorPickerView.selectByHsvColor(Color.YELLOW);
            } catch (IllegalAccessException ex) {
                Log.e(TAG, "Error al seleccionar color por defecto: " + ex.getMessage());
                colorPickerView.setPureColor(Color.YELLOW);
            }
        }

        // 🔹 CONFIGURAR BARRA DE INTENSIDAD
        seekBarIntensidad.setProgress(100); // Intensidad máxima por defecto
        txtIntensidad.setText("100%");

        seekBarIntensidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    txtIntensidad.setText(progress + "%");

                    // Ajustar brillo del color actual basado en la intensidad
                    String colorConIntensidad = ajustarBrilloColor(colorSeleccionado[0], progress);
                    actualizarColorBombillo(piso, colorConIntensidad);

                    Log.d(TAG, "Intensidad ajustada: " + progress + "%");
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Crear el diálogo
        AlertDialog dialog = builder.create();

        // Configurar botones
        btnAceptar.setOnClickListener(v -> {
            // El color ya está aplicado en tiempo real, solo confirmar
            Toast.makeText(this, "Color aplicado al bombillo " + (piso + 1), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnCancelar.setOnClickListener(v -> {
            // Restaurar color original al cancelar
            actualizarColorBombillo(piso, "#FFFF00"); // Amarillo por defecto
            dialog.dismiss();
        });

        // Mostrar el diálogo
        dialog.show();
    }

    // 🔹 Ajustar el brillo de un color basado en la intensidad
    private String ajustarBrilloColor(String colorHex, int intensidad) {
        try {
            // Convertir porcentaje de intensidad a factor de brillo (0.1 a 1.0)
            float factorBrillo = 0.1f + (intensidad / 100.0f * 0.9f);

            int color = Color.parseColor(colorHex);
            float[] hsv = new float[3];
            Color.colorToHSV(color, hsv);

            // Ajustar el valor (brillo) en HSV
            hsv[2] = factorBrillo;

            return hsvToHex(hsv[0], hsv[1], hsv[2]);
        } catch (Exception e) {
            return colorHex; // Si hay error, devolver color original
        }
    }

    // 🔹 Convertir valores HSV a hexadecimal
    private String hsvToHex(float hue, float saturation, float value) {
        int color = Color.HSVToColor(new float[]{hue, saturation, value});
        return String.format("#%06X", (0xFFFFFF & color));
    }
}