package com.example._core;
import javafx.scene.paint.Color;

public class ColorUtil {
    
    public static String toHex(Color color){
        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));

    }

    public static String softBackground(String hex){
        Color color = Color.web(hex);
        return "rgba(" + Math.round(color.getRed()*255) + ","
        + Math.round(color.getGreen()*255) + ","
        + Math.round(color.getBlue() * 255) + ", 0.18)";
    }

     public static String darkText(String hex) {
        return toHex(Color.web(hex).deriveColor(0, 1, 0.65, 1));
    }

    public static String tintStyle(String hex) {
        return "-fx-background-color: " + softBackground(hex) + "; -fx-text-fill: " + darkText(hex) + ";";
    }
}
