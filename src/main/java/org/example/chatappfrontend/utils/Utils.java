package org.example.chatappfrontend.utils;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {
    private static final ObjectMapper mapper = new ObjectMapper();

    private Utils()
    {}
    public static  void applyCursorPointerOnButton(Button button)
    {
        button.setCursor(Cursor.HAND);
    }
    public static void showAlert(String title , String header,String message)
    {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
    public static String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"((?:[^\\\\\"]|\\\\.)*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    public static int extractJsonInt(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    public static String PoGoToJsonStr(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }


    public static String createJson(Object... keyValues) {

        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Arguments must be in key-value pairs (even count)");
        }

        try {
            ObjectNode jsonNode = mapper.createObjectNode();
            for (int i = 0; i < keyValues.length; i += 2) {
                String key = String.valueOf(keyValues[i]);
                Object value = keyValues[i + 1];

                // Add value dynamically based on its data type
                if (value instanceof Number) {
                    jsonNode.put(key, (Double) ((Number) value).doubleValue());
                } else if (value instanceof Boolean) {
                    jsonNode.put(key, (Boolean) value);
                } else {
                    jsonNode.put(key, value != null ? value.toString() : null);
                }
            }
            return mapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }
}
