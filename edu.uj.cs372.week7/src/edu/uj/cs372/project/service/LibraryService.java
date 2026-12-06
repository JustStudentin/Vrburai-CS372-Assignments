
// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.service;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.persistence.GameRepository;

import java.io.IOException;
import java.util.List;

public class LibraryService
{
    private final VideoGameManager manager;

    private final GameRepository repository;

    public LibraryService(
        VideoGameManager manager,
        GameRepository repository)
    {
        this.manager = manager;
        this.repository = repository;
    }

    //Save the current collection
    public void saveLibrary() throws IOException
    {
        repository.saveGames(
            manager.getAllGames()
        );
    }

    //Load and replace the current collection
    public void loadLibrary() throws IOException
    {
        List<VideoGame> loadedGames =
            repository.loadGames();

        manager.replaceAllGames(loadedGames);
    }
}
