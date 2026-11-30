package edu.icet.crm.controller;


import com.jfoenix.controls.JFXTextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.security.SecureRandom;

public class OTPVerificationController {
    private static final SecureRandom OTP_RANDOM = new SecureRandom();

    @FXML
    private JFXTextField txtOTP;

    private String email;
    private String generatedOTP;

    public void setEmail(String email) {
        this.email = email;
        this.generatedOTP = generateOTP();
    }

    @FXML
    void btnVerifyOTP(ActionEvent event) {

        String enteredOTP = txtOTP.getText();

        if (enteredOTP.equals(generatedOTP)) {
            showAlert("OTP Verification", "OTP verified successfully. You can now reset your password.");
        } else {
            showAlert("OTP Verification", "Invalid OTP. Please try again.");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    String generateOTP() {
        return String.valueOf(100000 + OTP_RANDOM.nextInt(900000));
    }
}
