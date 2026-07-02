package org.example.chatappfrontend;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.util.*;
import org.example.chatappfrontend.utils.ApiCallback;
import org.example.chatappfrontend.utils.MakeApiCall;
import org.example.chatappfrontend.utils.Utils;

public class MainWindowController implements Initializable {

    private int userId;
    private String userToken;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
    @FXML private ImageView myAvatarView;
    @FXML private TextField searchField;
    @FXML private Button allChatsBtn;
    @FXML private Button groupsBtn;
    @FXML private Button contactsBtn;
    @FXML private Button createGroupBtn;
    @FXML private ListView<ChatContact> chatListView;
    @FXML private ListView<CallRecord> callListView;
    @FXML private ImageView headerAvatarView;
    @FXML private Label headerNameLabel;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox messageContainer;
    @FXML private TextField messageInput;
    @FXML private Button btnFriendNav;

    private final ObservableList<ChatContact> allContacts = FXCollections.observableArrayList();
    private final Map<String, List<ChatMessage>> chatHistories = new HashMap<>();
    private ChatContact activeContact;

    public static class ChatContact {
        int conversationId;
        String name;
        String avatarPath;
        String lastMessage;
        boolean typing;
        int unreadCount;
        boolean pinned;
        String lastTime;
        String status; 
        boolean isGroup;
        int friendId;

        public ChatContact(int conversationId, String name, String avatarPath, String lastMessage, boolean typing, 
                           int unreadCount, boolean pinned, String lastTime, String status, boolean isGroup, int friendId) {
            this.conversationId = conversationId;
            this.name = name;
            this.avatarPath = avatarPath;
            this.lastMessage = lastMessage;
            this.typing = typing;
            this.unreadCount = unreadCount;
            this.pinned = pinned;
            this.lastTime = lastTime;
            this.status = status;
            this.isGroup = isGroup;
            this.friendId = friendId;
        }
    }

    public static class CallRecord {
        String name;
        String avatarPath;
        String subtext;
        boolean isVideo;

        public CallRecord(String name, String avatarPath, String subtext, boolean isVideo) {
            this.name = name;
            this.avatarPath = avatarPath;
            this.subtext = subtext;
            this.isVideo = isVideo;
        }
    }

    public static class ChatMessage {
        String text;
        boolean sentByMe;
        String time;

        public ChatMessage(String text, boolean sentByMe, String time) {
            this.text = text;
            this.sentByMe = sentByMe;
            this.time = time;
        }
    }


    public void initData(String token) {
        this.userToken = token;
        loadRealConversations();
    }

    public void initData(int id, String token) {
        this.userId = id;
        this.userToken = token;
        loadRealConversations();
    }

