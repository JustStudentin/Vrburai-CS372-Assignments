package edu.uj.cs372.project.service;

import edu.uj.cs372.project.model.VideoGame;

public class VideoGameValidator
{
    // Validate all fields of a video game
    public static void validateGame(VideoGame game)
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

        validateReleaseYear(game.getReleaseYear());
        validateRating(game.getRating());
    }

    // Validate required text fields
    public static void validateText(String value, String fieldName)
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
                fieldName +
                " cannot contain pipe characters or line breaks."
            );
        }
    }

    // Validate the release year
    public static void validateReleaseYear(int releaseYear)
    {
        if (releaseYear < 1950 || releaseYear > 2100)
        {
            throw new IllegalArgumentException(
                "Release year must be between 1950 and 2100."
            );
        }
    }

    // Validate the rating
    public static void validateRating(double rating)
    {
        if (!Double.isFinite(rating) ||
            rating < 0 || rating > 10)
        {
            throw new IllegalArgumentException(
                "Rating must be between 0 and 10."
            );
        }
    }
}