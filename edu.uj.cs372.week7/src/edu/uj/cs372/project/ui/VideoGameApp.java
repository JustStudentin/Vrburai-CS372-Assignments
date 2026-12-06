// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.ui;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameManager;
import edu.uj.cs372.project.service.VideoGameValidator;
import edu.uj.cs372.project.persistence.VideoGamePersistence;
import edu.uj.cs372.project.service.LibraryService;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ButtonType;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.layout.Priority;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

import javax.swing.text.html.ListView;

public class VideoGameApp extends Application
{
    // Application services
    private final VideoGameManager manager =
        new VideoGameManager();

    private final LibraryService libraryService =
        new LibraryService(
            manager,
            new VideoGamePersistence()
        );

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
    private TableView<VideoGame> gameListView;
    private Label statusLabel;
    private Label gameDetailsLabel;

    // Input controls
    private TextField titleField;
    private TextField developerField;
    private ComboBox<String> genreBox;
    private TextField platformField;
    private TextField yearField;
    private CheckBox completedCheckBox;
    private TextField ratingField;

    //Search and filtering controls
    private TextField searchField;
    private ComboBox<String> filterPlatformBox;
    private ComboBox<String> filterCompletionBox;
    private ComboBox<String> filterGenreBox;

    //Collection statistics
    private Label totalGamesLabel;
    private Label completedGamesLabel;
    private Label uncompletedGamesLabel;
    private Label averageRatingLabel;
    private Label completionPercentageLabel;

    //Filtered collection information
    private Label resultsLabel;

    @Override
    public void start(Stage primaryStage)
    {
        loadSampleGames();

        initializeControls();
        configureGameList();
        refreshGameList();

        //Application heading
        Label titleLabel = new Label(
            "Video Game Library Manager"
        );

        titleLabel.getStyleClass().add("app-title");

        //Game management buttons
        Button addGameButton = new Button("Add Game");

        addGameButton.setOnAction(
            event -> handleAddGame()
        );

        Button updateGameButton =
            new Button("Update Selected Game");

        updateGameButton.setOnAction(
            event -> handleUpdateGame()
        );

        Button removeGameButton =
            new Button("Remove Selected Game");

        removeGameButton.setOnAction(
            event -> handleRemoveGame()
        );

        Button toggleCompletedButton =
            new Button("Toggle Completion");

        toggleCompletedButton.setOnAction(
            event -> handleToggleCompleted()
        );

        Button clearButton = new Button("Clear Form");

        clearButton.setOnAction(
            event -> clearInputFields()
        );

        addGameButton.getStyleClass()
            .add("primary-button");

        updateGameButton.getStyleClass()
            .add("primary-button");

        removeGameButton.getStyleClass()
            .add("danger-button");

        toggleCompletedButton.getStyleClass()
            .add("success-button");

        //Collection management controls
        HBox collectionButtons = new HBox(
            10,
            toggleCompletedButton,
            removeGameButton
        );

        //Left side of the application
        VBox libraryLayout = new VBox(
            10,
            createFilterLayout(),
            gameListView,
            collectionButtons,
            createPersistenceLayout()
        );

        VBox.setVgrow(
            gameListView,
            Priority.ALWAYS
        );

        HBox.setHgrow(
            libraryLayout,
            Priority.ALWAYS
        );

        //Right side of the application
        Label formHeading = new Label("Game Information");

        formHeading.getStyleClass().add("section-heading");
        addGameButton.setMaxWidth(Double.MAX_VALUE);
        updateGameButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);

        VBox formLayout = new VBox(
            12,
            formHeading,
            createInputGrid(),
            addGameButton,
            updateGameButton,
            clearButton,
            gameDetailsLabel
        );

        formLayout.getStyleClass().add("form-panel");

        formLayout.setPrefWidth(330);
        formLayout.setMinWidth(310);

        //Combine both sides
        HBox contentLayout = new HBox(
            20,
            libraryLayout,
            formLayout
        );

        VBox layout = new VBox(
            15,
            titleLabel,
            createStatisticsLayout(),
            contentLayout,
            statusLabel
        );

