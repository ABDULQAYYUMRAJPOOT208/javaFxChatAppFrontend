module org.example.chatappfrontend {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;
    requires java.net.http;
    requires jdk.jsobject;
    requires com.fasterxml.jackson.databind;

    opens org.example.chatappfrontend to javafx.fxml;
    exports org.example.chatappfrontend;
    exports org.example.chatappfrontend.dto;
}