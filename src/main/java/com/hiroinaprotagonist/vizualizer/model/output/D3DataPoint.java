package com.hiroinaprotagonist.vizualizer.model.output;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record D3DataPoint(
        Long value,
        LocalDate date
) {
}
