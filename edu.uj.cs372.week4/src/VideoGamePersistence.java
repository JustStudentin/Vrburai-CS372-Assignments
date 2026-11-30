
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

public class VideoGamePersistence
{
    private static final Path FILE_PATH = Path.of("games.txt");

    // Save all games to a file
    public void saveGames(List<VideoGame> games) throws IOException
    {
        Path temporaryFile = Files.createTempFile(
            FILE_PATH.toAbsolutePath().getParent(),
            "games-", ".tmp"
        );

        try
        {
            try (BufferedWriter writer =
                     Files.newBufferedWriter(temporaryFile))
            {
                for (VideoGame game : games)
                {
                    validateGame(game);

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
                FILE_PATH,
                StandardCopyOption.REPLACE_EXISTING
            );
        }
        finally
        {
            Files.deleteIfExists(temporaryFile);
        }
    }

    // Load all games from a file
    public List<VideoGame> loadGames() throws IOException
    {
        List<VideoGame> loadedGames = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        try (BufferedReader reader =
                 Files.newBufferedReader(FILE_PATH))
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

                    validateGame(game);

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

    // Validate a game's information
    private void validateGame(VideoGame game)
    {
        if (game.getGameId() <= 0)
        {
            throw new IllegalArgumentException(
                "Game ID must be positive."
            );
        }

        validateText(game.getTitle(), "Title");
        validateText(game.getDeveloper(), "Developer");
        validateText(game.getGenre(), "Genre");
        validateText(game.getPlatform(), "Platform");

        if (game.getReleaseYear() < 1950 ||
            game.getReleaseYear() > 2100)
        {
            throw new IllegalArgumentException(
                "Release year must be between 1950 and 2100."
            );
        }

        if (!Double.isFinite(game.getRating()) ||
            game.getRating() < 0 ||
            game.getRating() > 10)
        {
            throw new IllegalArgumentException(
                "Rating must be between 0 and 10."
            );
        }
    }

    // Prevent invalid text from corrupting the file
    private void validateText(String value, String fieldName)
    {
        if (value == null || value.isBlank())
        {
            throw new IllegalArgumentException(
                fieldName + " cannot be empty."
            );
        }

        if (value.contains("|") ||
            value.contains("\n") ||
            value.contains("\r"))
        {
            throw new IllegalArgumentException(
                fieldName + " contains an invalid character."
            );
        }
    }
}
