package org.example.chatappfrontend.utils;

import javafx.concurrent.Task;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MakeApiCall {
    public static  void post(String url, String body, ApiCallback apiCallback)
    {
        post(url,body,apiCallback,null);
    }
    public static void post(String url,String body,ApiCallback apiCallback, String token)
    {
        Task<String> postTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                HttpClient httpClient = HttpClient.newHttpClient();

        HttpRequest httpRequest = HttpRequest
                .newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
                HttpResponse<String> response =
                        httpClient.send(httpRequest,HttpResponse.BodyHandlers.ofString());
                return response.body();
            }



        };
        postTask.setOnSucceeded(event -> {
            String jsonResponse = postTask.getValue();
            if(apiCallback != null)
            {
                apiCallback.onSuccess(postTask.getValue());
            }
            System.out.println("Response received: " + jsonResponse);
        });

        postTask.setOnFailed(event -> {
            Throwable error = postTask.getException();
            if(apiCallback != null)
            {
                apiCallback.onFailure(error);
            }
            System.err.println("Request Failed: " + error.getMessage());

        });

        Thread thread = new Thread(postTask);
        thread.setDaemon(true);
        thread
                .start();
    }
}
