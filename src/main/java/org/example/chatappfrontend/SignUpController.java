package org.example.chatappfrontend;

import javafx.application.Application;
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
import javafx.stage.Stage;
import org.example.chatappfrontend.utils.ApiCallback;
import org.example.chatappfrontend.utils.MakeApiCall;
import org.example.chatappfrontend.utils.Utils;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

public class SignUpController implements Initializable {
    @FXML
    Button toSignInBtn;
    @FXML
    TextField txtUsernameSignUp;
    @FXML
    TextField txtEmailSignUp;
    @FXML
    TextField txtPassSignUp;
    @FXML
    Button btnSignUp;



    private Stage stage;
    private Scene scene;
    private Parent root;
    public void switchToSignInScreen(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("/org/example/chatappfrontend/sign-in-screen.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();

    }

public void signUp(ActionEvent event)
{
    String username = txtUsernameSignUp.getText();
    String email = txtEmailSignUp.getText();
    String password = txtPassSignUp.getText();

    if(Objects.equals(username, "") || Objects.equals(email, "") || Objects.equals(password, ""))
    {
        Utils.showAlert("Error", "Missing Values", "All fields are required...");
        return;
    }

    String url = "http://localhost:8080/auth/sign-up";
    String payload = Utils.createJson(
            "username",username,
            "email", email,
            "password", password
    );
    MakeApiCall.post(url, payload, new ApiCallback() {
        @Override
        public void onSuccess(String response) {
            String token = Utils.extractJsonString(response, "token");
            String message = Utils.extractJsonString(response, "message");
            int id = Utils.extractJsonInt(response, "id");
            if(token == null || token.isEmpty())
            {
                Utils.showAlert("Error", "SignUp Failed", "Token not Found in response!");
                return;
            }

            Platform.runLater(()->{
                Stage current = (Stage) txtEmailSignUp.getScene().getWindow();
                try {
                    Parent root = FXMLLoader.load(getClass().getResource("sign-in-screen.fxml"));
                    Scene scene = new Scene(root);
                    current.setScene(scene);
                    current.show();
                } catch (IOException e) {
                    System.err.println(e.getMessage());
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }

            });
        }

        @Override
        public void onFailure(Throwable throwable) {
            System.err.println(throwable.getMessage());
            throwable.printStackTrace();
            throw new RuntimeException(throwable);
        }
    });
    System.out.println(payload);
}


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Utils.applyCursorPointerOnButton(toSignInBtn);
    }
}
