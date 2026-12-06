package edu.uj.cs372.project.service;

import edu.uj.cs372.project.model.VideoGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.Comparator;
import java.util.Locale;

public class VideoGameManager
{
    //Collection to store video games
    private Map<Integer, VideoGame> gameLibrary;

    //Constructor
    public VideoGameManager()
    {
        gameLibrary = new HashMap<>();
    }

    //Add a new game to the library
    public void addGame(VideoGame game)
    {
        VideoGameValidator.validateGame(game);

        if (!gameLibrary.containsKey(game.getGameId()))
        {
            gameLibrary.put(game.getGameId(), game);
        }

        else
        {
            System.out.println("Game with ID " + game.getGameId() + " already exists.");
        }
    }

    //Update an existing game in the library
    public void updateGame(VideoGame game)
    {
        VideoGameValidator.validateGame(game);

        if (!gameLibrary.containsKey(game.getGameId()))
        {
            throw new IllegalArgumentException(
                "Game with ID " + game.getGameId() + " does not exist."
            );
        }

        gameLibrary.put(game.getGameId(), game);
    }

    //Toggle the completion status of an existing game
    public void toggleCompleted(int gameId)
    {
        VideoGame game = getGame(gameId);

        if (game == null)
        {
            throw new IllegalArgumentException(
                "Game with ID " + gameId + " does not exist."
            );
        }

        VideoGame updatedGame = new VideoGame(
            game.getGameId(),
            game.getTitle(),
            game.getDeveloper(),
            game.getGenre(),
            game.getPlatform(),
            game.getReleaseYear(),
            !game.isCompleted(),
            game.getRating()
        );

        updateGame(updatedGame);
    }

    //Check whether a game ID already exists
    public boolean containsGame(int gameId)
    {
       return gameLibrary.containsKey(gameId);
    }

    //Generate the next available game ID
    public int getNextGameId()
    {
        int nextId = 1;

        while (gameLibrary.containsKey(nextId))
        {
            nextId++;
        }

        return nextId;
    }

    //Remove a game from the library by its ID
    public void removeGame(int gameId)
    {
        gameLibrary.remove(gameId);
    }

    //Get a game by its ID
    public VideoGame getGame(int gameId)
    {
        return gameLibrary.get(gameId);
    }

    //Get all games in the library
    public List<VideoGame> getAllGames()
    {
        return new ArrayList<>(gameLibrary.values());
    }

    // Filter games by genre
    public List<VideoGame> filterByGenre(String genre)
    {
        return filterGames(
            game -> game.getGenre().equalsIgnoreCase(genre)
        );
    }

    //Search for games containing the supplied title
    public List<VideoGame> searchByTitle(String title)
    {
        if (title == null || title.isBlank())
        {
            return getAllGames();
        }

        String searchTerm = title.trim().toLowerCase(Locale.ROOT);

        return filterGames(
            game -> game.getTitle()
                        .toLowerCase(Locale.ROOT)
                        .contains(searchTerm)
        );
    }

    //Filter games by their completion status
    public List<VideoGame> filterByCompletion(boolean completed)
    {
        return filterGames(
            game -> game.isCompleted() == completed
        );
    }

    //Search and filter games using multiple criteria
    public List<VideoGame> searchGames(
        String title,
        String genre,
        String platform,
        Boolean completed)
    {
        String searchTerm = title == null
            ? ""
            : title.trim().toLowerCase(Locale.ROOT);

        return filterGames(game ->
            game.getTitle()
                .toLowerCase(Locale.ROOT)
                .contains(searchTerm)

            && (genre == null
                || genre.isBlank()
                || game.getGenre().equalsIgnoreCase(genre))

            && (platform == null
                || platform.isBlank()
                || game.getPlatform().equalsIgnoreCase(platform))

            && (completed == null
                || game.isCompleted() == completed)
        );
    }

    //Retrieve all games in a specified order
    public List<VideoGame> getSortedGames(
        Comparator<VideoGame> comparator)
    {
        List<VideoGame> sortedGames = getAllGames();

        sortedGames.sort(comparator);

        return sortedGames;
    }

    //Get the total number of games in the library
    public int getTotalGameCount()
    {
        return gameLibrary.size();
    }

    //Display all games in the library
    public void displayAllGames()
    {
        for (VideoGame game : gameLibrary.values())
        {
            System.out.println(game);
        }
    }

    // Filter games by platform
    public List<VideoGame> filterByPlatform(String platform)
    {
        return filterGames(
            game -> game.getPlatform().equalsIgnoreCase(platform)
        );
    }

    public int getCompletedGameCount()
    {
        int completedCount = 0;

        for (VideoGame game : gameLibrary.values())
        {
            if (game.isCompleted())
            {
                completedCount++;
            }
        }

        return completedCount;
    }

    //Get the number of uncompleted games
    public int getUncompletedGameCount()
    {
        return getTotalGameCount() - getCompletedGameCount();
    }

    //Calculate the average rating of all games
    public double getAverageRating()
    {
        if (gameLibrary.isEmpty())
        {
            return 0.0;
        }

        double totalRating = 0.0;

        for (VideoGame game : gameLibrary.values())
        {
            totalRating += game.getRating();
        }

        return totalRating / gameLibrary.size();
    }

    //Calculate the percentage of completed games
    public double getCompletionPercentage()
    {
        if (gameLibrary.isEmpty())
        {
            return 0.0;
        }

        return (getCompletedGameCount() * 100.0)
                / getTotalGameCount();
    }

    public void replaceAllGames(List<VideoGame> games)
    {
        Map<Integer, VideoGame> replacementLibrary = new HashMap<>();

        for (VideoGame game : games)
        {
            VideoGameValidator.validateGame(game);
            
            if (replacementLibrary.putIfAbsent(
                    game.getGameId(), game) != null)
            {
                throw new IllegalArgumentException(
                    "Duplicate game ID: " + game.getGameId()
                );
            }
        }

        gameLibrary = replacementLibrary;
    }

    // Filter games using a supplied condition
    private List<VideoGame> filterGames(Predicate<VideoGame> condition)
    {
        List<VideoGame> filteredGames = new ArrayList<>();

        for (VideoGame game : gameLibrary.values())
        {
            if (condition.test(game))
            {
                filteredGames.add(game);
            }
        }

        return filteredGames;
    }
}