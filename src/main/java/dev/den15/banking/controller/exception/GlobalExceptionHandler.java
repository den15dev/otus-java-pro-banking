package dev.den15.banking.controller.exception;

import dev.den15.banking.domain.account.exception.AccountAlreadyExistsException;
import dev.den15.banking.domain.account.exception.AccountNotFoundException;
import dev.den15.banking.domain.account.exception.InsufficientFundsException;
import dev.den15.banking.domain.auth.exception.InvalidCredentialsException;
import dev.den15.banking.domain.common.exception.DomainException;
import dev.den15.banking.domain.common.exception.InvalidAmountException;
import dev.den15.banking.domain.customer.exception.CustomerNotFoundException;
import dev.den15.banking.domain.customer.exception.PhoneAlreadyExistsException;
import dev.den15.banking.domain.operation.exception.InvalidDateRangeException;
import dev.den15.banking.domain.operation.exception.OperationNotFoundException;
import dev.den15.banking.domain.transaction.exception.IdempotencyKeyUsedException;
import dev.den15.banking.domain.transaction.exception.TransactionNotFoundException;
import dev.den15.banking.domain.transaction.exception.TransferToSameAccountException;
import dev.den15.banking.domain.user.exception.EmailAlreadyExistsException;
import dev.den15.banking.domain.user.exception.UserNotFoundException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.*;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler({
            InvalidCredentialsException.class
    })
    public ProblemDetail handleUnauthorized(DomainException ex) {
        return createProblem(HttpStatus.UNAUTHORIZED, ex);
    }


    @ExceptionHandler({
            UserNotFoundException.class,
            CustomerNotFoundException.class,
            AccountNotFoundException.class,
            TransactionNotFoundException.class,
            OperationNotFoundException.class
    })
    public ProblemDetail handleNotFound(DomainException ex) {
        return createProblem(HttpStatus.NOT_FOUND, ex);
    }


    @ExceptionHandler({
            InvalidAmountException.class,
            InvalidDateRangeException.class
    })
    public ProblemDetail handleBadRequest(DomainException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, ex);
    }


    @ExceptionHandler({
            EmailAlreadyExistsException.class,
            PhoneAlreadyExistsException.class,
            AccountAlreadyExistsException.class,
            IdempotencyKeyUsedException.class,
            InsufficientFundsException.class,
            TransferToSameAccountException.class
    })
    public ProblemDetail handleConflict(DomainException ex) {
        return createProblem(HttpStatus.CONFLICT, ex);
    }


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


    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        if (ex.getCause() instanceof InvalidFormatException cause
                && cause.getTargetType() != null
                && cause.getTargetType().isEnum()) {

            String field = cause.getPath().isEmpty()
                    ? "value"
                    : cause.getPath().getLast().getPropertyName();

            String allowedValues = Arrays.stream(
                            cause.getTargetType().getEnumConstants()
                    )
                    .map(value -> ((Enum<?>) value).name())
                    .collect(Collectors.joining(", "));

            String message = "Invalid %s. Allowed values: %s"
                    .formatted(field, allowedValues);

            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    status,
                    "Request validation failed"
            );

            problem.setTitle("Validation Error");
            problem.setProperty("code", "VALIDATION_FAILED");
            problem.setProperty("errors", Map.of(
                    field, List.of(message)
            ));

            return handleExceptionInternal(
                    ex, problem, headers, status, request
            );
        }

        return super.handleHttpMessageNotReadable(
                ex, headers, status, request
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