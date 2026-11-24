package com.hiroinaprotagonist.vizualizer.model.output;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class D3Output {
    private List<D3DataPoint> points;
    private LocalDate oldest;
    private LocalDate newest;
    private Long totalCommits;
}
