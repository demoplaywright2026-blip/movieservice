package in.stackroute.mapper;

import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;

public class MovieMapper {

    private MovieMapper()
    {}


    public static Movie dtoToEntity(MovieRequestDTO requestDTO)
    {
        Movie movie=new Movie(requestDTO.title(), requestDTO.genre());

        return movie;
    }

    public static MovieResponseDTO entityToDTO(Movie movie)
    {
        MovieResponseDTO responseDTO=new MovieResponseDTO(movie.getMovieId(), movie.getTitle(),
                movie.getGenre(), movie.getReleasedDate());

        return responseDTO;
    }


}
