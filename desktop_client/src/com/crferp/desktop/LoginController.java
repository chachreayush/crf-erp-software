package com.crferp.desktop;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            return;
        }

        try {
            URL url = new URL("http://localhost:8080/api/auth/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = String.format(
                    "{\"username\":\"%s\",\"password\":\"%s\"}",
                    username.replace("\"", "\\\""),
                    password.replace("\"", "\\\"")
            );

            try (DataOutputStream os = new DataOutputStream(conn.getOutputStream())) {
                os.writeBytes(json);
                os.flush();
            }

            int status = conn.getResponseCode();
            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            status >= 200 && status < 300 ?
                                    conn.getInputStream() : conn.getErrorStream()
                    ))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            // Very simple check for now: look for "success\":true
            if (response.toString().contains("\"success\":true")) {
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Login successful");
                // TODO: open main dashboard window here
            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Invalid username or password");
            }

            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Cannot reach server");
        }
    }
}
