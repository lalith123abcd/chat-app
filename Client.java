import javafx.application.Application;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.*;
import java.net.Socket;

public class EnhancedClientFX extends Application {

    private Socket socket;
    private BufferedReader br;
    private PrintWriter out;

    // UI Components
    private TextArea messageArea = new TextArea();
    private TextField messageInput = new TextField();
    private Button sendButton = new Button("Send");
    private ImageView logo = new ImageView(new Image("file:chat.png")); // Replace with your image

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("Connecting to server...");
            socket = new Socket("localhost", 7777);
            System.out.println("Connected!");

            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream());

            setupUI(primaryStage);
            setupEventHandlers();
            startReadingThread();

        } catch (Exception e) {
            showAlert("Connection Error", "Could not connect to server: " + e.getMessage());
            Platform.exit();
        }
    }

    private void setupUI(Stage primaryStage) {
        // 1. Configure Components
        logo.setFitHeight(60);
        logo.setPreserveRatio(true);
        
        Label header = new Label("Chat Client");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        header.setTextFill(Color.web("#2A5058"));
        
        messageArea.setEditable(false);
        messageArea.setWrapText(true);
        messageArea.setStyle("-fx-control-inner-background: #F5F5F5; -fx-font-size: 14px;");
        
        messageInput.setPromptText("Type your message here...");
        messageInput.setStyle("-fx-font-size: 14px;");
        
        sendButton.setStyle("-fx-base: #3C7FB1; -fx-text-fill: white; -fx-font-weight: bold;");
        sendButton.setPrefWidth(100);

        // 2. Create Layout
        HBox headerBox = new HBox(10, logo, header);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(15));
        headerBox.setStyle("-fx-background-color: linear-gradient(to right, #ECE9E6, #FFFFFF);");

        HBox inputBox = new HBox(10, messageInput, sendButton);
        inputBox.setPadding(new Insets(10));
        inputBox.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setTop(headerBox);
        root.setCenter(messageArea);
        root.setBottom(inputBox);
        root.setStyle("-fx-background-color: #FAFAFA;");

        // 3. Setup Scene and Stage
        Scene scene = new Scene(root, 600, 500);
        primaryStage.setTitle("Modern Chat Client");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    private void setupEventHandlers() {
        // Send message on button click
        sendButton.setOnAction(e -> sendMessage());
        
        // Send message on Enter key
        messageInput.setOnAction(e -> sendMessage());
    }

    private void sendMessage() {
        String content = messageInput.getText().trim();
        if (!content.isEmpty()) {
            messageArea.appendText("You: " + content + "\n");
            out.println(content);
            out.flush();
            messageInput.clear();
        }
        messageInput.requestFocus();
    }

    private void startReadingThread() {
        Thread readerThread = new Thread(() -> {
            try {
                while (true) {
                    String msg = br.readLine();
                    if (msg == null || msg.equalsIgnoreCase("exit")) {
                        Platform.runLater(() -> {
                            showAlert("Chat Ended", "Server terminated the connection");
                            messageInput.setDisable(true);
                            sendButton.setDisable(true);
                        });
                        break;
                    }
                    
                    Platform.runLater(() -> 
                        messageArea.appendText("Server: " + msg + "\n")
                    );
                }
            } catch (IOException e) {
                Platform.runLater(() -> 
                    showAlert("Connection Error", "Lost connection to server")
                );
            }
        });
        readerThread.setDaemon(true);
        readerThread.start();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        try {
            if (out != null) out.close();
            if (br != null) br.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}