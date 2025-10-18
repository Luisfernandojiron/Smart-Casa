// ColorUtils.java
package com.example.smartcasa;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.widget.ImageView;

public class ColorUtils {

    /**
     * 🔹 Aplica color a un bombillo manteniendo la transparencia del SVG
     */
    public static void aplicarColorBombillo(ImageView bombillo, String colorHex, boolean encendido) {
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

    /**
     * 🔹 Convierte valores HSV a hexadecimal
     */
    public static String hsvToHex(float hue, float saturation, float value) {
        int color = Color.HSVToColor(new float[]{hue, saturation, value});
        return String.format("#%06X", (0xFFFFFF & color));
    }
}