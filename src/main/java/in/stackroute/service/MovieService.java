package in.stackroute.service;

import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;

import java.util.List;
import java.util.Optional;


public interface MovieService {


    //    below are the methods that perform DB Operation

//    public Movie addMovie(Movie movie) throws MovieAlreadyExistException;
//
//    public List<Movie> getAll();
//
//    public Movie getMovieById(Long movieId)  throws MovieNotFoundException;
//
//    public List<Movie> getMovieByGenre(String genre)  throws MovieNotFoundException;
//
//    public Movie updateMovie(Long movieId,Movie movieToUpdate)  throws MovieNotFoundException;
//    public void deleteMovie(Long movieId)  throws MovieNotFoundException;


    public MovieResponseDTO addMovie(MovieRequestDTO requestDTO) throws MovieAlreadyExistException;

    public List<MovieResponseDTO> getAll();

    public MovieResponseDTO getMovieById(Long movieId)  throws MovieNotFoundException;

    public List<MovieResponseDTO> getMovieByGenre(String genre)  throws MovieNotFoundException;

    public MovieResponseDTO updateMovie(Long movieId,MovieRequestDTO movieToUpdate)  throws MovieNotFoundException;
    public void deleteMovie(Long movieId)  throws MovieNotFoundException;

    public MovieResponseDTO getMovieByTitle(String movieTitle)  throws MovieNotFoundException;







}
