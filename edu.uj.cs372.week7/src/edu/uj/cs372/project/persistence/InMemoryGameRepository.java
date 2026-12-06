
// https://github.com/JustStudentin/Vrburai-CS372-Assignments

package edu.uj.cs372.project.persistence;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameValidator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InMemoryGameRepository implements GameRepository
{
    private List<VideoGame> savedGames = new ArrayList<>();

    @Override
    public void saveGames(List<VideoGame> games)
    {
        List<VideoGame> replacementGames = new ArrayList<>();

        Set<Integer> usedIds = new HashSet<>();

        for (VideoGame game : games)
        {
            VideoGameValidator.validateGame(game);

            if (!usedIds.add(game.getGameId()))
            {
                throw new IllegalArgumentException(
                    "Duplicate game ID: " + game.getGameId()
                );
            }

            replacementGames.add(game);
        }

        savedGames = replacementGames;
    }

    @Override
    public List<VideoGame> loadGames()
    {
        return new ArrayList<>(savedGames);
    }
}