    public void initData(Integer id, String token, String message) {
        this.userId = id != null ? id : this.userId;
        this.userToken = token;

        System.out.println("Main window loaded for user ID: " + this.userId);
        loadRealConversations();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Main.registerChatController(this);
        setupUserAvatar();
        setupListViews();
        setupFilters();

        chatListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectContact(newVal);
            }
        });
    }
    @FXML
    private void toFriendsScreens(ActionEvent event) throws IOException {
        Main.registerChatController(null);
        Stage currentStage = (Stage) (btnFriendNav.getScene().getWindow());
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("friend-requests.fxml"));
        Parent root = fxmlLoader.load();
        FriendRequestsController friendRequestsController = fxmlLoader.getController();
        friendRequestsController.initData(userToken, userId);
        currentStage.setScene(new Scene(root));
        currentStage.show();
    }
    private void setupUserAvatar() {
        try {
            Image myAvatar = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/org/example/chatappfrontend/images/my_profile_avatar.png")));
            myAvatarView.setImage(myAvatar);
            Circle clip = new Circle(20, 20, 20);
            myAvatarView.setClip(clip);
        } catch (Exception e) {
            System.err.println("Could not load user avatar: " + e.getMessage());
        }
    }

    private void initializeMockData() {
        allContacts.add(new ChatContact(1, "Figma Teams", "/org/example/chatappfrontend/images/figma_teams_avatar.png", "Typing......", true, 2, true, "9:30 am", "Typing...", true, 10));
        allContacts.add(new ChatContact(2, "Darshan Zalavadiya", "/org/example/chatappfrontend/images/darshan_avatar.png", "Good", false, 0, false, "10:15 am", "Online", false, 11));
        allContacts.add(new ChatContact(3, "School App Client", "/org/example/chatappfrontend/images/school_app_avatar.png", "Good Work", false, 0, false, "Yesterday", "Offline", false, 12));
        allContacts.add(new ChatContact(4, "UI/UX Teams", "/org/example/chatappfrontend/images/uiux_teams_avatar.png", "I have done my work 👍", false, 0, false, "Last Week", "Online", true, 13));
        List<ChatMessage> figmaHistory = new ArrayList<>();
        figmaHistory.add(new ChatMessage("Hi teams, please review the latest updates.", false, "9:00 am"));
        figmaHistory.add(new ChatMessage("Reviewing right now.", true, "9:10 am"));
        chatHistories.put("Figma Teams", figmaHistory);

        List<ChatMessage> darshanHistory = new ArrayList<>();
        darshanHistory.add(new ChatMessage("Hello, Darshan", true, "9:15 am"));
        darshanHistory.add(new ChatMessage("Hello", false, "9:16 am"));
        darshanHistory.add(new ChatMessage("How are you", true, "9:17 am"));
        darshanHistory.add(new ChatMessage("I am good", false, "9:18 am"));
        darshanHistory.add(new ChatMessage("What about You", false, "9:18 am"));
        darshanHistory.add(new ChatMessage("Same for this side", true, "9:20 am"));
        darshanHistory.add(new ChatMessage("Good", false, "9:30 am"));
        chatHistories.put("Darshan Zalavadiya", darshanHistory);

        List<ChatMessage> schoolHistory = new ArrayList<>();
        schoolHistory.add(new ChatMessage("Hi, we checked the app, it looks great.", false, "Yesterday"));
        schoolHistory.add(new ChatMessage("Thanks! Any modifications needed?", true, "Yesterday"));
        schoolHistory.add(new ChatMessage("Good Work", false, "Yesterday"));
        chatHistories.put("School App Client", schoolHistory);

        List<ChatMessage> uiuxHistory = new ArrayList<>();
        uiuxHistory.add(new ChatMessage("Design files have been updated.", false, "Last Week"));
        uiuxHistory.add(new ChatMessage("Perfect, I will implement it like that.", true, "Last Week"));
        uiuxHistory.add(new ChatMessage("I have done my work 👍", false, "Last Week"));
        chatHistories.put("UI/UX Teams", uiuxHistory);

    }

    private void setupListViews() {
        chatListView.setItems(allContacts);
        chatListView.setCellFactory(param -> new ChatCell());

    }

    private void setupFilters() {
        allChatsBtn.getStyleClass().add("tab-btn");
        groupsBtn.getStyleClass().add("tab-btn");
        contactsBtn.getStyleClass().add("tab-btn");

        allChatsBtn.setOnAction(e -> {
            chatListView.setItems(allContacts);
            setActiveTab(allChatsBtn);
        });

        groupsBtn.setOnAction(e -> {
            ObservableList<ChatContact> groups = FXCollections.observableArrayList();
            for (ChatContact c : allContacts) {
                if (c.isGroup) groups.add(c);
            }
            chatListView.setItems(groups);
            setActiveTab(groupsBtn);
        });

        contactsBtn.setOnAction(e -> {
            ObservableList<ChatContact> contacts = FXCollections.observableArrayList();
            for (ChatContact c : allContacts) {
                if (!c.isGroup) contacts.add(c);
            }
            chatListView.setItems(contacts);
            setActiveTab(contactsBtn);
        });

        allChatsBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #121212;");

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                chatListView.setItems(allContacts);
            } else {
                ObservableList<ChatContact> filtered = FXCollections.observableArrayList();
                for (ChatContact c : allContacts) {
                    if (c.name.toLowerCase().contains(newValue.toLowerCase())) {
                        filtered.add(c);
                    }
                }
                chatListView.setItems(filtered);
            }
        });
    }

    private void setActiveTab(Button activeBtn) {
        allChatsBtn.setStyle("");
        groupsBtn.setStyle("");
        contactsBtn.setStyle("");
        activeBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #121212;");
    }

    private void loadRealConversations() {
        String url = "http://localhost:8080/conversations/all";
        try {
            MakeApiCall.get(url, userToken, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    Platform.runLater(() -> {
                        try {
                            List<org.example.chatappfrontend.dto.ConversationDto> dtos = 
                                objectMapper.readValue(response, new com.fasterxml.jackson.core.type.TypeReference<List<org.example.chatappfrontend.dto.ConversationDto>>() {});
                            
                            allContacts.clear();
                            for (org.example.chatappfrontend.dto.ConversationDto dto : dtos) {
                                String name = dto.getConversationType().equals("private") ? dto.getFriendUsername() : dto.getConversationName();
                                String lastMsg = dto.getLastMessageContent() != null ? dto.getLastMessageContent() : "";
                                String lastTime = dto.getLastMessageTimestamp() != null ? formatTimestamp(dto.getLastMessageTimestamp()) : "";
                                boolean isGroup = dto.getConversationType().equals("group");
                                
                                String avatarPath = isGroup ? "/org/example/chatappfrontend/images/friends_group_avatar.png" 
                                                            : "/org/example/chatappfrontend/images/darshan_avatar.png";
                                
                                allContacts.add(new ChatContact(
                                    dto.getConversationId(),
                                    name,
                                    avatarPath,
                                    lastMsg,
                                    false,
                                    dto.getUnreadCount(),
                                    false,
                                    lastTime,
                                    "Online",
                                    isGroup,
                                    dto.getFriendId()
                                ));
                            }

                            if (!allContacts.isEmpty()) {
                                chatListView.getSelectionModel().select(0);
                                selectContact(allContacts.getFirst());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }

                @Override
                public void onFailure(Throwable t) {
                    System.err.println("Failed to load conversations: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMessages(int conversationId, String avatarPath) {
        String url = "http://localhost:8080/conversations/messages?conversationId=" + conversationId;
        try {
            MakeApiCall.get(url, userToken, new ApiCallback() {
                @Override
                public void onSuccess(String response) {
                    Platform.runLater(() -> {
                        try {
                            List<org.example.chatappfrontend.dto.MessageDto> messageDtos = 
                                objectMapper.readValue(response, new com.fasterxml.jackson.core.type.TypeReference<List<org.example.chatappfrontend.dto.MessageDto>>() {});
                            
                            messageContainer.getChildren().clear();

                            HBox dateBadgeRow = new HBox();
                            dateBadgeRow.getStyleClass().add("date-badge-container");
                            Label dateBadge = new Label("Chat Started");
                            dateBadge.getStyleClass().add("date-badge");
                            dateBadgeRow.getChildren().add(dateBadge);
                            messageContainer.getChildren().add(dateBadgeRow);

                            for (org.example.chatappfrontend.dto.MessageDto msg : messageDtos) {
                                boolean sentByMe = msg.getSenderId() == userId;
                                ChatMessage chatMsg = new ChatMessage(msg.getContent(), sentByMe, formatTimestamp(msg.getTimestamp()));
                                messageContainer.getChildren().add(createMessageRow(chatMsg, avatarPath));
                            }
                            
                            Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }

                @Override
                public void onFailure(Throwable t) {
                    System.err.println("Failed to load messages: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String formatTimestamp(String tsStr) {
        try {
            if (tsStr != null && tsStr.contains(" ")) {
                String timePart = tsStr.split(" ")[1];
                if (timePart.contains(":")) {
                    String[] parts = timePart.split(":");
                    return parts[0] + ":" + parts[1];
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tsStr != null ? tsStr : "";
    }

    private void selectContact(ChatContact contact) {
        this.activeContact = contact;

        contact.unreadCount = 0;
        chatListView.refresh();

        headerNameLabel.setText(contact.name);

        try {
            Image headerAvatar = new Image(getClass().getResourceAsStream(contact.avatarPath));
            headerAvatarView.setImage(headerAvatar);
            Circle clip = new Circle(20, 20, 20);
            headerAvatarView.setClip(clip);
        } catch (Exception e) {
            System.err.println("Could not load header avatar: " + e.getMessage());
        }

        messageContainer.getChildren().clear();
        loadMessages(contact.conversationId, contact.avatarPath);
    }

    public void handleIncomingSocketMessage(String payload) {
        try {
            org.example.chatappfrontend.dto.MessageDto incoming = objectMapper.readValue(payload, org.example.chatappfrontend.dto.MessageDto.class);
            if (incoming == null) {
                return;
            }

            if (activeContact != null && incoming.getConversationId() == activeContact.conversationId) {
                ChatMessage chatMsg = new ChatMessage(incoming.getContent(), false, "Now");
                messageContainer.getChildren().add(createMessageRow(chatMsg, activeContact.avatarPath));
                Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
            }

            for (ChatContact contact : allContacts) {
                if (contact.conversationId == incoming.getConversationId()) {
                    contact.lastMessage = incoming.getContent();
                    contact.lastTime = "Now";
                    if (activeContact == null || activeContact.conversationId != incoming.getConversationId()) {
                        contact.unreadCount += 1;
                    }
                    break;
                }
            }
            chatListView.refresh();
        } catch (Exception e) {
            System.err.println("Failed to process incoming socket message: " + e.getMessage());
        }
    }

    @FXML
    private void showCreateGroupDialog(javafx.event.ActionEvent event) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Group");
        dialog.setHeaderText("Create a new group chat");
        dialog.initOwner(createGroupBtn.getScene().getWindow());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField groupNameField = new TextField();
        groupNameField.setPromptText("Group name");

        TextArea memberEmailsArea = new TextArea();
        memberEmailsArea.setPromptText("Enter participant emails separated by commas");
        memberEmailsArea.setPrefRowCount(4);

        grid.add(new Label("Group name:"), 0, 0);
        grid.add(groupNameField, 1, 0);
        grid.add(new Label("Participants:"), 0, 1);
        grid.add(memberEmailsArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setDisable(true);

        Runnable validateForm = () -> {
            boolean disabled = groupNameField.getText() == null || groupNameField.getText().isBlank()
                    || memberEmailsArea.getText() == null || memberEmailsArea.getText().isBlank();
            okButton.setDisable(disabled);
        };

        groupNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm.run());
        memberEmailsArea.textProperty().addListener((obs, oldVal, newVal) -> validateForm.run());

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String groupName = groupNameField.getText().trim();
            List<String> participantEmails = new ArrayList<>();
            for (String rawEmail : memberEmailsArea.getText().split(",")) {
                String email = rawEmail.trim();
                if (!email.isEmpty()) {
                    participantEmails.add(email);
                }
            }
            if (participantEmails.isEmpty()) {
                Utils.showAlert("Create Group", "Validation Error", "Please enter at least one participant email.");
                return;
            }

            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("groupName", groupName);
                payload.put("participantEmails", participantEmails);
                String body = objectMapper.writeValueAsString(payload);
                MakeApiCall.post("http://localhost:8080/conversations/create-group", body, new ApiCallback() {
                    @Override
                    public void onSuccess(String response) {
                        Platform.runLater(() -> {
                            Utils.showAlert("Group Created", "Success", "Group chat created successfully.");
                            loadRealConversations();
                        });
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        Platform.runLater(() -> Utils.showAlert("Group Creation Failed", "Error", t.getMessage()));
                    }
                }, userToken);
            } catch (Exception e) {
                Platform.runLater(() -> Utils.showAlert("Group Creation Failed", "Error", e.getMessage()));
            }
        }
    }

    private HBox createMessageRow(ChatMessage msg, String avatarPath) {
        HBox row = new HBox();
        
        if (msg.sentByMe) {
            row.getStyleClass().add("message-row-right");
            
            VBox bubble = new VBox();
            bubble.getStyleClass().add("bubble-sent");
            Label text = new Label(msg.text);
            text.getStyleClass().add("bubble-sent-text");
            text.setWrapText(true);
            bubble.getChildren().add(text);
            
            row.getChildren().add(bubble);
        } else {
            row.getStyleClass().add("message-row-left");
            
            ImageView msgAvatar = new ImageView();
            msgAvatar.setFitWidth(32);
            msgAvatar.setFitHeight(32);
            Circle clip = new Circle(16, 16, 16);
            msgAvatar.setClip(clip);
            try {
                msgAvatar.setImage(new Image(getClass().getResourceAsStream(avatarPath)));
            } catch (Exception e) {
            }
            
            VBox bubble = new VBox();
            bubble.getStyleClass().add("bubble-received");
            Label text = new Label(msg.text);
            text.getStyleClass().add("bubble-received-text");
            text.setWrapText(true);
            bubble.getChildren().add(text);
            
            row.getChildren().addAll(msgAvatar, bubble);
        }
        return row;
    }

    @FXML
    private void handleSendMessage() {
        String text = messageInput.getText();
        if (text == null || text.trim().isEmpty() || activeContact == null) {
            return;
        }

        text = text.trim();
        messageInput.clear();

        final String msgText = text;
        String body = "{" +
                "\"senderId\":" + userId + "," +
                "\"conversationId\":" + activeContact.conversationId + ",\"content\":\"" + text.replace("\"", "\\\"") + "\"}";
        try {
            Main.sendSocketMessage(body);
            Platform.runLater(() -> {
                ChatMessage newMsg = new ChatMessage(msgText, true, "Now");
                activeContact.lastMessage = msgText;
                activeContact.typing = false;
                chatListView.refresh();

                messageContainer.getChildren().add(createMessageRow(newMsg, activeContact.avatarPath));
                Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
            });
        } catch (Exception ioException) {
            Utils.showAlert("Error", "Socket Error", "Could not send message");
        }

    }

    private class ChatCell extends ListCell<ChatContact> {
        private final HBox container = new HBox();
        private final ImageView avatar = new ImageView();
        private final VBox textContainer = new VBox();
        private final Label nameLabel = new Label();
        private final Label msgLabel = new Label();
        private final VBox rightContainer = new VBox();
        private final Label timeLabel = new Label();
        private final Label badgeLabel = new Label();
        private final SVGPath pinIcon = new SVGPath();

        public ChatCell() {
            container.getStyleClass().add("cell-container");
            nameLabel.getStyleClass().add("cell-name");
            msgLabel.getStyleClass().add("cell-msg");
            timeLabel.getStyleClass().add("cell-msg");
            badgeLabel.getStyleClass().add("badge");
            
            pinIcon.setContent("M16 12V4h1V2H7v2h1v8l-2 2v2h5.2v6h1.6v-6H18v-2l-2-2z");
            pinIcon.getStyleClass().add("svg-icon");
            pinIcon.setStyle("-fx-fill: #00e676;");
            pinIcon.setScaleX(0.7);
            pinIcon.setScaleY(0.7);

            avatar.setFitWidth(40);
            avatar.setFitHeight(40);
            Circle clip = new Circle(20, 20, 20);
            avatar.setClip(clip);

            textContainer.getChildren().addAll(nameLabel, msgLabel);
            textContainer.getStyleClass().add("cell-text-container");
            HBox.setHgrow(textContainer, Priority.ALWAYS);

            rightContainer.setStyle("-fx-alignment: center-right; -fx-spacing: 5px;");

            container.getChildren().addAll(avatar, textContainer, rightContainer);
        }

        @Override
        protected void updateItem(ChatContact item, boolean empty) {
            super.updateItem(item, empty);
            
            container.getStyleClass().remove("cell-container-selected");

            if (empty || item == null) {
                setGraphic(null);
            } else {
                nameLabel.setText(item.name);
                
                if (item.typing) {
                    msgLabel.setText("Typing......");
                    if (!msgLabel.getStyleClass().contains("cell-msg-typing")) {
                        msgLabel.getStyleClass().add("cell-msg-typing");
                    }
                } else {
                    msgLabel.setText(item.lastMessage);
                    msgLabel.getStyleClass().remove("cell-msg-typing");
                }

                try {
                    avatar.setImage(new Image(getClass().getResourceAsStream(item.avatarPath)));
                } catch (Exception e) {
                }

                if (isSelected()) {
                    container.getStyleClass().add("cell-container-selected");
                }

                rightContainer.getChildren().clear();

                HBox topRow = new HBox();
                topRow.setStyle("-fx-alignment: center-right; -fx-spacing: 5px;");
                
                if (item.pinned) {
                    topRow.getChildren().add(pinIcon);
                }
                
                timeLabel.setText(item.lastTime);
                topRow.getChildren().add(timeLabel);
                
                rightContainer.getChildren().add(topRow);

                if (item.unreadCount > 0) {
                    badgeLabel.setText(String.valueOf(item.unreadCount));
                    rightContainer.getChildren().add(badgeLabel);
                }

                setGraphic(container);
            }
        }
    }

    private class CallCell extends ListCell<CallRecord> {
        private final HBox container = new HBox();
        private final ImageView avatar = new ImageView();
        private final VBox textContainer = new VBox();
        private final Label nameLabel = new Label();
        private final Label subLabel = new Label();
        private final HBox actionsContainer = new HBox();
        private final Button videoBtn = new Button();
        private final Button audioBtn = new Button();

        public CallCell() {
            container.getStyleClass().add("cell-container");
            nameLabel.getStyleClass().add("cell-name");
            subLabel.getStyleClass().add("cell-msg");

            avatar.setFitWidth(36);
            avatar.setFitHeight(36);
            Circle clip = new Circle(18, 18, 18);
            avatar.setClip(clip);

            textContainer.getChildren().addAll(nameLabel, subLabel);
            textContainer.getStyleClass().add("cell-text-container");
            HBox.setHgrow(textContainer, Priority.ALWAYS);

            videoBtn.getStyleClass().add("call-cell-btn");
            SVGPath videoIcon = new SVGPath();
            videoIcon.setContent("M17 10.5V7c0-.55-.45-1-1-1H4c-.55 0-1 .45-1 1v10c0 .55.45 1 1 1h12c.55 0 1-.45 1-1v-3.5l4 4v-11l-4 4z");
            videoIcon.getStyleClass().add("svg-icon");
            videoBtn.setGraphic(videoIcon);

            audioBtn.getStyleClass().add("call-cell-btn");
            SVGPath audioIcon = new SVGPath();
            audioIcon.setContent("M20.01 15.38c-1.23 0-2.42-.2-3.53-.56-.35-.12-.74-.03-1.01.24l-2.2 2.2c-2.83-1.44-5.15-3.75-6.59-6.59l2.2-2.21c.28-.26.36-.65.25-1C8.79 6.42 8.58 5.22 8.58 4c0-.55-.45-1-1-1H4c-.55 0-1 .45-1 1 0 9.39 7.61 17 17 17 .55 0 1-.45 1-1v-3.62c0-.55-.45-1-1-1z");
            audioIcon.getStyleClass().add("svg-icon");
            audioBtn.setGraphic(audioIcon);

            actionsContainer.getChildren().addAll(videoBtn, audioBtn);
            actionsContainer.setStyle("-fx-spacing: 5px; -fx-alignment: center-right;");

            container.getChildren().addAll(avatar, textContainer, actionsContainer);
        }

        @Override
        protected void updateItem(CallRecord item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                nameLabel.setText(item.name);
                subLabel.setText(item.subtext);
                
                if (item.subtext.contains("Talking")) {
                    if (!subLabel.getStyleClass().contains("cell-msg-typing")) {
                        subLabel.getStyleClass().add("cell-msg-typing");
                    }
                } else {
                    subLabel.getStyleClass().remove("cell-msg-typing");
                }

                try {
                    avatar.setImage(new Image(getClass().getResourceAsStream(item.avatarPath)));
                } catch (Exception e) {
                }
                setGraphic(container);
            }
        }
    }

}