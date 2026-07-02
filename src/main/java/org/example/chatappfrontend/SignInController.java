package org.example.chatappfrontend;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import org.example.chatappfrontend.utils.ApiCallback;
import org.example.chatappfrontend.utils.MakeApiCall;
import org.example.chatappfrontend.utils.Utils;
import static org.example.chatappfrontend.utils.Utils.extractJsonInt;
import static org.example.chatappfrontend.utils.Utils.extractJsonString;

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

                        String token   = extractJsonString(response, "token");
                        String message = extractJsonString(response, "message");
                        int    id      = extractJsonInt(response, "id");

                        if (token == null || token.isEmpty()) {
                            Platform.runLater(() ->
                                    Utils.showAlert("Error", "Authentication Failed", "User not Found")
                            );
                            return;
                        }

                        Platform.runLater(() -> {
                            try {
                                Stage currentStage = (Stage) emailTxt.getScene().getWindow();

                                FXMLLoader loader = new FXMLLoader(getClass().getResource("main-window.fxml"));
                                Parent mainRoot = loader.load();

                                MainWindowController mainWindowController = loader.getController();

                                Main.sendAuthMessage(id);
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