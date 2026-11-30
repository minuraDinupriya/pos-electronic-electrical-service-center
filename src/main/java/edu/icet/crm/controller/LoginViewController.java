package edu.icet.crm.controller;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXPasswordField;
import com.jfoenix.controls.JFXTextField;
import edu.icet.crm.bo.BoFactory;
import edu.icet.crm.bo.BoType;
import edu.icet.crm.bo.custom.LogInViewBo;
import edu.icet.crm.mail.SmtpMailSender;
import edu.icet.crm.security.PasswordHash;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Optional;

public class LoginViewController {

    private static final SecureRandom OTP_RANDOM = new SecureRandom();
    private final LogInViewBo logInViewBo = BoFactory.getInstance().getBo(BoType.LOGIN_VIEW_BO);
    private final SmtpMailSender mailSender = new SmtpMailSender();
    public AnchorPane pane;
    public JFXPasswordField txtPassword;

    @FXML
    private JFXButton btnSubmit;

    @FXML
    private JFXTextField txtEmail;


    @FXML
    public void btnSubmitOnAction(ActionEvent actionEvent) throws IOException {
        String role;
        try {
            role = logInViewBo.authenticate(txtEmail.getText(), txtPassword.getText());
        } catch (RuntimeException e) {
            showAlert("Login Unavailable", "Check the database connection and try again.");
            return;
        } finally {
            txtPassword.clear();
        }

        if ("employee".equals(role)) {
            loadEmployeeView();
        } else if ("admin".equals(role)) {
            loadAdminView();
        } else {
            showAlert("Login Failed", "Invalid username or password.");
        }
    }

    private void loadAdminView() throws IOException {
        Stage stage = (Stage) pane.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/OwnerView.fxml"));
        Parent root = loader.load();
        stage.setScene(new Scene(root));
    }

    private void loadEmployeeView() throws IOException {
        Stage stage = (Stage) pane.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/EmployeeView.fxml"));
        Parent root = loader.load();
        stage.setScene(new Scene(root));
    }

    @FXML
    public void forgottenPasswordBtnOnAction(ActionEvent actionEvent) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Forgot Password");
        dialog.setHeaderText("Enter your email address");
        dialog.setContentText("Email:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(this::processEmailForPasswordReset);
    }

    private void processEmailForPasswordReset(String email) {
        try {
            if (!logInViewBo.accountExists(email)) {
                showAlert("Email Not Found", "The provided email address is not registered.");
                return;
            }
        } catch (RuntimeException e) {
            showAlert("Password Reset Unavailable", "Check the database connection and try again.");
            return;
        }

        String generatedOTP = String.valueOf(100000 + OTP_RANDOM.nextInt(900000));
        if (!mailSender.send(email, "Password Reset OTP", "Your OTP for password reset is: " + generatedOTP)) {
            showAlert("Password Reset Unavailable", "The reset code could not be sent. Please try again later.");
            return;
        }
        if (showOTPVerificationDialog(generatedOTP)) {
            showPasswordResetDialog(email);
        }
    }

    private boolean showOTPVerificationDialog(String generatedOTP) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("OTP Verification");
        dialog.setHeaderText("Enter the OTP sent to your email");
        dialog.setContentText("OTP:");

        Optional<String> result = dialog.showAndWait();

        return result.map(enteredOTP -> enteredOTP.equals(generatedOTP)).orElse(false);
    }

    private void showPasswordResetDialog(String email) {
        JFXPasswordField newPasswordField = new JFXPasswordField();
        JFXPasswordField confirmPasswordField = new JFXPasswordField();

        newPasswordField.setPromptText("New Password");
        confirmPasswordField.setPromptText("Confirm Password");

        VBox content = new VBox(10); //10 pixel spacing
        content.getChildren().addAll(newPasswordField, confirmPasswordField);

        Alert passwordResetDialog = new Alert(Alert.AlertType.CONFIRMATION);
        passwordResetDialog.setTitle("Password Reset");
        passwordResetDialog.setHeaderText("Enter your new password (" + PasswordHash.MINIMUM_LENGTH + " characters minimum)");
        passwordResetDialog.getDialogPane().setContent(content);

        ButtonType confirmButton = new ButtonType("Reset Password", ButtonType.OK.getButtonData());
        passwordResetDialog.getButtonTypes().setAll(confirmButton, ButtonType.CANCEL);

        Stage stage = (Stage) passwordResetDialog.getDialogPane().getScene().getWindow();
        stage.setAlwaysOnTop(true);

        passwordResetDialog.showAndWait().ifPresent(buttonType -> {
            if (buttonType == confirmButton) {
                String newPassword = newPasswordField.getText();
                String confirmPassword = confirmPasswordField.getText();

                if (!newPassword.equals(confirmPassword)) {
                    showAlert("Password Reset Failed", "Passwords do not match. Please enter matching passwords.");
                } else if (newPassword.length() < PasswordHash.MINIMUM_LENGTH) {
                    showAlert("Password Reset Failed", "Use at least " + PasswordHash.MINIMUM_LENGTH + " characters.");
                } else {
                    applyPasswordReset(email, newPassword);
                }
            }
        });
    }


    private void applyPasswordReset(String email, String newPassword) {
        try {
            if (logInViewBo.updatePassword(email, newPassword)) {
                showAlert("Password Reset", "Password updated successfully.");
                return;
            }
        } catch (RuntimeException e) {
            showAlert("Password Reset Failed", "Check the database connection and try again.");
            return;
        }
        showAlert("Password Reset Failed", "Failed to update password. Please try again.");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }


}