        layout.setPadding(new Insets(20));

        VBox.setVgrow(
            contentLayout,
            Priority.ALWAYS
        );

        Scene scene = new Scene(
            layout,
            1150,
            700
        );

        //Load the application stylesheet
        scene.getStylesheets().add(
            getClass()
                .getResource("/styles.css")
                .toExternalForm()
        );

        primaryStage.setTitle(
            "Video Game Library Manager"
        );

        primaryStage.setMinWidth(950);
        primaryStage.setMinHeight(650);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Initialize the application's controls
    private void initializeControls()
    {
        gameListView = new TableView<>();

        gameListView.setPlaceholder(
            new Label("No matching video games found.")
        );

        statusLabel = new Label("Ready");
        statusLabel.getStyleClass().add("status-bar");

        statusLabel.setMaxWidth(Double.MAX_VALUE);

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

        //Title search
        searchField = new TextField();

        searchField.setPromptText("Search by title...");

        //Platform filter
        filterPlatformBox = new ComboBox<>();

        filterPlatformBox.setPromptText("All Platforms");

        //Completion filter
        filterCompletionBox = new ComboBox<>();

        filterCompletionBox.getItems().addAll(
            "All Games",
            "Completed",
            "Uncompleted"
        );

        filterCompletionBox.setValue("All Games");

        //Collection statistics
        totalGamesLabel = new Label();
        completedGamesLabel = new Label();
        uncompletedGamesLabel = new Label();
        averageRatingLabel = new Label();
        completionPercentageLabel = new Label();

        completedGamesLabel.getStyleClass()
        .add("completed-stat");

        uncompletedGamesLabel.getStyleClass()
            .add("uncompleted-stat");

        completionPercentageLabel.getStyleClass()
            .add("completion-stat");

        //Search results
        resultsLabel = new Label();
        resultsLabel.getStyleClass().add("secondary-label");
    }

