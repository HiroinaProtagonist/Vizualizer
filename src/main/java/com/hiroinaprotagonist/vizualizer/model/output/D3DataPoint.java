package com.hiroinaprotagonist.vizualizer.model.output;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class D3DataPoint {
    private Long value;
    private LocalDate date;
}
