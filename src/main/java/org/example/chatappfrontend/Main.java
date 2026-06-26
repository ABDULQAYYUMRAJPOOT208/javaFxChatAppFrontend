package org.example.chatappfrontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static  void main(String[] argvs)
    {
        Application.launch(argvs);
    }
    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("sign-in-screen.fxml"));
        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Chat App");
        primaryStage.setWidth(1000.0);
        primaryStage.setHeight(650.0);
        primaryStage.setResizable(false);
        primaryStage.show();
    }
}