import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;

public class AutocompleteFX extends Application {

    private AutoCompleteSystem system = new AutoCompleteSystem();

    @Override
    public void start(Stage stage) {

        loadDictionary();

        /* ---------- ROOT BACKGROUND ---------- */
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(60));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #0f2027, #203a43, #2c5364);"
        );

        /* ---------- TEXT ---------- */
        Label small = new Label("Welcome");
        small.setTextFill(Color.LIGHTGRAY);
        small.setFont(Font.font(16));

        Label big = new Label("Welcome");
        big.setTextFill(Color.WHITE);
        big.setFont(Font.font("Arial", 36));

        /* ---------- SEARCH BAR ---------- */
        TextField searchBar = new TextField();
        searchBar.setPromptText("Ask me anything...");
        searchBar.setPrefWidth(420);
        searchBar.setPrefHeight(48);
        searchBar.setStyle(
                "-fx-background-color: #1e1e1e;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #7f5af0;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: #aaaaaa;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 0 18;"
        );

        /* ---------- SUGGESTIONS ---------- */
        ListView<String> suggestions = new ListView<>();
        suggestions.setPrefWidth(420);
        suggestions.setMaxHeight(200);
        suggestions.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #7f5af0;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );

        suggestions.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle(
                            "-fx-padding: 10 15;" +
                                    "-fx-font-size: 13;"
                    );
                }
            }
        });

        /* ---------- AUTOCOMPLETE LOGIC ---------- */
        searchBar.textProperty().addListener((obs, old, text) -> {
            suggestions.getItems().clear();
            if (text == null || text.isEmpty()) return;

            String input = text.toLowerCase();

            if (!input.contains(" ")) {
                system.autocomplete(input).stream()
                        .limit(6)
                        .forEach(suggestions.getItems()::add);
            } else {
                int i = input.lastIndexOf(" ");
                String prefix = input.substring(0, i + 1);
                String last = input.substring(i + 1);

                if (!last.isEmpty()) {
                    system.autocomplete(last).stream()
                            .limit(6)
                            .forEach(w ->
                                    suggestions.getItems().add(prefix + w));
                }
            }
        });

        /* ---------- SELECTION ---------- */
        suggestions.setOnMouseClicked(e -> select(searchBar, suggestions));
        suggestions.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                select(searchBar, suggestions);
            }
        });

        searchBar.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DOWN &&
                    !suggestions.getItems().isEmpty()) {
                suggestions.requestFocus();
                suggestions.getSelectionModel().selectFirst();
            }
        });

        root.getChildren().addAll(
                small,
                big,
                searchBar,
                suggestions
        );

        Scene scene = new Scene(root, 700, 600);
        stage.setTitle("AutocompleteSystem – Sai Raj");
        stage.setScene(scene);
        stage.show();
    }

    private void select(TextField bar, ListView<String> list) {
        String s = list.getSelectionModel().getSelectedItem();
        if (s != null) {
            bar.setText(s);
            bar.positionCaret(s.length());
            list.getItems().clear();
        }
    }

    private void loadDictionary() {
        try (BufferedReader br = new BufferedReader(
                new FileReader("C:/Users/saira/Downloads/dictionary.txt"))) {

            String w;
            while ((w = br.readLine()) != null) {
                system.insert(w.toLowerCase().trim());
            }
        } catch (Exception e) {
            System.out.println("Dictionary load error");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
