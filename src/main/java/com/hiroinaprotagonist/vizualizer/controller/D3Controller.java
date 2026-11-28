package com.hiroinaprotagonist.vizualizer.controller;

import com.hiroinaprotagonist.vizualizer.config.Constants;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class D3Controller {
    public final static String USERNAME_REGEX =
            "^[A-Za-z0-9](?:[A-Za-z0-9]|-(?=[A-Za-z0-9])){0,38}$";
    private final D3Service d3Service;

    @GetMapping("/calendar/{username}")
    public ResponseEntity<D3Output> calendar(
            @PathVariable
            @Pattern(regexp = USERNAME_REGEX)  String username)
            throws UnknownUserException {
        D3Output d3Output = d3Service.getCalendarOutput(username);
        return ResponseEntity.ok(d3Output);
    }
}
