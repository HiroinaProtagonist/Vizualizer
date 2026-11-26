package com.hiroinaprotagonist.vizualizer.controller;

import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import graphql.GraphQLException;
import lombok.RequiredArgsConstructor;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.hiroinaprotagonist.vizualizer.service.D3Service;

@RestController
@RequestMapping("/api/github")
//@CrossOrigin
@RequiredArgsConstructor
public class D3Controller {
    private final D3Service d3Service;

    //200
    @GetMapping("/calendar/{username}")
    public ResponseEntity<D3Output> calendar(@PathVariable  String username)
            throws UnknownUserException {
        D3Output d3Output = d3Service.getCalendarOutput(username);
        return ResponseEntity.ok(d3Output);
    }
}
