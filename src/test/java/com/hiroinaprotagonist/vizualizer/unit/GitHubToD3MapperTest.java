package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.TestConstants.FIRST_DAY;
import static com.hiroinaprotagonist.vizualizer.TestConstants.MONTH;
import static com.hiroinaprotagonist.vizualizer.TestData.*;
import static graphql.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;


class GitHubToD3MapperTest {
    @Mock
    private GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    @Test
    void positive_test() {
        //given
        ContributionCalendar input = getContributionCalendar();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(TOTAL_COMMITS, input.totalContributions());
        assertEquals(TOTAL_COMMITS, output.getTotalCommits());
        assertEquals(getLocalDate(YEAR, MONTH, FIRST_DAY), input.weeks().get(0).contributionDays().get(0).date());
        assertEquals(getLocalDate(YEAR, MONTH, FIRST_DAY), output.getOldest().getDate());
        assertEquals(getLocalDate(YEAR, MONTH, FIRST_DAY+6), output.getNewest().getDate());

        assertNotNull(output.getPoints());
        assertEquals(getLocalDate(YEAR, MONTH, FIRST_DAY+6), output.getPoints().get(output.getPoints().size()-1).getDate());
        assertEquals(VALUE, output.getPoints().get(0).getValue());
    }
}
