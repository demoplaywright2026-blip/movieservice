package in.stackroute.service;

import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;
import in.stackroute.mapper.MovieMapper;
import in.stackroute.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
//import org.slf4j.LoggerFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Write you business Logic code in service and perform DB calls
@Service
@RequiredArgsConstructor  // Adding Argumented Constructor

@Slf4j
public class MovieServiceImpl implements  MovieService {



    private final MovieRepository movieRepository;

//
//    public MovieServiceImpl(MovieRepository movieRepository)
//    {
//        this.movieRepository=movieRepository;
//    }

    @Override
    public MovieResponseDTO addMovie(MovieRequestDTO movie) throws MovieAlreadyExistException{

        boolean movieFound=movieRepository.existsByTitle(movie.title());
        if(movieFound)
            throw new MovieAlreadyExistException(String.format("Movie '%s' already exists",movie.title()));

        Movie movie1= MovieMapper.dtoToEntity(movie);
        movie1.setReleasedDate(LocalDateTime.now());
      Movie movieInserted=  movieRepository.save(movie1);

//        return movieInserted;
        return  MovieMapper.entityToDTO(movieInserted);
    }

    @Override
    public List<MovieResponseDTO> getAll() {

//        return movieRepository.findAll();

        return movieRepository.findAll().stream().map(MovieMapper::entityToDTO).toList();
    }

    @Override
    public MovieResponseDTO getMovieById(Long movieId) throws MovieNotFoundException {

        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new MovieNotFoundException(String.format("Movie '%s' does not exists", movieId)));

        return MovieMapper.entityToDTO(movie);
    }

    @Override
    public List<MovieResponseDTO> getMovieByGenre(String genre) throws MovieNotFoundException {

        List<Movie>  movies=movieRepository.getMoviesByGenre(genre);

        if(movies.isEmpty())
        throw new MovieNotFoundException(String.format("Movie with the genre '%s' not found",genre));


//        return movies;

        return movies.stream().map(MovieMapper::entityToDTO).toList();
    }

    @Override
    public MovieResponseDTO updateMovie(Long movieId, MovieRequestDTO movieToUpdate) throws MovieNotFoundException {

//            Movie movieFound= getMovieById(movieId);

//
//      if(movieRepository.existsByTitle(movieToUpdate.title()))
//          throw new MovieAlreadyExistException("");


        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new MovieNotFoundException(String.format("Movie '%s' does not exists", movieId)));



        movie.setTitle(movieToUpdate.title());
        movie.setGenre(movieToUpdate.genre());

        Movie updatedMovie=movieRepository.save(movie);

        return MovieMapper.entityToDTO(updatedMovie);
    }

    @Override
    public void deleteMovie(Long movieId) throws MovieNotFoundException {


//        Movie movieFound= getMovieById(movieId);
        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new MovieNotFoundException(String.format("Movie '%s' does not exists", movieId)));

        movieRepository.deleteById(movie.getMovieId());

        System.out.println("Movie Deleted from the database...");


    }

    @Override
    public MovieResponseDTO getMovieByTitle(String movieTitle) throws MovieNotFoundException {
        Movie movie=movieRepository.findByTitle(movieTitle)
                .orElseThrow(() -> new MovieNotFoundException(String.format("Movie '%s' does not exists", movieTitle)));


        return MovieMapper.entityToDTO(movie);
    }


}
