package in.stackroute.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
@Schema(
        name = "MovieRequest",
        description = "Request payload used when creating or updating a movie."
)

public record MovieRequestDTO(

        @Schema(
                description = "Title of the movie.",
                example = "Inception",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Movie Title cannot be Left Blank")
        @Size(min = 2, max = 50, message = "Movie Title should be minimun of 2 characters and max of 50 characters")

        String title,

        @Schema(
                description = "Genre of the movie.",
                example = "Sci-Fi",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Movie Genre cannot be Left Blank")
        @Size(min = 2, max = 50, message = "Movie Genre should be minimun of 2 characters and max of 50 characters")
        String genre
) {
}
