package homework.filechange.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@RestControllerAdvice
public class ExceptionController {
    @ExceptionHandler(NoSuchKeyException.class)
    public ErrorResponse handleResourceNotFoundException(
            NoSuchKeyException ex, WebRequest request
    ) {

        return ErrorResponse.create(ex, HttpStatus.NOT_FOUND,
                "No file with this ID or you don't own it"
        );
    }
}
