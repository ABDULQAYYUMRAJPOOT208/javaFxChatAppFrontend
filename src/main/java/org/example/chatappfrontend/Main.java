package org.example.chatappfrontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

public class Main extends Application {

    public static final String addr = "localhost";
    public static final int port = 8081;
    public static Socket socket;
    public static  void main(String[] argvs)
    {
        try{

            socket = new Socket(addr,port);
            System.out.println("Connected to server");

//            new Thread(new IncommingRea)
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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

    public static class IncommingReader implements Runnable{
        private BufferedReader in;
        public IncommingReader(Socket socket)
        {
            try {
                this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            }catch (IOException ioException)
            {
ioException.printStackTrace();
            }
        }
        @Override
        public void run() {
            String serverMessage;
            try {
                while ((serverMessage = in.readLine()) != null)
                {
                    System.out.println(serverMessage);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

}