// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.tests;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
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

    @Test
    void updateGame_shouldReplaceExistingGame()
    {
        manager.addGame(game1);

        VideoGame updatedGame = new VideoGame(
            game1.getGameId(),
            "Final Fantasy X",
            "Square Enix",
            "RPG",
            "PlayStation 2",
            2001,
            true,
            10.0
        );

        manager.updateGame(updatedGame);

        assertEquals(1, manager.getTotalGameCount());

        assertEquals(
            10.0,
            manager.getGame(game1.getGameId()).getRating(),
            0.001
        );
    }

    @Test
    void updateGame_nonexistentGame_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> manager.updateGame(game1)
        );

        assertEquals(0, manager.getTotalGameCount());
    }

    @Test
    void updateGame_invalidRating_shouldPreserveOriginal()
    {
        manager.addGame(game1);

        VideoGame invalidGame = new VideoGame(
            game1.getGameId(),
            game1.getTitle(),
            game1.getDeveloper(),
            game1.getGenre(),
            game1.getPlatform(),
            game1.getReleaseYear(),
            game1.isCompleted(),
            15.0
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.updateGame(invalidGame)
        );

        assertSame(
            game1,
            manager.getGame(game1.getGameId())
        );
    }

    @Test
    void toggleCompleted_shouldReverseCompletionStatus()
    {
        manager.addGame(game1);

        boolean originalStatus = game1.isCompleted();

        manager.toggleCompleted(game1.getGameId());

        assertEquals(
            !originalStatus,
            manager.getGame(game1.getGameId()).isCompleted()
        );

        manager.toggleCompleted(game1.getGameId());

        assertEquals(
            originalStatus,
            manager.getGame(game1.getGameId()).isCompleted()
        );
    }

    @Test
    void toggleCompleted_nonexistentGame_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> manager.toggleCompleted(999)
        );
    }

    @Test
    void searchByTitle_shouldReturnPartialCaseInsensitiveMatches()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        List<VideoGame> results =
            manager.searchByTitle("FANTASY");

        assertEquals(1, results.size());

        assertEquals(
            game1.getGameId(),
            results.get(0).getGameId()
        );
    }

    @Test
    void searchByTitle_noMatches_shouldReturnEmptyList()
    {
        manager.addGame(game1);
        manager.addGame(game2);

        assertTrue(
            manager.searchByTitle("Nonexistent Game").isEmpty()
        );
    }

    @Test
    void filterByCompletion_shouldReturnMatchingGames()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        assertEquals(
            2,
            manager.filterByCompletion(true).size()
        );

        assertEquals(
            1,
            manager.filterByCompletion(false).size()
        );
    }

    @Test
    void searchGames_shouldApplyMultipleCriteria()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        List<VideoGame> results = manager.searchGames(
            "",
            "RPG",
            "PC",
            true
        );

        assertEquals(1, results.size());

        assertEquals(
            game3.getGameId(),
            results.get(0).getGameId()
        );
    }

    @Test
    void getSortedGames_shouldSortByHighestRating()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        List<VideoGame> sortedGames =
            manager.getSortedGames(
                Comparator.comparingDouble(
                    VideoGame::getRating
                ).reversed()
            );

        assertEquals(
            game3.getGameId(),
            sortedGames.get(0).getGameId()
        );

        assertEquals(
            game1.getGameId(),
            sortedGames.get(1).getGameId()
        );

        assertEquals(
            game2.getGameId(),
            sortedGames.get(2).getGameId()
        );

        assertEquals(3, manager.getTotalGameCount());
    }

    @Test
    void collectionStatistics_shouldReturnCorrectValues()
    {
        manager.addGame(game1);
        manager.addGame(game2);
        manager.addGame(game3);

        assertEquals(3, manager.getTotalGameCount());

        assertEquals(2, manager.getCompletedGameCount());

        assertEquals(1, manager.getUncompletedGameCount());

        assertEquals(
            (9.5 + 8.5 + 9.7) / 3.0,
            manager.getAverageRating(),
            0.001
        );

        assertEquals(
            66.6667,
            manager.getCompletionPercentage(),
            0.001
        );
    }

    @Test
    void collectionStatistics_emptyLibrary_shouldReturnZero()
    {
        assertEquals(0, manager.getTotalGameCount());

        assertEquals(0, manager.getCompletedGameCount());

        assertEquals(0, manager.getUncompletedGameCount());

        assertEquals(
            0.0,
            manager.getAverageRating(),
            0.001
        );

        assertEquals(
            0.0,
            manager.getCompletionPercentage(),
            0.001
        );
    }
}