package org.example.chatappfrontend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.chatappfrontend.dto.RequestDto;
import org.example.chatappfrontend.utils.ApiCallback;
import org.example.chatappfrontend.utils.MakeApiCall;
import org.example.chatappfrontend.utils.Utils;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FriendRequestsController implements Initializable {

    // ── FXML Nodes ──────────────────────────────────────────────────────────
    @FXML
    private ImageView myAvatarView;
    @FXML
    private TextField searchField;
    @FXML
    private Button receivedTab;
    @FXML
    private Button sentTab;
    @FXML
    private ListView<FriendRequest> friendListView;

    @FXML
    private Label rightPanelTitle;
    @FXML
    private TextField addFriendField;
    @FXML
    private Button sendRequestBtn;
    @FXML
    private Label addFriendStatusLabel;
    @FXML
    private VBox incomingDetailBox;
    @FXML
    private VBox sentDetailBox;
    /** Results container for the user search (injected from FXML) */
    @FXML
    private VBox userSearchResults;

    private String token;

    // ── Debounce state ──────────────────────────────────────────────────────
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Timer debounceTimer;
    private static final long DEBOUNCE_MS = 500;

    public void initData(String token) {
        this.token = token;
        loadMockData();
    }

    // ── Data Models ─────────────────────────────────────────────────────────
    public static class FriendRequest {
        public final int id;
        public final String name;
        public final String email;
        public final String avatarColor; // fallback colour for initials avatar
        public final boolean incoming; // true = received, false = sent

        public FriendRequest(int id, String name, String email,
                String avatarColor, boolean incoming) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.avatarColor = avatarColor;
            this.incoming = incoming;
        }

        /** Initials for the avatar bubble */
        public String initials() {
            if (name == null || name.isBlank())
                return "?";
            String[] parts = name.trim().split("\\s+");
            return parts.length >= 2
                    ? String.valueOf(parts[0].charAt(0)).toUpperCase()
                            + String.valueOf(parts[1].charAt(0)).toUpperCase()
                    : String.valueOf(parts[0].charAt(0)).toUpperCase();
        }
    }

    private final ObservableList<FriendRequest> allRequests = FXCollections.observableArrayList();
    private boolean showingReceived = true;

    // ── Lifecycle ────────────────────────────────────────────────────────────
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupAvatar();
        setupListView();
        // loadMockData(); // replace with real API call when ready
        showReceived();

        // Live filter for the received/sent list in the middle panel
        searchField.textProperty().addListener((obs, old, now) -> applyFilter(now));

        // Debounced user search in the right panel
        addFriendField.textProperty().addListener((obs, old, now) -> {
            if (debounceTimer != null)
                debounceTimer.cancel();
            if (now == null || now.isBlank()) {
                Platform.runLater(() -> userSearchResults.getChildren().clear());
                return;
            }
            debounceTimer = new Timer(true);
            debounceTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    searchUsers(now.trim());
                }
            }, DEBOUNCE_MS);
        });
    }

    // ── Avatar ───────────────────────────────────────────────────────────────
    private void setupAvatar() {
        try {
            Image img = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(
                            "/org/example/chatappfrontend/images/my_profile_avatar.png")));
            myAvatarView.setImage(img);
            myAvatarView.setClip(new Circle(20, 20, 20));
        } catch (Exception e) {
            System.err.println("Avatar load failed: " + e.getMessage());
        }
    }

    // ── ListView cell factory ────────────────────────────────────────────────
    private void setupListView() {
        friendListView.setCellFactory(lv -> new FriendRequestCell());
    }

    // ── Mock / seed data (swap out for real HTTP call) ───────────────────────
    private void loadMockData() {
        try {
            String url = "http://localhost:8080/request/all";
            MakeApiCall.get(url, token, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    Platform.runLater(() -> {
                        try {
                            List<RequestDto> requestDtos = objectMapper.readValue(
                                    response, new TypeReference<List<RequestDto>>() {
                                    });
                            allRequests.clear(); // Clear existing mock data
                            for (RequestDto dto : requestDtos) {
                                // Map RequestDto to FriendRequest
                                // Using a default avatar color as it's not in RequestDto
                                String avatarColor = "#CCCCCC"; // You might want to generate this dynamically
                                allRequests.add(new FriendRequest(
                                        dto.getId(),
                                        Objects.requireNonNullElse(dto.getUsername(), ""), // Handle null username
                                        Objects.requireNonNullElse(dto.getEmail(), ""), // Handle null email
                                        avatarColor,
                                        dto.isIncoming()));
                            }
                            applyFilter(searchField.getText()); // Refresh the view
                            refreshDetailPanels(); // Refresh detail panels
                        } catch (Exception e) {
                            System.err.println("Error parsing friend requests: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });
                }

                @Override
                public void onFailure(Throwable throwable) {
                    System.err.println("Request failed: " + throwable.getMessage());
                    throwable.printStackTrace();
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Remove the hardcoded mock data as it will now come from the API
        // allRequests.addAll(
        // new FriendRequest(1, "Sarah Johnson", "sarah@example.com", "#7c4dff", true),
        // new FriendRequest(2, "Marcus Lee", "marcus@example.com", "#00b0ff", true),
        // new FriendRequest(3, "Priya Sharma", "priya@example.com", "#ff6d00", true),
        // new FriendRequest(4, "Carlos Mendez", "carlos@example.com", "#00e676",
        // false),
        // new FriendRequest(5, "Aisha Patel", "aisha@example.com", "#e040fb", false)
        // );
    }

    // ── Tab switching ────────────────────────────────────────────────────────
    @FXML
    public void showReceived() {
        showingReceived = true;
        setActiveTab(receivedTab, sentTab);
        rightPanelTitle.setText("Incoming Requests");
        applyFilter(searchField.getText());
        refreshDetailPanels();
    }

    @FXML
    public void showSent() {
        showingReceived = false;
        setActiveTab(sentTab, receivedTab);
        rightPanelTitle.setText("Sent Requests");
        applyFilter(searchField.getText());
        refreshDetailPanels();
    }

    private void setActiveTab(Button active, Button inactive) {
        active.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #121212;");
        inactive.setStyle("");
    }

    private void applyFilter(String query) {
        ObservableList<FriendRequest> filtered = FXCollections.observableArrayList();
        for (FriendRequest r : allRequests) {
            if (r.incoming != showingReceived)
                continue;
            if (query == null || query.isBlank()
                    || r.name.toLowerCase().contains(query.toLowerCase())
                    || r.email.toLowerCase().contains(query.toLowerCase())) {
                filtered.add(r);
            }
        }
        friendListView.setItems(filtered);
    }

    // ── Right-panel detail cards ─────────────────────────────────────────────
    private void refreshDetailPanels() {
        incomingDetailBox.getChildren().clear();
        sentDetailBox.getChildren().clear();

        for (FriendRequest r : allRequests) {
            if (r.incoming) {
                incomingDetailBox.getChildren().add(buildIncomingCard(r));
            } else {
                sentDetailBox.getChildren().add(buildSentCard(r));
            }
        }

        incomingDetailBox.setVisible(showingReceived);
        incomingDetailBox.setManaged(showingReceived);
        sentDetailBox.setVisible(!showingReceived);
        sentDetailBox.setManaged(!showingReceived);
    }

    /** Card shown in the right panel for a received request */
    private HBox buildIncomingCard(FriendRequest r) {
        HBox card = new HBox(12);
        card.getStyleClass().add("fr-row-card");

        Label avatar = buildAvatarLabel(r);

        VBox info = new VBox(3);
        info.getStyleClass().add("cell-text-container");
        HBox.setHgrow(info, Priority.ALWAYS);
        Label name = new Label(r.name);
        name.getStyleClass().add("fr-user-name");
        Label email = new Label(r.email);
        email.getStyleClass().add("fr-user-sub");
        info.getChildren().addAll(name, email);

        HBox actions = new HBox(8);
        actions.setStyle("-fx-alignment: center-right;");
        Button accept = new Button("Accept");
        accept.getStyleClass().add("fr-accept-btn");
        Button decline = new Button("Decline");
        decline.getStyleClass().add("fr-decline-btn");

        accept.setOnAction(e -> handleAccept(r, card));
        decline.setOnAction(e -> handleDecline(r, card));

        actions.getChildren().addAll(accept, decline);
        card.getChildren().addAll(avatar, info, actions);
        return card;
    }

    /** Card shown in the right panel for a sent request */
    private HBox buildSentCard(FriendRequest r) {
        HBox card = new HBox(12);
        card.getStyleClass().add("fr-row-card");

        Label avatar = buildAvatarLabel(r);

        VBox info = new VBox(3);
        info.getStyleClass().add("cell-text-container");
        HBox.setHgrow(info, Priority.ALWAYS);
        Label name = new Label(r.name);
        name.getStyleClass().add("fr-user-name");
        Label email = new Label(r.email);
        email.getStyleClass().add("fr-user-sub");
        info.getChildren().addAll(name, email);

        HBox actions = new HBox(8);
        actions.setStyle("-fx-alignment: center-right;");
        Label pending = new Label("⏳ Pending");
        pending.getStyleClass().add("fr-pending-badge");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("fr-decline-btn");

        cancel.setOnAction(e -> handleCancel(r, card));

        actions.getChildren().addAll(pending, cancel);
        card.getChildren().addAll(avatar, info, actions);
        return card;
    }

    private Label buildAvatarLabel(FriendRequest r) {
        Label av = new Label(r.initials());
        av.getStyleClass().add("fr-avatar-circle");
        av.setStyle("-fx-background-color: " + r.avatarColor + ";");
        return av;
    }

    private void searchUsers(String query) {
        String url = "http://localhost:8080/users/get-not-friends-yet?query="
                + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8);
        try {
            MakeApiCall.get(url, token, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    try {
                        List<UserResult> users = objectMapper.readValue(
                                response, new TypeReference<List<UserResult>>() {
                                });
                        Platform.runLater(() -> {
                            userSearchResults.getChildren().clear();
                            if (users.isEmpty()) {
                                Label none = new Label("No users found for \"" + query + "\"");
                                none.setStyle("-fx-text-fill: #8e8e8e; -fx-font-size: 12px;");
                                userSearchResults.getChildren().add(none);
                            } else {
                                for (UserResult u : users) {
                                    userSearchResults.getChildren().add(buildUserResultCard(u));
                                }
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> setStatus("Parse error: " + e.getMessage(), "#ff5252"));
                    }
                }

                @Override
                public void onFailure(Throwable t) {
                    Platform.runLater(() -> setStatus("Search failed: " + t.getMessage(), "#ff5252"));
                }
            });
        } catch (Exception e) {
            Platform.runLater(() -> setStatus("Error: " + e.getMessage(), "#ff5252"));
        }
    }

    public static class UserResult {
        public int id;
        public String username;
        public String email;
        public boolean requestStatus;
    }

    private HBox buildUserResultCard(UserResult u) {
        HBox card = new HBox(12);
        card.getStyleClass().add("fr-row-card");

        // Avatar initials
        String initials = (u.username != null && !u.username.isBlank())
                ? String.valueOf(u.username.charAt(0)).toUpperCase()
                : "?";
        Label avatar = new Label(initials);
        avatar.getStyleClass().add("fr-avatar-circle");
        avatar.setStyle("-fx-background-color: #7c4dff;");

        // Name + email
        VBox info = new VBox(3);
        info.getStyleClass().add("cell-text-container");
        HBox.setHgrow(info, Priority.ALWAYS);
        Label name = new Label(u.username);
        name.getStyleClass().add("fr-user-name");
        Label email = new Label(u.email);
        email.getStyleClass().add("fr-user-sub");
        info.getChildren().addAll(name, email);

        // Send Request button
        Button sendBtn = new Button("Send Request");
        sendBtn.getStyleClass().add("fr-send-btn");
        sendBtn.setOnAction(e -> {
            sendBtn.setDisable(true);
            String url = "http://localhost:8080/request/send/" + u.id;
            try {
                MakeApiCall.post(url, null, new ApiCallback() {
                    @Override
                    public void onSuccess(String r) {
                        Platform.runLater(() -> {
                            sendBtn.setText("✓ Sent");
                            sendBtn.setStyle("-fx-background-color: #1a3a2a; -fx-text-fill: #00e676;");
                        });
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        Platform.runLater(() -> {
                            sendBtn.setDisable(false);
                            setStatus("Failed: " + t.getMessage(), "#ff5252");
                        });
                    }
                }, token);
            } catch (Exception ex) {
                sendBtn.setDisable(false);
                setStatus("Error: " + ex.getMessage(), "#ff5252");
            }
        });

        card.getChildren().addAll(avatar, info, sendBtn);
        return card;
    }

    @FXML
    public void handleSendRequest(ActionEvent event) {
        String target = addFriendField.getText().trim();
        // String tar = userSearchResults.getChildren().getFirst()
        if (target.isBlank()) {
            setStatus("Please enter a username or email.", "#ff5252");
            return;
        }

        sendRequestBtn.setDisable(true);
        setStatus("Sending request...", "#8e8e8e");

        // ── Replace the URL / body with your real endpoint ──
        String url = "http://localhost:8080/request/send";
        String body = "{\"receiverId\":\"" + target + "\"}";

        MakeApiCall.post(url, body, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                Platform.runLater(() -> {
                    addFriendField.clear();
                    setStatus("✓ Friend request sent to " + target + "!", "#00e676");
                    sendRequestBtn.setDisable(false);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                Platform.runLater(() -> {
                    setStatus("✗ Failed: " + t.getMessage(), "#ff5252");
                    sendRequestBtn.setDisable(false);
                });
            }
        });
    }

    private void handleAccept(FriendRequest r, HBox card) {
        String url = "http://localhost:8080/request/accept/" + r.id;
        String body = "{}";

        MakeApiCall.post(url, body, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                Platform.runLater(() -> {
                    allRequests.remove(r);
                    refreshDetailPanels();
                    applyFilter(searchField.getText());
                    Utils.showAlert("Friends", "Request Accepted",
                            "You and " + r.name + " are now friends!");
                });
            }

            @Override
            public void onFailure(Throwable t) {
                Platform.runLater(() -> Utils.showAlert("Error", "Accept Failed", t.getMessage()));
            }
        }, token);
    }

    private void handleDecline(FriendRequest r, HBox card) {
        String url = "http://localhost:8080/friends/decline/" + r.id;
        String body = "{}";

        MakeApiCall.post(url, body, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                Platform.runLater(() -> {
                    allRequests.remove(r);
                    refreshDetailPanels();
                    applyFilter(searchField.getText());
                });
            }

            @Override
            public void onFailure(Throwable t) {
                Platform.runLater(() -> Utils.showAlert("Error", "Decline Failed", t.getMessage()));
            }
        });
    }

    private void handleCancel(FriendRequest r, HBox card) {
        String url = "http://localhost:8080/request/cancel/" + r.id;
        String body = "{}";

        try {

            MakeApiCall.delete(url, token, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    Platform.runLater(() -> {
                        allRequests.remove(r);
                        refreshDetailPanels();
                        applyFilter(searchField.getText());
                    });
                }

                @Override
                public void onFailure(Throwable t) {
                    Platform.runLater(() -> Utils.showAlert("Error", "Cancel Failed", t.getMessage()));
                }
            });
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    @FXML
    public void goHome(ActionEvent event) {
        try {
            Stage stage = (Stage) searchField.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("main-window.fxml"));
            Parent root = fxmlLoader.load(); // Load the FXML
            MainWindowController mainWindowController = fxmlLoader.getController(); // Get the controller after loading

            // Now you can safely call initData
            mainWindowController.initData(token);

            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            Utils.showAlert("Navigation Error", "Failed", "Could not load main window.");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void setStatus(String text, String color) {
        addFriendStatusLabel.setText(text);
        addFriendStatusLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    // ── ListView Cell ─────────────────────────────────────────────────────────
    private class FriendRequestCell extends ListCell<FriendRequest> {
        private final HBox container = new HBox(10);
        private final Label avatar = new Label();
        private final VBox info = new VBox(3);
        private final Label nameLabel = new Label();
        private final Label subLabel = new Label();
        private final Label badge = new Label();

        public FriendRequestCell() {
            container.getStyleClass().add("cell-container");
            nameLabel.getStyleClass().add("cell-name");
            subLabel.getStyleClass().add("cell-msg");

            avatar.getStyleClass().add("fr-avatar-circle");
            avatar.setMinWidth(38);
            avatar.setMaxWidth(38);
            avatar.setMinHeight(38);
            avatar.setMaxHeight(38);

            info.getStyleClass().add("cell-text-container");
            info.getChildren().addAll(nameLabel, subLabel);
            HBox.setHgrow(info, Priority.ALWAYS);

            container.getChildren().addAll(avatar, info, badge);
        }

        @Override
        protected void updateItem(FriendRequest item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            avatar.setText(item.initials());
            avatar.setStyle("-fx-background-color: " + item.avatarColor + ";");
            nameLabel.setText(item.name);
            subLabel.setText(item.email);

            if (item.incoming) {
                badge.setText("Incoming");
                badge.setStyle("-fx-background-color: #1a3a2a; -fx-text-fill: #00e676; "
                        + "-fx-font-size: 10px; -fx-background-radius: 8px; -fx-padding: 2px 8px;");
            } else {
                badge.setText("Sent");
                badge.setStyle("-fx-background-color: #2a2a1a; -fx-text-fill: #f0a500; "
                        + "-fx-font-size: 10px; -fx-background-radius: 8px; -fx-padding: 2px 8px;");
            }
            setGraphic(container);
        }
    }
}