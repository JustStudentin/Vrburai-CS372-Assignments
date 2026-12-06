package edu.uj.cs372.project.persistence;

import edu.uj.cs372.project.model.VideoGame;
import java.io.IOException;
import java.util.List;

// Defines the required behaviors for game storage
public interface GameRepository
{
    void saveGames(List<VideoGame> games) throws IOException;

    List<VideoGame> loadGames() throws IOException;
}