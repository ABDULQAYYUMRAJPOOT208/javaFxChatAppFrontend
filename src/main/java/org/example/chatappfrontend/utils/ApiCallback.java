package org.example.chatappfrontend.utils;

public interface ApiCallback {
    void onSuccess(String response);
    void onFailure(Throwable throwable);
}