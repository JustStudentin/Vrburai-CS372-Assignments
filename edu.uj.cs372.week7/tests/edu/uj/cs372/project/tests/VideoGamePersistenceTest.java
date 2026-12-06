// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.tests;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.persistence.GameRepository;
import edu.uj.cs372.project.persistence.VideoGamePersistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VideoGamePersistenceTest
{
    @TempDir
    Path tempDirectory;

    private Path testFile;
    private GameRepository persistence;

    private VideoGame game1;
    private VideoGame game2;
    private VideoGame game3;

    @BeforeEach
    void setUp()
    {
        testFile = tempDirectory.resolve("games.txt");

        persistence = new VideoGamePersistence(testFile);

        game1 = new VideoGame(
            1, "Final Fantasy X", "Square Enix",
            "RPG", "PlayStation 2", 2001, true, 9.5
        );

        game2 = new VideoGame(
            2, "Overwatch 2", "Blizzard Entertainment",
            "Shooter", "PC", 2022, false, 8.5
        );

        game3 = new VideoGame(
            3, "The Witcher 3", "CD Projekt Red",
            "RPG", "PC", 2015, true, 9.7
        );
    }

    @Test
    void saveGames_shouldCreateFile() throws IOException
    {
        persistence.saveGames(List.of(game1));

        assertTrue(Files.exists(testFile));

        assertTrue(Files.size(testFile) > 0);
    }

    @Test
    void saveAndLoad_shouldPreserveAllGameFields()
        throws IOException
    {
        persistence.saveGames(List.of(game1));

        List<VideoGame> loadedGames =
            persistence.loadGames();

        assertEquals(1, loadedGames.size());

        VideoGame loadedGame = loadedGames.get(0);

        assertEquals(
            game1.getGameId(),
            loadedGame.getGameId()
        );

        assertEquals(
            game1.getTitle(),
            loadedGame.getTitle()
        );

        assertEquals(
            game1.getDeveloper(),
            loadedGame.getDeveloper()
        );

        assertEquals(
            game1.getGenre(),
            loadedGame.getGenre()
        );

        assertEquals(
            game1.getPlatform(),
            loadedGame.getPlatform()
        );

        assertEquals(
            game1.getReleaseYear(),
            loadedGame.getReleaseYear()
        );

        assertEquals(
            game1.isCompleted(),
            loadedGame.isCompleted()
        );

        assertEquals(
            game1.getRating(),
            loadedGame.getRating(),
            0.001
        );
    }

    @Test
    void saveAndLoad_shouldPreserveMultipleGames()
        throws IOException
    {
        persistence.saveGames(
            List.of(game1, game2, game3)
        );

        List<VideoGame> loadedGames =
            persistence.loadGames();

        assertEquals(3, loadedGames.size());

        assertEquals(
            game1.getTitle(),
            loadedGames.get(0).getTitle()
        );

        assertEquals(
            game2.getTitle(),
            loadedGames.get(1).getTitle()
        );

        assertEquals(
            game3.getTitle(),
            loadedGames.get(2).getTitle()
        );

        assertFalse(loadedGames.get(1).isCompleted());

        assertTrue(loadedGames.get(2).isCompleted());
    }

    @Test
    void saveAndLoad_emptyLibrary_shouldReturnEmptyList()
        throws IOException
    {
        persistence.saveGames(List.of(game1));

        persistence.saveGames(List.of());

        assertTrue(Files.exists(testFile));

        List<VideoGame> loadedGames =
            persistence.loadGames();

        assertTrue(loadedGames.isEmpty());
    }

    @Test
    void loadGames_missingFile_shouldThrowException()
    {
        assertThrows(
            NoSuchFileException.class,
            () -> persistence.loadGames()
        );
    }

    @Test
    void loadGames_malformedFile_shouldThrowException()
        throws IOException
    {
        Files.writeString(
            testFile,
            "This is not valid game data."
        );

        IOException exception = assertThrows(
            IOException.class,
            () -> persistence.loadGames()
        );

        assertTrue(
            exception.getMessage().contains("line 1")
        );
    }

    @Test
    void loadGames_duplicateIds_shouldThrowException()
        throws IOException
    {
        String invalidData =
            "1|Final Fantasy X|Square Enix|" +
            "RPG|PlayStation 2|2001|true|9.5\n" +

            "1|Overwatch 2|Blizzard Entertainment|" +
            "Shooter|PC|2022|false|8.5\n";

        Files.writeString(testFile, invalidData);

        IOException exception = assertThrows(
            IOException.class,
            () -> persistence.loadGames()
        );

        assertTrue(
            exception.getMessage().contains(
                "Duplicate game ID"
            )
        );
    }

    @Test
    void saveGames_invalidGame_shouldPreserveExistingFile()
        throws IOException
    {
        persistence.saveGames(List.of(game1));

        String originalContents =
            Files.readString(testFile);

        VideoGame invalidGame = new VideoGame(
            4,
            "Invalid Game",
            "Test Developer",
            "RPG",
            "PC",
            2020,
            false,
            15.0
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> persistence.saveGames(
                List.of(game2, invalidGame)
            )
        );

        assertEquals(
            originalContents,
            Files.readString(testFile)
        );

        List<VideoGame> loadedGames =
            persistence.loadGames();

        assertEquals(1, loadedGames.size());

        assertEquals(
            game1.getTitle(),
            loadedGames.get(0).getTitle()
        );
    }
}