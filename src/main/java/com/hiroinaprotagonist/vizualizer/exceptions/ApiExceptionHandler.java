package com.hiroinaprotagonist.vizualizer.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    public static final String UNSUPPORTED_GITHUB_USERNAME_PROVIDED
            = "Unsupported GitHub username provided";
    public static final String INVALID_FORMAT_PROVIDED_FOR_USERNAME
            = "Invalid format provided for username";
    public static final String NO_RESOURCE_FOUND
            = "No resource found for requested path";
    public static final String ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM
            = "Error retrieving commit data from upstream";
    public static final String UNEXPECTED_ERROR = "Unexpected error";
    public static final String UPSTREAM_FAILURE_DETAIL = "Upstream failure detail";
    public static final String UPSTREAM_FAILURE_FROM_GIT_HUB_API = "Upstream failure from GitHub API ";

    //404 - @ExceptionHandler(NoResourceFoundException.class)
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException e, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        return handleExceptionInternal(e,
                ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                        NO_RESOURCE_FOUND),
                headers, HttpStatus.NOT_FOUND, request);
    }

    //400, username regex - @ExceptionHandler(HandlerMethodValidationException.class)
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request
    ) {
        return handleExceptionInternal(e,
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                INVALID_FORMAT_PROVIDED_FOR_USERNAME),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    //502
    @ExceptionHandler({GraphQlClientException.class, RestClientException.class})
    ProblemDetail upstreamError(Exception e) {
        log.warn(UPSTREAM_FAILURE_FROM_GIT_HUB_API + "{}", e.toString());
        log.debug(UPSTREAM_FAILURE_DETAIL, e);

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM);
    }

    //404
    @ExceptionHandler(UnknownUserException.class)
    ProblemDetail unknownUser(UnknownUserException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, UNSUPPORTED_GITHUB_USERNAME_PROVIDED);
    }

    //500 - catch all other exceptions and generate log
    @ExceptionHandler(Exception.class)
    ProblemDetail unexpectedError(Exception e) {
        log.error("Unhandled exception", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR
        );
    }
}
