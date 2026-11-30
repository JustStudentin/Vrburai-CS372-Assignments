// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.ui;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameManager;
import edu.uj.cs372.project.service.VideoGameValidator;
import edu.uj.cs372.project.persistence.VideoGamePersistence;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

public class VideoGameApp extends Application
{
    // Application services
    private final VideoGameManager manager =
        new VideoGameManager();

    private final VideoGamePersistence persistence =
        new VideoGamePersistence();

    // Available genres
    private static final String[] GENRES =
    {
        "RPG",
        "Action-Adventure",
        "Shooter",
        "Sandbox",
        "Metroidvania",
        "Platformer",
        "Simulation",
        "Strategy",
        "Puzzle",
        "Other"
    };

    // Display controls
    private ListView<VideoGame> gameListView;
    private Label gameDetailsLabel;

    // Input controls
    private TextField titleField;
    private TextField developerField;
    private ComboBox<String> genreBox;
    private TextField platformField;
    private TextField yearField;
    private CheckBox completedCheckBox;
    private TextField ratingField;

    // Filter control
    private ComboBox<String> filterGenreBox;

    @Override
    public void start(Stage primaryStage)
    {
        loadSampleGames();
        initializeControls();
        configureGameList();
        refreshGameList();

        Label titleLabel = new Label("Video Game Library");

        Button addGameButton = new Button("Add Game");
        addGameButton.setOnAction(event -> handleAddGame());

        Button removeGameButton =
            new Button("Remove Selected Game");
        removeGameButton.setOnAction(event -> handleRemoveGame());

        VBox layout = new VBox(15);

        layout.getChildren().addAll(
            titleLabel,
            gameListView,
            gameDetailsLabel,
            createFilterLayout(),
            createInputGrid(),
            addGameButton,
            removeGameButton,
            createPersistenceLayout()
        );

        Scene scene = new Scene(layout, 700, 700);

        primaryStage.setTitle("Video Game Library Manager");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Initialize the application's controls
    private void initializeControls()
    {
        gameListView = new ListView<>();

        gameDetailsLabel =
            new Label("Select a game to view its details.");
        gameDetailsLabel.setWrapText(true);

        titleField = new TextField();
        titleField.setPromptText("Enter game title");

        developerField = new TextField();
        developerField.setPromptText("Enter developer");

        genreBox = new ComboBox<>();
        genreBox.getItems().addAll(GENRES);
        genreBox.setPromptText("Select a genre");

        platformField = new TextField();
        platformField.setPromptText("Enter platform");

        yearField = new TextField();
        yearField.setPromptText("Enter release year");

        completedCheckBox = new CheckBox("Completed");

        ratingField = new TextField();
        ratingField.setPromptText("Enter rating (0-10)");

        filterGenreBox = new ComboBox<>();
        filterGenreBox.getItems().addAll(GENRES);
        filterGenreBox.setPromptText("Select genre to filter");
    }

    // Configure the list display and selection behavior
    private void configureGameList()
    {
        gameListView.setCellFactory(listView ->
            new ListCell<VideoGame>()
            {
                @Override
                protected void updateItem(
                    VideoGame game, boolean empty)
                {
                    super.updateItem(game, empty);

                    if (empty || game == null)
                    {
                        setText(null);
                    }
                    else
                    {
                        String completionStatus =
                            game.isCompleted()
                            ? "Completed" : "Not Completed";

                        setText(
                            game.getTitle() +
                            " | " + game.getGenre() +
                            " | " + game.getPlatform() +
                            " | Rating: " +
                            game.getRating() + "/10" +
                            " | " + completionStatus
                        );
                    }
                }
            }
        );

        gameListView.getSelectionModel()
            .selectedItemProperty()
            .addListener(
                (observable, oldGame, selectedGame) ->
                    displayGameDetails(selectedGame)
            );
    }

    // Display information about the selected game
    private void displayGameDetails(VideoGame game)
    {
        if (game == null)
        {
            gameDetailsLabel.setText(
                "Select a game to view its details."
            );
        }
        else
        {
            gameDetailsLabel.setText(
                "Title: " + game.getTitle() +
                "\nDeveloper: " + game.getDeveloper() +
                "\nGenre: " + game.getGenre() +
                "\nPlatform: " + game.getPlatform() +
                "\nRelease Year: " + game.getReleaseYear() +
                "\nCompleted: " +
                    (game.isCompleted() ? "Yes" : "No") +
                "\nRating: " + game.getRating() + "/10"
            );
        }
    }

    // Construct the input form
    private GridPane createInputGrid()
    {
        GridPane inputGrid = new GridPane();

        inputGrid.setHgap(10);
        inputGrid.setVgap(10);

        inputGrid.add(new Label("Title:"), 0, 0);
        inputGrid.add(titleField, 1, 0);

        inputGrid.add(new Label("Developer:"), 0, 1);
        inputGrid.add(developerField, 1, 1);

        inputGrid.add(new Label("Genre:"), 0, 2);
        inputGrid.add(genreBox, 1, 2);

        inputGrid.add(new Label("Platform:"), 0, 3);
        inputGrid.add(platformField, 1, 3);

        inputGrid.add(new Label("Release Year:"), 0, 4);
        inputGrid.add(yearField, 1, 4);

        inputGrid.add(new Label("Completed:"), 0, 5);
        inputGrid.add(completedCheckBox, 1, 5);

        inputGrid.add(new Label("Rating:"), 0, 6);
        inputGrid.add(ratingField, 1, 6);

        return inputGrid;
    }

    // Construct the filter controls
    private HBox createFilterLayout()
    {
        Button filterButton = new Button("Filter by Genre");
        filterButton.setOnAction(event -> handleFilter());

        Button showAllButton = new Button("Show All Games");
        showAllButton.setOnAction(event -> refreshGameList());

        HBox filterLayout = new HBox(10);

        filterLayout.getChildren().addAll(
            filterGenreBox,
            filterButton,
            showAllButton
        );

        return filterLayout;
    }

    // Construct the persistence controls
    private HBox createPersistenceLayout()
    {
        Button saveButton = new Button("Save Library");
        saveButton.setOnAction(event -> handleSave());

        Button loadButton = new Button("Load Library");
        loadButton.setOnAction(event -> handleLoad());

        HBox persistenceLayout = new HBox(10);

        persistenceLayout.getChildren().addAll(
            saveButton,
            loadButton
        );

        return persistenceLayout;
    }

    // Retrieve and validate information from the input form
    private VideoGame createGameFromInput()
    {
        String gameTitle = titleField.getText().trim();
        String developer = developerField.getText().trim();
        String genre = genreBox.getValue();
        String platform = platformField.getText().trim();
        String yearText = yearField.getText().trim();
        String ratingText = ratingField.getText().trim();

        boolean completed = completedCheckBox.isSelected();

        VideoGameValidator.validateText(gameTitle, "Title");
        VideoGameValidator.validateText(developer, "Developer");
        VideoGameValidator.validateText(genre, "Genre");
        VideoGameValidator.validateText(platform, "Platform");

        if (yearText.isEmpty() || ratingText.isEmpty())
        {
            throw new IllegalArgumentException(
                "Release year and rating cannot be empty."
            );
        }

        int releaseYear = Integer.parseInt(yearText);
        double rating = Double.parseDouble(ratingText);

        return new VideoGame(
            manager.getNextGameId(),
            gameTitle,
            developer,
            genre,
            platform,
            releaseYear,
            completed,
            rating
        );
    }

    // Add a game to the library
    private void handleAddGame()
    {
        try
        {
            VideoGame newGame = createGameFromInput();

            manager.addGame(newGame);

            refreshGameList();
            clearInputFields();

            System.out.println("Game added successfully!");
        }
        catch (NumberFormatException e)
        {
            showAlert(
                Alert.AlertType.ERROR,
                "Invalid Input",
                "Invalid Number",
                "Release year must be a whole number, " +
                "and rating must be a valid number."
            );
        }
        catch (IllegalArgumentException e)
        {
            showAlert(
                Alert.AlertType.ERROR,
                "Invalid Input",
                "Invalid Game Information",
                e.getMessage()
            );
        }
    }

    // Remove the selected game
    private void handleRemoveGame()
    {
        VideoGame selectedGame = gameListView
            .getSelectionModel()
            .getSelectedItem();

        if (selectedGame == null)
        {
            showAlert(
                Alert.AlertType.WARNING,
                "No Game Selected",
                "Selection Required",
                "Please select a game from the list " +
                "before removing it."
            );

            return;
        }

        manager.removeGame(selectedGame.getGameId());

        refreshGameList();

        System.out.println(
            "Removed game: " + selectedGame.getTitle()
        );
    }

    // Filter the displayed library by genre
    private void handleFilter()
    {
        String selectedGenre = filterGenreBox.getValue();

        if (selectedGenre == null)
        {
            showAlert(
                Alert.AlertType.WARNING,
                "No Genre Selected",
                "Selection Required",
                "Please select a genre before filtering."
            );

            return;
        }

        gameListView.getItems().setAll(
            manager.filterByGenre(selectedGenre)
        );
    }

    // Save the entire library
    private void handleSave()
    {
        try
        {
            persistence.saveGames(manager.getAllGames());

            showAlert(
                Alert.AlertType.INFORMATION,
                "Save Successful",
                "Library Saved",
                "Your video game library was saved to games.txt."
            );
        }
        catch (IOException |
               IllegalArgumentException |
               SecurityException e)
        {
            showAlert(
                Alert.AlertType.ERROR,
                "Save Failed",
                "Unable to Save Library",
                e.getMessage()
            );
        }
    }

    // Load a previously saved library
    private void handleLoad()
    {
        try
        {
            manager.replaceAllGames(persistence.loadGames());

            refreshGameList();
            gameListView.getSelectionModel().clearSelection();

            showAlert(
                Alert.AlertType.INFORMATION,
                "Load Successful",
                "Library Loaded",
                manager.getTotalGameCount() +
                " games were successfully loaded."
            );
        }
        catch (NoSuchFileException e)
        {
            showAlert(
                Alert.AlertType.WARNING,
                "File Not Found",
                "No Saved Library Found",
                "Save your library before attempting to load it."
            );
        }
        catch (IOException |
               IllegalArgumentException |
               SecurityException e)
        {
            showAlert(
                Alert.AlertType.ERROR,
                "Load Failed",
                "Unable to Load Library",
                e.getMessage() +
                "\n\nYour current library has not been replaced."
            );
        }
    }

    // Refresh the displayed collection
    private void refreshGameList()
    {
        gameListView.getItems().setAll(manager.getAllGames());
        filterGenreBox.setValue(null);
    }

    // Clear the input form after adding a game
    private void clearInputFields()
    {
        titleField.clear();
        developerField.clear();
        genreBox.setValue(null);
        platformField.clear();
        yearField.clear();
        completedCheckBox.setSelected(false);
        ratingField.clear();
    }

    // Display a reusable alert
    private void showAlert(
        Alert.AlertType type,
        String title,
        String header,
        String message)
    {
        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // Populate the initial library
    private void loadSampleGames()
    {
        manager.addGame(new VideoGame(1, "Final Fantasy X",
            "Square Enix", "RPG", "PlayStation 2",
            2001, true, 9.5));

        manager.addGame(new VideoGame(2,
            "The Legend of Zelda: Breath of the Wild",
            "Nintendo", "Action-Adventure", "Nintendo Switch",
            2017, false, 9.8));

        manager.addGame(new VideoGame(3, "Overwatch 2",
            "Blizzard Entertainment", "Shooter", "PC",
            2022, false, 8.5));

        manager.addGame(new VideoGame(4, "Minecraft",
            "Mojang Studios", "Sandbox", "PC",
            2011, true, 9.0));

        manager.addGame(new VideoGame(5,
            "The Witcher 3: Wild Hunt",
            "CD Projekt Red", "RPG", "PC",
            2015, true, 9.7));

        manager.addGame(new VideoGame(6, "Hollow Knight",
            "Team Cherry", "Metroidvania", "PC",
            2017, false, 9.2));

        manager.addGame(new VideoGame(7, "Celeste",
            "Matt Makes Games", "Platformer", "PC",
            2018, true, 9.3));

        manager.addGame(new VideoGame(8, "Stardew Valley",
            "ConcernedApe", "Simulation", "PC",
            2016, false, 9.1));
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
