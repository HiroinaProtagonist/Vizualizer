package com.hiroinaprotagonist.vizualizer.config.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class RejectPathParametersFilter extends OncePerRequestFilter {
    public static final String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
    public static final String NOSNIFF = "nosniff";

    //Rejects ";" to prevent incorrect path handling
    private final ObjectMapper objectMapper;
    public static final String REJECTED_FOR_INVALID_FORMAT_PROVIDED_FOR_USERNAME
            = "Rejected for invalid format provided for username";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        //set header in all filtered responses
        res.setHeader(X_CONTENT_TYPE_OPTIONS, NOSNIFF);

        if (req.getRequestURI().indexOf(';') >= 0) {
            ProblemDetail problemDetail = ProblemDetail
                    .forStatusAndDetail(HttpStatus.BAD_REQUEST,
                            REJECTED_FOR_INVALID_FORMAT_PROVIDED_FOR_USERNAME);
            problemDetail.setInstance(URI.create(req.getRequestURI()));

            res.setStatus(HttpStatus.BAD_REQUEST.value());
            res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            objectMapper.writeValue(res.getOutputStream(), problemDetail);
            return;
        }

        chain.doFilter(req, res);
    }
}
