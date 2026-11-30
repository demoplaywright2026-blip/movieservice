package in.stackroute.mapper;

import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("MovieMapper unit tests")
class MovieMapperTest {

    @Test
    @DisplayName("dtoToEntity copies title and genre, leaving id and release date unset")
    void dtoToEntity_shouldMapRequestFields() {
        MovieRequestDTO request = new MovieRequestDTO("Inception", "Sci-Fi");

        Movie movie = MovieMapper.dtoToEntity(request);

        assertNull(movie.getMovieId());
        assertEquals("Inception", movie.getTitle());
        assertEquals("Sci-Fi", movie.getGenre());
        assertNull(movie.getReleasedDate());
    }

    @Test
    @DisplayName("entityToDTO copies every field from the entity")
    void entityToDTO_shouldMapEntityFields() {
        LocalDateTime releasedDate = LocalDateTime.of(2010, 7, 16, 0, 0);
        Movie movie = Movie.builder()
                .movieId(42L)
                .title("Inception")
                .genre("Sci-Fi")
                .releasedDate(releasedDate)
                .build();

        MovieResponseDTO dto = MovieMapper.entityToDTO(movie);

        assertEquals(42L, dto.movieId());
        assertEquals("Inception", dto.title());
        assertEquals("Sci-Fi", dto.genre());
        assertEquals(releasedDate, dto.releasedDate());
    }
}
