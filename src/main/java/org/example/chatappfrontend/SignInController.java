package org.example.chatappfrontend;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import org.example.chatappfrontend.utils.ApiCallback;
import org.example.chatappfrontend.utils.MakeApiCall;
import org.example.chatappfrontend.utils.Utils;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static org.example.chatappfrontend.utils.Utils.extractJsonInt;
import static org.example.chatappfrontend.utils.Utils.extractJsonString;

public class SignInController implements Initializable {
    @FXML
    Button toSignUpBtn;
    @FXML
    TextField emailTxt;
    @FXML
    TextField passwordTxt;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void switchToSignUpScreen(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("/org/example/chatappfrontend/sign-up-screen.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void cursorPointer(MouseEvent event) {
        toSignUpBtn.setCursor(javafx.scene.Cursor.HAND);
    }

    public void signIn(ActionEvent event) {
        String email = emailTxt.getText();
        String password = passwordTxt.getText();

        if (email.isEmpty() || password.isEmpty()) {
            Utils.showAlert("Error", "Missing Values", "Email and Password are required...");
            return;
        } else {
            String url = "http://localhost:8080/auth/sign-in";
            String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";

            MakeApiCall.post(url, body, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    try {
                        System.out.println("Raw Response: " + response);

                        // 1. Parse JSON fields manually
                        String token   = extractJsonString(response, "token");
                        String message = extractJsonString(response, "message");
                        int    id      = extractJsonInt(response, "id");

                        // 2. Validate Token Presence
                        if (token == null || token.isEmpty()) {
                            Platform.runLater(() ->
                                    Utils.showAlert("Error", "Authentication Failed", "User not Found")
                            );
                            return;
                        }

                        // 3. Keep the token for your application context if needed
                        // org.example.chatappfrontend.utils.UserSession.startSession(id, token);

                        // 4. Safely transition scenes on the UI thread
                        Platform.runLater(() -> {
                            try {
                                // Extract current active window stage from a UI node
                                Stage currentStage = (Stage) emailTxt.getScene().getWindow();

                                // FIX: Instantiate the loader explicitly to get the controller
                                FXMLLoader loader = new FXMLLoader(getClass().getResource("main-window.fxml"));
                                Parent mainRoot = loader.load();

                                // FIX: Extract the controller directly from the loader
                                MainWindowController mainWindowController = loader.getController();

                                // PASS DATA: Pass the parsed values to your controller
                                mainWindowController.initData(id, token, message);

                                Scene mainScene = new Scene(mainRoot);
                                currentStage.setScene(mainScene);
                                currentStage.centerOnScreen();
                                currentStage.show();
                            } catch (IOException e) {
                                e.printStackTrace();
                                Utils.showAlert("Navigation Error", "Failed", "Could not load main window layout.");
                            }
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() ->
                                Utils.showAlert("Parsing Error", "Data Failure", "Failed to digest server message.")
                        );
                    }
                }

                @Override
                public void onFailure(Throwable throwable) {
                    Platform.runLater(() ->
                            Utils.showAlert("Connection Error", "Server Unreachable", throwable.getMessage())
                    );
                }
            });
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Utils.applyCursorPointerOnButton(toSignUpBtn);
    }


}   