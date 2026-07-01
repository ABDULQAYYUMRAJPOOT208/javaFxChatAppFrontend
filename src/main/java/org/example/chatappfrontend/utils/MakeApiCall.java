package org.example.chatappfrontend.utils;

import javafx.concurrent.Task;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MakeApiCall {
    public static  void post(String url, String body, ApiCallback apiCallback)
    {
        post(url,body,apiCallback,null);
    }
    public static void post(String url, ApiCallback apiCallback)
    {
        post(url,null,apiCallback,null);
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
                .header("Authorization" , "Bearer " + token)
                .POST(body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))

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

    public static void get(String url, String token , ApiCallback apiCallback) throws Exception
    {
        if(token.trim().isEmpty())
        {
            throw new Exception("Auth Token is required");
        }
        Task<String> task = new Task<String>() {
            @Override
            protected String call() throws Exception {
                HttpClient httpClient = HttpClient.newHttpClient();
                HttpRequest httpRequest = HttpRequest
                        .newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type","application/json")
                        .header("Authorization","Bearer " + token)
                        .GET().build();

                HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                if(response.statusCode() >= 400)
                {
                    throw new Exception("Http Error: " + response.statusCode() + " - " + response.body());
                }
                return response.body();

            }

        };

        executeTask(apiCallback, task);
    }

    private static void executeTask(ApiCallback apiCallback, Task<String> task) {
        task.setOnSucceeded(event -> {
            if(apiCallback != null)
                apiCallback.onSuccess(task.getValue());
        });
        task.setOnFailed(event -> {
            if(apiCallback != null)
            {
                apiCallback.onFailure(task.getException());
            }
        });
        Thread backgroundThread = new Thread(task);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    public static void delete(String url, String token, ApiCallback apiCallback) throws Exception {
        delete(url, token, null, apiCallback);
    }

    public static void delete(String url, String token, String body, ApiCallback apiCallback) throws Exception {
        if (token == null || token.trim().isEmpty()) {
            throw new Exception("Auth Token is required");
        }

        Task<String> task = new Task<String>() {
            @Override
            protected String call() throws Exception {
                HttpClient httpClient = HttpClient.newHttpClient();

                // 1. Determine body publisher (handle null bodies safely)
                HttpRequest.BodyPublisher bodyPublisher = (body == null)
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body);

                // 2. Build request using .method() instead of .DELETE()
                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", "Bearer " + token)
                        .header("Content-Type", "application/json")
                        .method("DELETE", bodyPublisher) // Required to pass a body in Java 11+ HttpClient
                        .build();

                HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() >= 400) {
                    throw new Exception("Http Error: " + response.statusCode() + " - " + response.body());
                }
                return response.body();
            }
        };
        executeTask(apiCallback, task);
    }
}
