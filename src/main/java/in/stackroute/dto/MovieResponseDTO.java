package in.stackroute.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record MovieResponseDTO(
        @Schema(description = "Unique identifier of the movie", example = "1001")
        Long movieId,
        @Schema(description = "Title of the movie", example = "Inception")
        String title,
        @Schema(description = "Genre of the movie", example = "Sci-Fi")
        String genre,
        @Schema(description = "Release date/time of the movie", example = "2010-07-16T00:00:00")
        LocalDateTime releasedDate
) {
}
