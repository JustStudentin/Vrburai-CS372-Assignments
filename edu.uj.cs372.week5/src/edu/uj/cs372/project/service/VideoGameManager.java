package edu.uj.cs372.project.service;

import edu.uj.cs372.project.model.VideoGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public List<VideoGame> filterByGenre(String genre)
    {
        List<VideoGame> filteredGames = new ArrayList<>();

        for (VideoGame game : gameLibrary.values())
        {
            if (game.getGenre().equalsIgnoreCase(genre))
            {
                filteredGames.add(game);
            }
        }

        return filteredGames;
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

    //Filter games by platform
    public List<VideoGame> filterByPlatform(String platform)
    {
        List<VideoGame> filteredGames = new ArrayList<>();

        for (VideoGame game : gameLibrary.values())
        {
            if (game.getPlatform().equalsIgnoreCase(platform))
            {
                filteredGames.add(game);
            }
        }

        return filteredGames;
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
}