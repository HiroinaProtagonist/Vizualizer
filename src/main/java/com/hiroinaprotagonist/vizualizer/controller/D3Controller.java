package com.hiroinaprotagonist.vizualizer.controller;

import com.hiroinaprotagonist.vizualizer.config.Constants;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import graphql.GraphQLException;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.hiroinaprotagonist.vizualizer.service.D3Service;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class D3Controller {
    private final D3Service d3Service;

    @GetMapping("/calendar/{username}")
    public ResponseEntity<D3Output> calendar(
            @PathVariable
            @Pattern(regexp = Constants.USERNAME_REGEX)  String username)
            throws UnknownUserException {
        D3Output d3Output = d3Service.getCalendarOutput(username);
        return ResponseEntity.ok(d3Output);
    }
}
