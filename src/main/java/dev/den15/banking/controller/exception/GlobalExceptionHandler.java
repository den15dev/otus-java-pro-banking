package dev.den15.banking.controller.exception;

import dev.den15.banking.domain.common.exception.DomainException;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.exception.UserNotFoundException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

//    @ExceptionHandler({
//    })
//    public ProblemDetail handleBadRequest(DomainException ex) {
//        return createProblem(HttpStatus.BAD_REQUEST, ex);
//    }

    @ExceptionHandler({
            UserNotFoundException.class
    })
    public ProblemDetail handleNotFound(DomainException ex) {
        return createProblem(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({
            EmailAlreadyExistsException.class
    })
    public ProblemDetail handleConflict(DomainException ex) {
        return createProblem(HttpStatus.CONFLICT, ex);
    }

//    @ExceptionHandler({
//          EmailAlreadyExistsException.class,
//          AccountBlockedException.class
//    })
//    public ProblemDetail handleUnprocessableContent(DomainException ex) {
//        return createProblem(HttpStatus.UNPROCESSABLE_CONTENT, ex);
//    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception ex) {

        log.error("Unexpected application error", ex);

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred"
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            @NonNull
            HttpHeaders headers,
            @NonNull
            HttpStatusCode status,
            @NonNull
            WebRequest request
    ) {
        Map<String, List<String>> errors = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors
                        .computeIfAbsent(
                                error.getField(),
                                key -> new ArrayList<>()
                        )
                        .add(error.getDefaultMessage())
                );

        ProblemDetail problem = ex.getBody();

        problem.setTitle("Validation Error");
        problem.setDetail("Request validation failed");
        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("errors", errors);

        return handleExceptionInternal(
                ex, problem, headers, status, request
        );
    }

    private ProblemDetail createProblem(
            HttpStatus status,
            DomainException ex
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                ex.getMessage()
        );

        problem.setProperty("code", ex.getCode());

        return problem;
    }
}