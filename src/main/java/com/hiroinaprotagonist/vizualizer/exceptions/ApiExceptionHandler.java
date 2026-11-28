package com.hiroinaprotagonist.vizualizer.exceptions;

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

    //400
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request");
    }

    //502
    @ExceptionHandler({GraphQlClientException.class, RestClientException.class})
    ProblemDetail upstreamError(Exception e) {
        log.warn("Upstream failure from GitHub API: {}", e.toString());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "Error retrieving commit data from upstream");
    }

    //404
    @ExceptionHandler(UnknownUserException.class)
    ProblemDetail unknownUser(UnknownUserException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, UNSUPPORTED_GITHUB_USERNAME_PROVIDED);
    }
}
