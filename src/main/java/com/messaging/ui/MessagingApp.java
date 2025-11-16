package com.messaging.ui;

import com.messaging.database.SupabaseConnector;
import com.messaging.message.MessageController;
import com.messaging.message.MessageController.Message;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Optional;

/**
 * Main JavaFX application for encrypted messaging
 * Supports inter-device messaging - each device runs for one user
 * Uses Supabase for cloud database storage
 * Usage: java MessagingApp [your_name] [other_name] [supabase_url] [supabase_key]
 */
public class MessagingApp extends Application {
    
    private String currentUserName;  // Current user's name
    private String otherUserName;   // Other user's name
    private String currentTable;     // Table name for current user (person1_table or person2_table)
    private String otherTable;       // Table name for other user
    private VBox messagesContainer; // Container for message bubbles
    private ScrollPane scrollPane;   // Scrollable area for messages
    private TextField inputField;
    private Button sendButton;
    private Label statusLabel;
    
    private Timer refreshTimer;
    
    @Override
    public void start(Stage primaryStage) {
        // Get parameters
        Parameters params = getParameters();
        List<String> args = params.getRaw();
        
        String supabaseUrl = "";
        String supabaseKey = "";
        
        // Parse command-line arguments or show dialog
        if (args.size() >= 2) {
            currentUserName = args.get(0).trim();
            otherUserName = args.get(1).trim();
            if (args.size() >= 3) {
                supabaseUrl = args.get(2);
            }
            if (args.size() >= 4) {
                supabaseKey = args.get(3);
            }
        } else {
            // Show dialog to enter names
            NameConfig nameConfig = showNameInputDialog();
            if (nameConfig == null) {
                Platform.exit();
                return;
            }
            currentUserName = nameConfig.currentName;
            otherUserName = nameConfig.otherName;
            
            // Ask for Supabase configuration
            SupabaseConfig config = showSupabaseConfigDialog();
            if (config == null) {
                Platform.exit();
                return;
            }
            supabaseUrl = config.url;
            supabaseKey = config.key;
        }
        
        // Validate names
        if (currentUserName == null || currentUserName.trim().isEmpty()) {
            showError("Invalid Name", "Please enter your name");
            Platform.exit();
            return;
        }
        if (otherUserName == null || otherUserName.trim().isEmpty()) {
            showError("Invalid Name", "Please enter the other user's name");
            Platform.exit();
            return;
        }
        
        currentUserName = currentUserName.trim();
        otherUserName = otherUserName.trim();
        
        // Determine table assignments (first user gets person1_table, second gets person2_table)
        // We'll check which table has data to determine assignment
        // For simplicity, we'll use person1_table for first user, person2_table for second
        // In a real app, you'd have a proper user registration system
        currentTable = "person1_table";
        otherTable = "person2_table";
        
        // Validate Supabase configuration
        if (supabaseUrl.isEmpty() || supabaseKey.isEmpty()) {
            showError("Supabase Configuration Required", 
                "Please provide Supabase URL and API key.\n\n" +
                "Get these from your Supabase project:\n" +
                "1. Go to https://supabase.com/\n" +
                "2. Create or open your project\n" +
                "3. Go to Settings > API\n" +
                "4. Copy Project URL and anon/service key");
            Platform.exit();
            return;
        }
        
        // Initialize Supabase connection
        SupabaseConnector.initialize(supabaseUrl, supabaseKey);
        updateStatus("Connecting to Supabase at " + SupabaseConnector.getSupabaseUrl() + "...");
        
        if (!SupabaseConnector.testConnection()) {
            String errorMsg = "Supabase connection failed!\n\n" +
                "URL: " + SupabaseConnector.getSupabaseUrl() + "\n\n" +
                "Common issues:\n" +
                "1. Incorrect Supabase URL or API key\n" +
                "2. Internet connection not available\n" +
                "3. Supabase project is paused or inactive\n" +
                "4. Tables not created yet (run schema.sql in Supabase SQL Editor)\n\n" +
                "See SUPABASE_SETUP.md for detailed help.\n\n" +
                "Check the console/terminal for specific error messages.";
            
            showError("Supabase Connection Failed", errorMsg);
            return;
        }
        
        // Create UI
        primaryStage.setTitle("Messaging - " + currentUserName);
        
        // Main container
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ece5dd;"); // WhatsApp background color
        
        // Initialize system
        initializeSystem();
        
        // Top: Header bar (WhatsApp style)
        HBox headerBar = createHeaderBar();
        root.setTop(headerBar);
        
        // Center: Messages area with bubbles
        VBox chatArea = createChatArea();
        root.setCenter(chatArea);
        
        // Bottom: Input area
        HBox inputArea = createInputArea();
        root.setBottom(inputArea);
        
        // Set up event handlers
        sendButton.setOnAction(e -> sendMessage(inputField));
        inputField.setOnAction(e -> sendMessage(inputField));
        
        // Load initial messages
        refreshMessages();
        
        // Set up auto-refresh timer (every 2 seconds)
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> refreshMessages());
            }
        }, 2000, 2000);
        
        Scene scene = new Scene(root, 500, 700);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            cleanup();
        });
        primaryStage.show();
    }
    
    /**
     * Cleanup on exit - clear all tables
     */
    private void cleanup() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
        
        // Clear all tables
        try {
            System.out.println("Cleaning up...");
            SupabaseConnector.clearAllTables();
        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }
    
    /**
     * Create WhatsApp-style header bar
     */
    private HBox createHeaderBar() {
        HBox header = new HBox(15);
        header.setPadding(new Insets(8, 15, 8, 15));
        header.setStyle("-fx-background-color: #075e54;"); // WhatsApp dark green header
        header.setAlignment(Pos.CENTER_LEFT);
        
        // Contact name
        Label contactLabel = new Label(otherUserName);
        contactLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        
        // Status
        statusLabel = new Label("Online");
        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #a8d5ba;");
        
        VBox nameBox = new VBox(2);
        nameBox.getChildren().addAll(contactLabel, statusLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(nameBox, spacer);
        
        return header;
    }
    
    /**
     * Create WhatsApp-style chat area with message bubbles
     */
    private VBox createChatArea() {
        VBox container = new VBox();
        container.setStyle("-fx-background-color: #ece5dd;"); // WhatsApp background
        
        // Messages container
        messagesContainer = new VBox(4);
        messagesContainer.setPadding(new Insets(10, 8, 10, 8));
        messagesContainer.setStyle("-fx-background-color: #ece5dd;");
        
        // Scroll pane for messages
        scrollPane = new ScrollPane(messagesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: #ece5dd; -fx-border-color: transparent; -fx-background-color: #ece5dd;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.vvalueProperty().addListener((obs, oldVal, newVal) -> {
            // Auto-scroll to bottom when new messages arrive
            if (newVal.doubleValue() > 0.95) {
                scrollPane.setVvalue(1.0);
            }
        });
        
        container.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        return container;
    }
    
    /**
     * Create WhatsApp-style input area
     */
    private HBox createInputArea() {
        HBox inputArea = new HBox(8);
        inputArea.setPadding(new Insets(6, 10, 6, 10));
        inputArea.setStyle("-fx-background-color: #f0f0f0;");
        inputArea.setAlignment(Pos.CENTER);
        
        inputField = new TextField();
        inputField.setPromptText("Type a message");
        inputField.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 21; -fx-border-radius: 21; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-padding: 9 15 9 15; -fx-font-size: 15px;");
        inputField.setPrefHeight(42);
        
        sendButton = new Button("Send");
        sendButton.setStyle("-fx-background-color: #25d366; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 21; -fx-padding: 9 20 9 20; -fx-font-size: 15px; -fx-cursor: hand;");
        sendButton.setPrefHeight(42);
        sendButton.setOnMouseEntered(e -> sendButton.setStyle("-fx-background-color: #20ba5a; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 21; -fx-padding: 9 20 9 20; -fx-font-size: 15px; -fx-cursor: hand;"));
        sendButton.setOnMouseExited(e -> sendButton.setStyle("-fx-background-color: #25d366; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 21; -fx-padding: 9 20 9 20; -fx-font-size: 15px; -fx-cursor: hand;"));
        
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputArea.getChildren().addAll(inputField, sendButton);
        
        return inputArea;
    }
    
    /**
     * Create a message bubble (WhatsApp style)
     */
    private HBox createMessageBubble(Message msg, boolean isSent) {
        HBox bubbleContainer = new HBox();
        bubbleContainer.setAlignment(isSent ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        bubbleContainer.setPadding(new Insets(2, 8, 2, 8));
        bubbleContainer.setMaxWidth(Double.MAX_VALUE);
        
        VBox bubble = new VBox(4);
        bubble.setPadding(new Insets(6, 9, 6, 9));
        bubble.setMaxWidth(280);
        
        // Message text
        Text messageText = new Text(msg.getContent());
        messageText.setStyle("-fx-font-size: 14.2px; -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;");
        messageText.setWrappingWidth(260);
        
        // Time label
        String timeStr = msg.getTimestamp() != null ? 
            msg.getTimestamp().toString().substring(11, 16) : "";
        Text timeText = new Text("  " + timeStr);
        timeText.setStyle("-fx-font-size: 11.5px; -fx-opacity: 0.65;");
        
        HBox messageBox = new HBox(4);
        messageBox.setAlignment(Pos.BOTTOM_RIGHT);
        messageBox.getChildren().addAll(messageText, timeText);
        
        bubble.getChildren().add(messageBox);
        
        // Style based on sent/received
        if (isSent) {
            // Green bubble for sent messages (WhatsApp style)
            bubble.setStyle("-fx-background-color: #dcf8c6; -fx-background-radius: 4px 0px 4px 4px; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 2, 0, 0, 1);");
            messageText.setFill(Color.rgb(0, 0, 0));
            timeText.setFill(Color.rgb(0, 0, 0));
        } else {
            // White bubble for received messages (WhatsApp style)
            bubble.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 0px 4px 4px 4px; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 2, 0, 0, 1);");
            messageText.setFill(Color.rgb(0, 0, 0));
            timeText.setFill(Color.rgb(0, 0, 0));
        }
        
        bubbleContainer.getChildren().add(bubble);
        
        return bubbleContainer;
    }
    
    /**
     * Send a message
     */
    private void sendMessage(TextField input) {
        String message = input.getText().trim();
        if (message.isEmpty()) {
            return;
        }
        
        try {
            MessageController.sendMessage(currentUserName, otherUserName, currentTable, otherTable, message);
            input.clear();
            refreshMessages();
            updateStatus("Message sent");
        } catch (Exception e) {
            showError("Send Failed", "Failed to send message: " + e.getMessage());
        }
    }
    
    /**
     * Refresh messages for current user
     */
    private void refreshMessages() {
        try {
            List<Message> messages = MessageController.getMessages(currentTable, currentUserName);
            
            // Clear and rebuild message bubbles
            messagesContainer.getChildren().clear();
            
            for (Message msg : messages) {
                boolean isSent = msg.getSenderId().equals(currentUserName);
                HBox bubble = createMessageBubble(msg, isSent);
                messagesContainer.getChildren().add(bubble);
            }
            
            // Scroll to bottom
            Platform.runLater(() -> {
                scrollPane.setVvalue(1.0);
            });
            
        } catch (Exception e) {
            // Silently handle errors during refresh
            System.err.println("Refresh error: " + e.getMessage());
        }
    }
    
    /**
     * Initialize the system
     */
    private void initializeSystem() {
        updateStatus("System ready - Ready to chat!");
    }
    
    /**
     * Show dialog to enter names
     */
    private NameConfig showNameInputDialog() {
        Dialog<NameConfig> dialog = new Dialog<>();
        dialog.setTitle("Enter Names");
        dialog.setHeaderText("Enter your name and the other user's name");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField currentNameField = new TextField();
        currentNameField.setPromptText("Your name");
        TextField otherNameField = new TextField();
        otherNameField.setPromptText("Other user's name");
        
        grid.add(new Label("Your Name:"), 0, 0);
        grid.add(currentNameField, 1, 0);
        grid.add(new Label("Other User's Name:"), 0, 1);
        grid.add(otherNameField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType okButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return new NameConfig(currentNameField.getText().trim(), otherNameField.getText().trim());
            }
            return null;
        });
        
        Optional<NameConfig> result = dialog.showAndWait();
        return result.orElse(null);
    }
    
    /**
     * Simple class to hold name configuration
     */
    private static class NameConfig {
        String currentName;
        String otherName;
        
        NameConfig(String currentName, String otherName) {
            this.currentName = currentName;
            this.otherName = otherName;
        }
    }
    
    /**
     * Show dialog to enter Supabase configuration
     */
    private SupabaseConfig showSupabaseConfigDialog() {
        Dialog<SupabaseConfig> dialog = new Dialog<>();
        dialog.setTitle("Supabase Configuration");
        dialog.setHeaderText("Enter your Supabase credentials");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField urlField = new TextField();
        urlField.setPromptText("https://xxxxx.supabase.co");
        TextField keyField = new TextField();
        keyField.setPromptText("Your anon or service key");
        
        grid.add(new Label("Supabase URL:"), 0, 0);
        grid.add(urlField, 1, 0);
        grid.add(new Label("API Key:"), 0, 1);
        grid.add(keyField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType okButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return new SupabaseConfig(urlField.getText().trim(), keyField.getText().trim());
            }
            return null;
        });
        
        Optional<SupabaseConfig> result = dialog.showAndWait();
        return result.orElse(null);
    }
    
    /**
     * Simple class to hold Supabase configuration
     */
    private static class SupabaseConfig {
        String url;
        String key;
        
        SupabaseConfig(String url, String key) {
            this.url = url;
            this.key = key;
        }
    }
    
    /**
     * Update status label
     */
    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
    
    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

