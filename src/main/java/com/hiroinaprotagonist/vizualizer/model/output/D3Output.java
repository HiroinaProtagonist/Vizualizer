package com.hiroinaprotagonist.vizualizer.model.output;

import lombok.Builder;

import java.util.List;

@Builder
public record D3Output(
        List<D3DataPoint> points,
        D3DataPoint oldest,
        D3DataPoint newest,
        Long totalCommits) {

    public D3Output {
        points = (points == null) ? List.of() : List.copyOf(points);
    }

}
