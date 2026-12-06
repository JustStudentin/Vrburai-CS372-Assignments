
// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.tests;

import edu.uj.cs372.project.model.VideoGame;

import edu.uj.cs372.project.persistence.GameRepository;
import edu.uj.cs372.project.persistence.VideoGamePersistence;
import edu.uj.cs372.project.persistence.InMemoryGameRepository;

import edu.uj.cs372.project.service.VideoGameManager;
import edu.uj.cs372.project.service.LibraryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LibraryServiceTest
{
    @TempDir
    Path tempDirectory;

    private VideoGameManager manager;

    private VideoGame game1;
    private VideoGame game2;

    @BeforeEach
    void setUp()
    {
        manager = new VideoGameManager();

        game1 = new VideoGame(
            1, "Final Fantasy X", "Square Enix",
            "RPG", "PlayStation 2", 2001, true, 9.5
        );

        game2 = new VideoGame(
            2, "Overwatch 2", "Blizzard Entertainment",
            "Shooter", "PC", 2022, false, 8.5
        );
    }

    //Test the service using an in-memory repository
    @Test
    void libraryService_shouldWorkWithInMemoryRepository()
        throws IOException
    {
        GameRepository repository =
            new InMemoryGameRepository();

        verifyRepositoryBehavior(repository);
    }

    //Test the same service using a file repository
    @Test
    void libraryService_shouldWorkWithFileRepository()
        throws IOException
    {
        GameRepository repository =
            new VideoGamePersistence(
                tempDirectory.resolve("games.txt")
            );

        verifyRepositoryBehavior(repository);
    }

    //Verify unsuccessful loads preserve the current library
    @Test
    void loadLibrary_invalidFile_shouldPreserveCollection()
        throws IOException
    {
        Path testFile =
            tempDirectory.resolve("invalid-games.txt");

        Files.writeString(
            testFile,
            "Invalid game data."
        );

        GameRepository repository =
            new VideoGamePersistence(testFile);

        LibraryService service =
            new LibraryService(manager, repository);

        manager.addGame(game1);

        assertThrows(
            IOException.class,
            () -> service.loadLibrary()
        );

        assertEquals(
            1,
            manager.getTotalGameCount()
        );

        assertSame(
            game1,
            manager.getGame(game1.getGameId())
        );
    }

    //Reusable test for either repository implementation
    private void verifyRepositoryBehavior(
        GameRepository repository)
        throws IOException
    {
        LibraryService service =
            new LibraryService(manager, repository);

        manager.addGame(game1);
        manager.addGame(game2);

        service.saveLibrary();

        manager.removeGame(game1.getGameId());
        manager.removeGame(game2.getGameId());

        assertEquals(
            0,
            manager.getTotalGameCount()
        );

        service.loadLibrary();

        assertEquals(
            2,
            manager.getTotalGameCount()
        );

        assertEquals(
            game1.getTitle(),
            manager.getGame(
                game1.getGameId()
            ).getTitle()
        );

        assertEquals(
            game2.getTitle(),
            manager.getGame(
                game2.getGameId()
            ).getTitle()
        );

        assertEquals(
            game1.getRating(),
            manager.getGame(
                game1.getGameId()
            ).getRating(),
            0.001
        );

        assertFalse(
            manager.getGame(
                game2.getGameId()
            ).isCompleted()
        );
    }
}
