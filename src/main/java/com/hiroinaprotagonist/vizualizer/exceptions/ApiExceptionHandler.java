package com.hiroinaprotagonist.vizualizer.exceptions;

import graphql.GraphQLException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    //400
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request");
    }

    //502
    @ExceptionHandler({GraphQLException.class, RestClientException.class, ResourceAccessException.class, FieldAccessException.class})
    ProblemDetail upstreamError(GraphQLException e) {
        log.warn("Upstream failure from GitHub API: {}", e.toString());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "Error retrieving commit data from upstream");
    }

    //404
    @ExceptionHandler(UnknownUserException.class)
    ProblemDetail unknownUser(UnknownUserException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
