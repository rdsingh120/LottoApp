package lab6_ripudaman_singh;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashSet;
import java.util.Set;

public class LottoApp extends Application {

    private TextArea resultArea;
    private TextField minField, maxField, quantityField;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        Label minLabel = new Label("Min number:");
        minField = new TextField();

        Label maxLabel = new Label("Max number:");
        maxField = new TextField();

        Label quantityLabel = new Label("Quantity of balls:");
        quantityField = new TextField();

        Button generateButton = new Button("Generate Lotto Numbers");
        resultArea = new TextArea();
        resultArea.setEditable(false);

        generateButton.setOnAction(e -> {
            resultArea.clear();
            int min = Integer.parseInt(minField.getText());
            int max = Integer.parseInt(maxField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            for (int i = 1; i <= 5; i++) {
                int runId = i;
                new Thread(() -> {
                    try {
                        Set<Integer> numbers = new HashSet<>();
                        SecureRandom random = new SecureRandom();
                        while (numbers.size() < quantity) {
                            int num = random.nextInt(max - min + 1) + min;
                            numbers.add(num);
                        }
                        String result = numbers.toString().replaceAll("[\\[\\]]", "");
                        saveToDatabase(result);
                        Platform.runLater(() -> resultArea.appendText("Run " + runId + " → " + result + "\n"));
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }).start();
            }
        });

        VBox root = new VBox(10, minLabel, minField, maxLabel, maxField, quantityLabel, quantityField, generateButton, resultArea);
        root.setStyle("-fx-padding: 20");
        stage.setScene(new Scene(root, 400, 400));
        stage.setTitle("Lab6_Ripudaman_Singh");
        stage.show();
    }

    private void saveToDatabase(String result) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO lotto_results (numbers) VALUES (?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, result);
            stmt.executeUpdate();
        }
    }
}
