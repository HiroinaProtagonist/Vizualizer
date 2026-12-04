package com.hiroinaprotagonist.vizualizer.exceptions;

import jakarta.validation.constraints.Null;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    public static final String UNSUPPORTED_GITHUB_USERNAME_PROVIDED
            = "Unsupported GitHub username provided";
    public static final String INVALID_FORMAT_PROVIDED_FOR_USERNAME
            = "Invalid format provided for username";

    public static final String NO_RESOURCE_FOUND
            = "No resource found for requested path";
    public static final String INVALID_REQUEST = "Invalid request";
    public static final String ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM
            = "Error retrieving commit data from upstream";
    public static final String INCORRECT_GRAPHQL_DOCUMENT_REQUESTED
            = "Incorrect GraphQL document requested";
    public static final String GRAPHQL_DATA_RETURNED_EMPTY
            = "GraphQL data returned empty";

    //404
    @ExceptionHandler(NoResourceFoundException.class)
    ProblemDetail noRouteException(NoResourceFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                NO_RESOURCE_FOUND);
    }

    //400, regex failures
    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail invalidUsernameFormat(HandlerMethodValidationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                INVALID_FORMAT_PROVIDED_FOR_USERNAME);
    }

    //502
    @ExceptionHandler({GraphQlClientException.class, RestClientException.class})
    ProblemDetail upstreamError(Exception e) {
        log.warn("Upstream failure from GitHub API: {}", e.toString());

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM);
    }

    //404
    @ExceptionHandler(UnknownUserException.class)
    ProblemDetail unknownUser(UnknownUserException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, UNSUPPORTED_GITHUB_USERNAME_PROVIDED);
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail illegalState(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY, INCORRECT_GRAPHQL_DOCUMENT_REQUESTED);
    }

    @ExceptionHandler(NullPointerException.class)
    ProblemDetail nullPointer(NullPointerException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT, GRAPHQL_DATA_RETURNED_EMPTY);
    }
}