    //Configure the table display and selection behavior
    private void configureGameList()
    {
        TableColumn<VideoGame, String> titleColumn =
            new TableColumn<>("Title");

        titleColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getTitle()
            )
        );

        titleColumn.setPrefWidth(230);

        TableColumn<VideoGame, String> genreColumn =
            new TableColumn<>("Genre");

        genreColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getGenre()
            )
        );

        genreColumn.setPrefWidth(120);

        TableColumn<VideoGame, String> platformColumn =
            new TableColumn<>("Platform");

        platformColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getPlatform()
            )
        );

        platformColumn.setPrefWidth(130);

        TableColumn<VideoGame, Integer> yearColumn =
            new TableColumn<>("Year");

        yearColumn.setCellValueFactory(data ->
            new ReadOnlyObjectWrapper<>(
                data.getValue().getReleaseYear()
            )
        );

        yearColumn.setPrefWidth(70);

        TableColumn<VideoGame, Double> ratingColumn =
            new TableColumn<>("Rating");

        ratingColumn.setCellValueFactory(data ->
            new ReadOnlyObjectWrapper<>(
                data.getValue().getRating()
            )
        );

        ratingColumn.setPrefWidth(70);

        TableColumn<VideoGame, String> completedColumn =
            new TableColumn<>("Completed");

        completedColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().isCompleted()
                    ? "Yes" : "No"
            )
        );

        completedColumn.setPrefWidth(100);

        gameListView.getColumns().add(titleColumn);
        gameListView.getColumns().add(genreColumn);
        gameListView.getColumns().add(platformColumn);
        gameListView.getColumns().add(yearColumn);
        gameListView.getColumns().add(ratingColumn);
        gameListView.getColumns().add(completedColumn);

        gameListView.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        gameListView.getSelectionModel()
            .selectedItemProperty()
            .addListener(
                (observable, oldGame, selectedGame) ->
                {
                    displayGameDetails(selectedGame);

                    if (selectedGame != null)
                    {
                        populateInputFields(selectedGame);
                    }
                }
            );

        gameListView.getSortOrder().add(titleColumn);
    }

    //Update available platforms based on the library
    private void refreshPlatformOptions()
    {
        String selectedPlatform =
            filterPlatformBox.getValue();

        Set<String> platforms = new TreeSet<>(
            String.CASE_INSENSITIVE_ORDER
        );

        for (VideoGame game : manager.getAllGames())
        {
            platforms.add(game.getPlatform());
        }

        filterPlatformBox.getItems().setAll(platforms);

        String matchingPlatform = null;

        if (selectedPlatform != null)
        {
            for (String platform : platforms)
            {
                if (platform.equalsIgnoreCase(selectedPlatform))
                {
                    matchingPlatform = platform;
                    break;
                }
            }
        }

        filterPlatformBox.setValue(matchingPlatform);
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

    //Populate the input form with the selected game
    private void populateInputFields(VideoGame game)
    {
        titleField.setText(game.getTitle());

        developerField.setText(game.getDeveloper());

        genreBox.setValue(game.getGenre());

        platformField.setText(game.getPlatform());

        yearField.setText(
            String.valueOf(game.getReleaseYear())
        );

        completedCheckBox.setSelected(
            game.isCompleted()
        );

        ratingField.setText(
            String.valueOf(game.getRating())
        );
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

    //Create the search and filtering controls
    private VBox createFilterLayout()
    {
        Label searchLabel = new Label("Search Library");

        searchLabel.setStyle(
            "-fx-font-weight: bold;"
        );

        filterGenreBox.setPromptText("All Genres");

        filterGenreBox.setMaxWidth(Double.MAX_VALUE);
        filterPlatformBox.setMaxWidth(Double.MAX_VALUE);
        filterCompletionBox.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
            filterGenreBox,
            Priority.ALWAYS
        );

        HBox.setHgrow(
            filterPlatformBox,
            Priority.ALWAYS
        );

        HBox.setHgrow(
            filterCompletionBox,
            Priority.ALWAYS
        );

        //Update results when the user types
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) ->
                handleFilter()
        );

        //Update results when filters change
        filterGenreBox.setOnAction(
            event -> handleFilter()
        );

        filterPlatformBox.setOnAction(
            event -> handleFilter()
        );

        filterCompletionBox.setOnAction(
            event -> handleFilter()
        );

        Button resetButton = new Button("Reset Filters");

        resetButton.setOnAction(
            event -> resetFilters()
        );

        HBox filterRow = new HBox(
            10,
            filterGenreBox,
            filterPlatformBox,
            filterCompletionBox,
            resetButton
        );

        return new VBox(
            8,
            searchLabel,
            searchField,
            filterRow,
            resultsLabel
        );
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
    private VideoGame createGameFromInput(int gameId)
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
            gameId,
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
            VideoGame newGame = createGameFromInput(
                manager.getNextGameId()
            );

            manager.addGame(newGame);

            refreshGameList();
            clearInputFields();

            statusLabel.setText(
                "Added: " + newGame.getTitle()
            );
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

    //Update the selected game's information
    private void handleUpdateGame()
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
                "Please select a game to update."
            );

            return;
        }

        try
        {
            VideoGame updatedGame = createGameFromInput(
                selectedGame.getGameId()
            );

            manager.updateGame(updatedGame);

            refreshGameList();
            clearInputFields();

            statusLabel.setText(
                "Updated: " + updatedGame.getTitle()
            );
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
                "Unable to Update Game",
                e.getMessage()
            );
        }
    }

    //Toggle the selected game's completion status
    private void handleToggleCompleted()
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
                "Please select a game first."
            );

            return;
        }

        try
        {
            manager.toggleCompleted(
                selectedGame.getGameId()
            );

            VideoGame updatedGame = manager.getGame(
                selectedGame.getGameId()
            );

            refreshGameList();
            clearInputFields();

            statusLabel.setText(
                updatedGame.getTitle() + " marked as " +
                (updatedGame.isCompleted()
                    ? "completed."
                    : "uncompleted.")
            );
        }
        catch (IllegalArgumentException e)
        {
            showAlert(
                Alert.AlertType.ERROR,
                "Update Failed",
                "Unable to Change Completion Status",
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

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Removal");

        confirmation.setHeaderText(
            "Remove " + selectedGame.getTitle() + "?"
        );

        confirmation.setContentText(
            "Are you sure you want to remove this game " +
            "from your library?"
        );

        if (confirmation.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK)
        {
            return;
        }

        manager.removeGame(selectedGame.getGameId());

        refreshGameList();

        clearInputFields();

        statusLabel.setText(
            "Removed: " + selectedGame.getTitle()
        );
    }

    //Apply the current search and filter criteria
    private void handleFilter()
    {
        String title = searchField.getText();

        String genre = filterGenreBox.getValue();

        String platform = filterPlatformBox.getValue();

        String completion =
            filterCompletionBox.getValue();

        Boolean completed = null;

        if ("Completed".equals(completion))
        {
            completed = true;
        }
        else if ("Uncompleted".equals(completion))
        {
            completed = false;
        }

        List<VideoGame> filteredGames =
            manager.searchGames(
                title,
                genre,
                platform,
                completed
            );

        gameListView.getSelectionModel()
            .clearSelection();

        gameListView.getItems().setAll(filteredGames);

        gameListView.sort();

        resultsLabel.setText(
            "Showing " + filteredGames.size() +
            " of " + manager.getTotalGameCount() +
            " games"
        );
    }

    // Save the entire library
    private void handleSave()
    {
        try
        {
            libraryService.saveLibrary();

            showAlert(
                Alert.AlertType.INFORMATION,
                "Save Successful",
                "Library Saved",
                "Your video game library was saved to games.txt."
            );

            statusLabel.setText(
                "Library saved successfully. " +
                manager.getTotalGameCount() + " games saved."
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
            libraryService.loadLibrary();

            refreshGameList();

            clearInputFields();

            statusLabel.setText(
                "Library loaded successfully. " +
                manager.getTotalGameCount() + " games loaded."
            );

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

    //Refresh the collection and associated information
    private void refreshGameList()
    {
        refreshPlatformOptions();

        handleFilter();

        refreshStatistics();
    }

    //Create an individual statistics display
    private VBox createStatCard(
        String title,
        Label valueLabel)
    {
        Label heading = new Label(title);

        heading.getStyleClass().add("stat-heading");

        valueLabel.getStyleClass().add("stat-value");

        VBox card = new VBox(
            5,
            heading,
            valueLabel
        );

        card.setPadding(new Insets(12));

        card.getStyleClass().add("stat-card");

        card.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    //Create the collection statistics layout
    private HBox createStatisticsLayout()
    {
        return new HBox(
            10,

            createStatCard(
                "Total Games",
                totalGamesLabel
            ),

            createStatCard(
                "Completed",
                completedGamesLabel
            ),

            createStatCard(
                "Uncompleted",
                uncompletedGamesLabel
            ),

            createStatCard(
                "Average Rating",
                averageRatingLabel
            ),

            createStatCard(
                "Completion",
                completionPercentageLabel
            )
        );
    }

    //Update statistics based on the current library
    private void refreshStatistics()
    {
        totalGamesLabel.setText(
            String.valueOf(
                manager.getTotalGameCount()
            )
        );

        completedGamesLabel.setText(
            String.valueOf(
                manager.getCompletedGameCount()
            )
        );

        uncompletedGamesLabel.setText(
            String.valueOf(
                manager.getUncompletedGameCount()
            )
        );

        averageRatingLabel.setText(
            String.format(
                Locale.US,
                "%.1f / 10",
                manager.getAverageRating()
            )
        );

        completionPercentageLabel.setText(
            String.format(
                Locale.US,
                "%.1f%%",
                manager.getCompletionPercentage()
            )
        );
    }

    //Reset all search and filtering controls
    private void resetFilters()
    {
        searchField.clear();

        filterGenreBox.setValue(null);

        filterPlatformBox.setValue(null);

        filterCompletionBox.setValue("All Games");

        handleFilter();

        statusLabel.setText("Filters cleared.");
    }

    // Clear the input form after adding a game
    private void clearInputFields()
    {
        gameListView.getSelectionModel().clearSelection();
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
