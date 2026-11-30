package in.stackroute.handler;

// centralize All Exception handling capabilities

import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

//@ControllerAdvice + ResponseBody

@RestControllerAdvice
public class GlobalExceptionHandler {

//    Validating User Input
    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String,Object>> handleMethodArugumentException(MethodArgumentNotValidException exception)
    {

        Map<String,Object> errors=new LinkedHashMap<>();



        exception.getBindingResult()
                 .getFieldErrors()
                .forEach( fieldError -> errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage()));

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

// Movie Already Exists
    @ExceptionHandler(MovieAlreadyExistException.class)
    public ResponseEntity<Map<String,Object>> handleMovieAlreadyExistException(MovieAlreadyExistException exception)
    {

       return buildError(HttpStatus.CONFLICT,"CONFLICT",exception.getMessage());
    }

    // Movie Not Found
    @ExceptionHandler(MovieNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleMovieNotFoundException(MovieNotFoundException exception)
    {
        return buildError(HttpStatus.NOT_FOUND,"NOT FOUND",exception.getMessage());
    }


    // UNKNOWN Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleUNKNOWNException(Exception exception)
    {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,"UNKNOWN",exception.getMessage());
    }
//  Better implmenetation
//    private ResponseEntity<Map<String, Object>> buildError(HttpStatus httpStatus, String error, String message) {
//        Map<String, Object> errors = new LinkedHashMap<>();
//        errors.put("timestamp", LocalDateTime.now());
//        errors.put("status", httpStatus.value());
//        errors.put("error", error != null ? error : httpStatus.getReasonPhrase());
//        errors.put("message", message != null ? message : "No message available");
//
//        return new ResponseEntity<>(errors, httpStatus);
//    }

//    be careful with Map.of() which does not allow null keys and values, otherwise it is going to raise a NullPointerException
    private ResponseEntity<Map<String,Object>> buildError(HttpStatus httpStatus,String error,String message)
    {
        Map<String,Object> errors=Map.of(

                "TimeStamp", LocalDateTime.now(),
                "Status",httpStatus.value(),
                "Error",error != null ? error : httpStatus.getReasonPhrase(),
                "Message",message != null ? message : "something went wrong"

        );

        return new ResponseEntity<>(errors,httpStatus);

    }

}



