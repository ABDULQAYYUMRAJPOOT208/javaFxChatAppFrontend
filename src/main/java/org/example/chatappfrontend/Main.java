package org.example.chatappfrontend;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static final String addr = "localhost";
    public static final int port = 8081;
    public static Socket socket;
    private static PrintWriter socketWriter;
    private static MainWindowController activeChatController;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] argvs) {
        connectSocket();
        Application.launch(argvs);
    }

    public static void connectSocket() {
        if (socket != null && socket.isConnected() && !socket.isClosed()) {
            return;
        }
        try {
            socket = new Socket(addr, port);
            socketWriter = new PrintWriter(socket.getOutputStream(), true);
            Thread readerThread = new Thread(new IncomingReader(socket));
            readerThread.setDaemon(true);
            readerThread.start();
            System.out.println("Connected to server");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void registerChatController(MainWindowController controller) {
        activeChatController = controller;
    }

    public static void sendSocketMessage(String payload) {
        if (socketWriter == null) {
            connectSocket();
        }
        if (socketWriter != null) {
            socketWriter.println(payload);
        }
    }

    public static void sendAuthMessage(int userId) {
        sendSocketMessage("{\"type\":\"auth\",\"userId\":" + userId + "}");
    }

    public static void notifyIncomingMessage(String payload) {
        if (activeChatController != null) {
            Platform.runLater(() -> activeChatController.handleIncomingSocketMessage(payload));
        }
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

    public static class IncomingReader implements Runnable {
        private final BufferedReader in;

        public IncomingReader(Socket socket) {
            try {
                this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            } catch (IOException ioException) {
                throw new RuntimeException(ioException);
            }
        }

        @Override
        public void run() {
            String serverMessage;
            try {
                while ((serverMessage = in.readLine()) != null) {
                    System.out.println("Socket message: " + serverMessage);
                    Main.notifyIncomingMessage(serverMessage);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

}