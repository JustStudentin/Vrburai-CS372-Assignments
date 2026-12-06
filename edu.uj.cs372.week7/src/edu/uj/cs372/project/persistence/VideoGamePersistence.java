package edu.uj.cs372.project.persistence;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameValidator;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VideoGamePersistence implements GameRepository
{
    private final Path filePath;

    // Default constructor
    public VideoGamePersistence()
    {
        this(Path.of("games.txt"));
    }

    // Constructor for a custom file location
    public VideoGamePersistence(Path filePath)
    {
        this.filePath = filePath;
    }
    // Save all games to a file
    @Override
    public void saveGames(List<VideoGame> games) throws IOException
    {
        Path temporaryFile = Files.createTempFile(
            filePath.toAbsolutePath().getParent(),
            "games-", ".tmp"
        );

        try
        {
            try (BufferedWriter writer =
                     Files.newBufferedWriter(temporaryFile))
            {
                for (VideoGame game : games)
                {
                    VideoGameValidator.validateGame(game);

                    String line =
                        game.getGameId() + "|" +
                        game.getTitle() + "|" +
                        game.getDeveloper() + "|" +
                        game.getGenre() + "|" +
                        game.getPlatform() + "|" +
                        game.getReleaseYear() + "|" +
                        game.isCompleted() + "|" +
                        game.getRating();

                    writer.write(line);
                    writer.newLine();
                }
            }

            Files.move(
            temporaryFile,
            filePath,
            StandardCopyOption.REPLACE_EXISTING
            );
        }
        finally
        {
            Files.deleteIfExists(temporaryFile);
        }
    }

    // Load all games from a file
    @Override
    public List<VideoGame> loadGames() throws IOException
    {
        List<VideoGame> loadedGames = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        try (BufferedReader reader =
                 Files.newBufferedReader(filePath))
        {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null)
            {
                lineNumber++;

                try
                {
                    String[] fields = line.split("\\|", -1);

                    if (fields.length != 8)
                    {
                        throw new IllegalArgumentException(
                            "Expected eight fields."
                        );
                    }

                    int gameId = Integer.parseInt(fields[0]);
                    String title = fields[1];
                    String developer = fields[2];
                    String genre = fields[3];
                    String platform = fields[4];
                    int releaseYear = Integer.parseInt(fields[5]);

                    if (!fields[6].equalsIgnoreCase("true") &&
                        !fields[6].equalsIgnoreCase("false"))
                    {
                        throw new IllegalArgumentException(
                            "Completion status must be true or false."
                        );
                    }

                    boolean completed =
                        Boolean.parseBoolean(fields[6]);

                    double rating = Double.parseDouble(fields[7]);

                    VideoGame game = new VideoGame(
                        gameId, title, developer, genre,
                        platform, releaseYear, completed, rating
                    );

                    VideoGameValidator.validateGame(game);

                    if (!usedIds.add(gameId))
                    {
                        throw new IllegalArgumentException(
                            "Duplicate game ID: " + gameId
                        );
                    }

                    loadedGames.add(game);
                }
                catch (IllegalArgumentException e)
                {
                    throw new IOException(
                        "Invalid data on line " + lineNumber +
                        ": " + e.getMessage(), e
                    );
                }
            }
        }

        return loadedGames;
    }
}
