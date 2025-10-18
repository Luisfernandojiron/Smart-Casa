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

public class ExteriorActivity extends AppCompatActivity {

    // Variables de estado
    private boolean lightOn = false;
    private boolean socketOn = false;
    private String lightColor = "#FFFF00"; // Color por defecto amarillo

    // Elementos UI
    private ImageView btnLight, btnSocket;
    private Button btnToggleLight, btnToggleSocket;
    private TextView statusLight, statusSocket;

    // TAG para logs
    private static final String TAG = "ExteriorActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exterior);

        Log.d(TAG, "onCreate: Iniciando actividad Exterior y Garaje");

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        btnLight = findViewById(R.id.btn_light_exterior);
        btnSocket = findViewById(R.id.btn_socket_exterior);
        btnToggleLight = findViewById(R.id.btn_toggle_light_exterior);
        btnToggleSocket = findViewById(R.id.btn_toggle_socket_exterior);
        statusLight = findViewById(R.id.status_light_exterior);
        statusSocket = findViewById(R.id.status_socket_exterior);
    }

    private void setupClickListeners() {
        // Listeners para la luz
        btnLight.setOnClickListener(v -> toggleLight());
        btnToggleLight.setOnClickListener(v -> toggleLight());
        btnLight.setOnLongClickListener(v -> { mostrarControlColor(); return true; });

        // Listeners para el enchufe
        btnSocket.setOnClickListener(v -> toggleSocket());
        btnToggleSocket.setOnClickListener(v -> toggleSocket());
    }

    // 🔹 Encender o apagar la luz exterior
    private void toggleLight() {
        lightOn = !lightOn;
        if (lightOn) {
            // Luz ENCENDIDA - Usamos el icono encendido y aplicamos color
            btnLight.setImageResource(R.drawable.ic_bombillo_on);
            aplicarColorBombillo(btnLight, lightColor, true);
            statusLight.setText("Encendido");
            statusLight.setTextColor(getResources().getColor(R.color.green));
        } else {
            // Luz APAGADA - Usamos el icono apagado sin color
            btnLight.setImageResource(R.drawable.ic_bombillo_off);
            btnLight.clearColorFilter();
            statusLight.setText("Apagado");
            statusLight.setTextColor(getResources().getColor(R.color.red));
        }
    }

    // 🔹 Conectar o desconectar el enchufe del garaje
    private void toggleSocket() {
        socketOn = !socketOn;
        if (socketOn) {
            // Enchufe CONECTADO
            btnSocket.setImageResource(R.drawable.ic_enchufe_on);
            btnSocket.setColorFilter(getResources().getColor(R.color.green), PorterDuff.Mode.SRC_IN);
            statusSocket.setText("Conectado");
            statusSocket.setTextColor(getResources().getColor(R.color.green));
        } else {
            // Enchufe DESCONECTADO
            btnSocket.setImageResource(R.drawable.ic_enchufe_off);
            btnSocket.clearColorFilter();
            statusSocket.setText("Desconectado");
            statusSocket.setTextColor(getResources().getColor(R.color.red));
        }
    }

    // 🔹 Aplicar color al bombillo manteniendo la transparencia del SVG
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

    // 🔹 Control de color COMPLETO con círculo cromático y intensidad
    private void mostrarControlColor() {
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
        final String[] colorSeleccionado = {lightColor};

        // 🔹 CONFIGURAR COLOR PICKER (Círculo Cromático)
        colorPickerView.setColorListener(new ColorListener() {
            @Override
            public void onColorSelected(int color, boolean fromUser) {
                if (fromUser) {
                    // Convertir color int a hexadecimal
                    String hexColor = String.format("#%06X", (0xFFFFFF & color));
                    colorSeleccionado[0] = hexColor;

                    // Aplicar el color inmediatamente al bombillo
                    actualizarColorBombillo(hexColor);

                    Log.d(TAG, "Color seleccionado: " + hexColor);
                }
            }
        });

        // Configurar color inicial del picker
        try {
            int colorInicial = Color.parseColor(lightColor);
            try {
                colorPickerView.selectByHsvColor(colorInicial);
            } catch (IllegalAccessException e) {
                Log.e(TAG, "Error al seleccionar color inicial: " + e.getMessage());
                colorPickerView.setPureColor(colorInicial);
            }
        } catch (Exception e) {
            try {
                colorPickerView.selectByHsvColor(Color.YELLOW);
            } catch (IllegalAccessException ex) {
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
                    actualizarColorBombillo(colorConIntensidad);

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
            // Guardar el color seleccionado
            lightColor = colorSeleccionado[0];
            Toast.makeText(this, "Color aplicado a la luz exterior", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnCancelar.setOnClickListener(v -> {
            // Restaurar color original al cancelar
            actualizarColorBombillo(lightColor);
            dialog.dismiss();
        });

        // Mostrar el diálogo
        dialog.show();
    }

    // 🔹 Actualizar el color del bombillo
    private void actualizarColorBombillo(String nuevoColor) {
        // Si la luz está encendida, actualizamos el color visualmente
        if (lightOn) {
            aplicarColorBombillo(btnLight, nuevoColor, true);
        }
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