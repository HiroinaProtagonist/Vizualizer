package com.hiroinaprotagonist.vizualizer.exceptions;

import com.hiroinaprotagonist.vizualizer.util.ErrorMapHelper;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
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

    public static final String RATE_LIMITED_ERROR_TYPE = "RATE_LIMITED";

    public static final String RATE_LIMIT_REMAINING_HEADER = "x-ratelimit-remaining";
    public static final String RATE_LIMIT_RESET_HEADER = "x-ratelimit-reset";

    public static final String LOG_RATE_LIMIT_REACHED = "GitHub rate limit reached";
    public static final String LOG_GITHUB_UNREACHABLE = "GitHub unreachable";
    public static final String LOG_UPSTREAM_FAILURE_GITHUB = "Upstream failure from GitHub API";
    public static final String LOG_GITHUB_REJECTED_TOKEN = "GitHub rejected configured token";
    public static final String LOG_GITHUB_ERROR_RECEIVED = "GitHub error received";

    public static final String LOG_GITHUB_CIRCUIT_OPEN = "GitHub circuit open; failing fast";

    //404 - @ExceptionHandler(NoResourceFoundException.class)
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException e, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        return handleExceptionInternal(e,
                configureProblemDetail(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                        NO_RESOURCE_FOUND)),
                headers, HttpStatus.NOT_FOUND, request);
    }

    //400, username regex - @ExceptionHandler(HandlerMethodValidationException.class)
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request
    ) {
        return handleExceptionInternal(e,
                configureProblemDetail(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                INVALID_FORMAT_PROVIDED_FOR_USERNAME)),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    //502
    @ExceptionHandler({GraphQlClientException.class, RestClientException.class})
    ProblemDetail upstreamError(Exception e) {
        logUpstreamFailure(e);

        return configureProblemDetail(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM));
    }

    //all resolve to 502
    private static void logUpstreamFailure(Exception e) {
        if (e instanceof HttpStatusCodeException http) {
            //Any non-200 GitHub response: HttpClientErrorException-4xx
            // or HttpServerErrorException-5xx
            logHttpFailure(http);

        } else if (e instanceof ResourceAccessException) {
            //I/O failure, no HTTP response
            log.warn(LOG_GITHUB_UNREACHABLE + ": {}",
                    NestedExceptionUtils.getMostSpecificCause(e).toString());

        } else if (e instanceof FieldAccessException f
                && hasErrorType(f.getResponse(), RATE_LIMITED_ERROR_TYPE)) {
            //Rate limit(GitHub GraphQL)-primary rate limit exceeded-200 w/error message
            //https://docs.github.com/en/graphql/overview/rate-limits-and-query-limits-for-the-graphql-api
            log.warn(LOG_RATE_LIMIT_REACHED + ": graphql");

        } else {
            log.warn(LOG_UPSTREAM_FAILURE_GITHUB + ": {}", e.toString());

        }

        log.debug(UPSTREAM_FAILURE_DETAIL, e);
    }

    private static void logHttpFailure(HttpStatusCodeException http) {
        HttpStatusCode statusCode = http.getStatusCode();
        HttpHeaders headers = http.getResponseHeaders();

        //403
        if (isRateLimited(statusCode, headers)) {
            log.warn(LOG_RATE_LIMIT_REACHED + ": status={}, retryAfter={}", statusCode.value(),
                    headers == null ? null : headers.getFirst(HttpHeaders.RETRY_AFTER));

        //401, 403 not rate limit
        } else if (statusCode.isSameCodeAs(HttpStatus.UNAUTHORIZED)
                || statusCode.isSameCodeAs(HttpStatus.FORBIDDEN)) {
            log.error(LOG_GITHUB_REJECTED_TOKEN + ": status={}", statusCode.value());

        } else {
            log.warn(LOG_GITHUB_ERROR_RECEIVED + ": status={}", statusCode.value());
        }
    }

    //403 from GitHub graphql - auth or rate limit exceeded secondary limit
    //200 with error - rate limit exceeded primary limit
    //https://docs.github.com/en/graphql/overview/rate-limits-and-query-limits-for-the-graphql-api
    private static boolean isRateLimited(HttpStatusCode statusCode, HttpHeaders headers) {
        if (statusCode.isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS)) { return true; }
        return headers != null && (
                "0".equals(headers.getFirst(RATE_LIMIT_REMAINING_HEADER))
                        || headers.getFirst(HttpHeaders.RETRY_AFTER) != null);
    }

    private static boolean hasErrorType(ClientGraphQlResponse response, String type) {
        return ErrorMapHelper.hasErrorType(response, type, null);
    }

    //404
    @ExceptionHandler(UnknownUserException.class)
    ProblemDetail unknownUser(UnknownUserException e) {
        return configureProblemDetail(ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, UNSUPPORTED_GITHUB_USERNAME_PROVIDED));
    }

    //500 - catch all other exceptions and generate log
    @ExceptionHandler(Exception.class)
    ProblemDetail unexpectedError(Exception e) {
        log.error("Unhandled exception", e);
        return configureProblemDetail(ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR
        ));
    }

    private ProblemDetail configureProblemDetail(ProblemDetail problemDetail) {
        problemDetail.setInstance(null);
        return problemDetail;
    }

    //rate limiting, returns 502 error handling
    @ExceptionHandler(CallNotPermittedException.class)
    ProblemDetail handleCircuitOpen(CallNotPermittedException e) {
        log.warn(LOG_GITHUB_CIRCUIT_OPEN);
        return configureProblemDetail(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM
        ));
    }
}
