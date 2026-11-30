// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.tests;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VideoGameManagerTest
{
    private VideoGameManager manager;

    private VideoGame game1;
    private VideoGame game2;
    private VideoGame game3;

    // Create a fresh manager before each test
    @BeforeEach
    public void setUp()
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

        game3 = new VideoGame(
            3, "The Witcher 3: Wild Hunt", "CD Projekt Red",
            "RPG", "PC", 2015, true, 9.7
        );
    }

    @Test
    public void addGame_shouldIncreaseLibrarySize()
    {
        manager.addGame(game1);

        assertEquals(1, manager.getTotalGameCount());
        assertTrue(manager.containsGame(1));
        assertSame(game1, manager.getGame(1));
    }

    @Test
    public void removeGame_shouldRemoveSelectedGame()
    {
        manager.addGame(game1);
        manager.addGame(game2);

        manager.removeGame(1);

        assertEquals(1, manager.getTotalGameCount());
        assertFalse(manager.containsGame(1));
        assertTrue(manager.containsGame(2));
    }

    @Test
    public void filterByGenre_shouldReturnMatchingGames()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        List<VideoGame> results =
            manager.filterByGenre("rpg");

        assertEquals(2, results.size());
        assertTrue(results.contains(game1));
        assertTrue(results.contains(game3));
        assertFalse(results.contains(game2));
    }

    @Test
    public void filterByPlatform_shouldReturnMatchingGames()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        List<VideoGame> results =
            manager.filterByPlatform("pc");

        assertEquals(2, results.size());
        assertTrue(results.contains(game2));
        assertTrue(results.contains(game3));
        assertFalse(results.contains(game1));
    }

    @Test
    public void filterByGenre_noMatches_shouldReturnEmptyList()
    {
        manager.addGame(game1);

        List<VideoGame> results =
            manager.filterByGenre("Puzzle");

        assertTrue(results.isEmpty());
        assertEquals(1, manager.getTotalGameCount());
    }

    @Test
    public void emptyLibrary_shouldReturnZeroGames()
    {
        assertEquals(0, manager.getTotalGameCount());
        assertEquals(0, manager.getCompletedGameCount());
        assertTrue(manager.getAllGames().isEmpty());
        assertEquals(1, manager.getNextGameId());
    }

    @Test
    public void getNextGameId_shouldReuseAvailableId()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        manager.removeGame(2);

        assertEquals(2, manager.getNextGameId());
    }

    @Test
    public void addGame_duplicateId_shouldPreserveOriginalGame()
    {
        manager.addGame(game1);

        VideoGame duplicate = new VideoGame(
            1, "Minecraft", "Mojang Studios",
            "Sandbox", "PC", 2011, true, 9.0
        );

        manager.addGame(duplicate);

        assertEquals(1, manager.getTotalGameCount());
        assertSame(game1, manager.getGame(1));
    }

    @Test
    public void addGame_invalidRating_shouldThrowException()
    {
        VideoGame invalidGame = new VideoGame(
            4, "Minecraft", "Mojang Studios",
            "Sandbox", "PC", 2011, true, 11.0
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.addGame(invalidGame)
        );

        assertEquals(0, manager.getTotalGameCount());
    }

    @Test
    public void getCompletedGameCount_shouldCountCompletedGames()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        assertEquals(2, manager.getCompletedGameCount());
    }

    @Test
    public void replaceAllGames_shouldReplaceExistingCollection()
    {
        manager.addGame(game1);

        manager.replaceAllGames(
            List.of(game2, game3)
        );

        assertEquals(2, manager.getTotalGameCount());
        assertFalse(manager.containsGame(1));
        assertTrue(manager.containsGame(2));
        assertTrue(manager.containsGame(3));
    }

    @Test
    public void replaceAllGames_duplicateIds_shouldPreserveLibrary()
    {
        manager.addGame(game1);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.replaceAllGames(
                List.of(game2, game2)
            )
        );

        assertEquals(1, manager.getTotalGameCount());
        assertSame(game1, manager.getGame(1));
        assertFalse(manager.containsGame(2));
    }
}