package edu.uj.cs372.project.tests;

import edu.uj.cs372.project.model.VideoGame;
import edu.uj.cs372.project.service.VideoGameValidator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VideoGameValidatorTest
{
    @Test
    public void validateGame_validGame_shouldNotThrowException()
    {
        VideoGame game = new VideoGame(
            1, "Final Fantasy X", "Square Enix",
            "RPG", "PlayStation 2", 2001, true, 9.5
        );

        assertDoesNotThrow(
            () -> VideoGameValidator.validateGame(game)
        );
    }

    @Test
    public void validateRating_boundaryValues_shouldBeAccepted()
    {
        assertDoesNotThrow(
            () -> VideoGameValidator.validateRating(0.0)
        );

        assertDoesNotThrow(
            () -> VideoGameValidator.validateRating(10.0)
        );
    }

    @Test
    public void validateRating_outsideRange_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateRating(-0.1)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateRating(10.1)
        );
    }

    @Test
    public void validateRating_nonFiniteValues_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateRating(Double.NaN)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateRating(
                Double.POSITIVE_INFINITY
            )
        );
    }

    @Test
    public void validateReleaseYear_boundaryValues_shouldBeAccepted()
    {
        assertDoesNotThrow(
            () -> VideoGameValidator.validateReleaseYear(1950)
        );

        assertDoesNotThrow(
            () -> VideoGameValidator.validateReleaseYear(2100)
        );
    }

    @Test
    public void validateReleaseYear_outsideRange_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateReleaseYear(1949)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateReleaseYear(2101)
        );
    }

    @Test
    public void validateText_emptyOrNull_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText("", "Title")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText("   ", "Title")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText(null, "Title")
        );
    }

    @Test
    public void validateText_invalidCharacters_shouldThrowException()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText(
                "Final Fantasy | X", "Title"
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText(
                "Final Fantasy\nX", "Title"
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> VideoGameValidator.validateText(
                "Final Fantasy\rX", "Title"
            )
        );
    }
}
