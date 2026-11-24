package com.hiroinaprotagonist.vizualizer;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;

import java.time.LocalDate;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;

public class TestData {
    //util
    public static LocalDate getLocalDate(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    //input
    public static ContributionDay getContributionDay() {
        return ContributionDay.builder()
                .date(NEWEST_DATE)
                .contributionCount(TOTAL_COMMITS)
                .build();
    }

    public static ContributionDay getContributionDay(Long value) {
        return ContributionDay.builder()
                .date(NEWEST_DATE)
                .contributionCount(value)
                .build();
    }


    public static ContributionDay getContributionDay(LocalDate date, Long totalCommits) {
        return ContributionDay.builder()
                .date(date)
                .contributionCount(totalCommits)
                .build();
    }

    public static List<ContributionDay> getContributionDays() {
        return List.of(getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY), VALUE),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+1), VALUE+1),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+2), VALUE+2),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+3), VALUE+3),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+4), VALUE+4),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+5), VALUE+5),
                getContributionDay(getLocalDate(YEAR, MONTH, FIRST_DAY+6), VALUE+6));
    }
    
    //TODO make this functional and dependent on a range to simplify new getWeeks function
    public static Week getWeek() {
        return Week.builder()
                .contributionDays(getContributionDays())
                .build();
    }
    
    public static ContributionCalendar getContributionCalendar() {
        return ContributionCalendar.builder()
                .totalContributions(TOTAL_COMMITS)
                .weeks(List.of(getWeek(), getWeek(), getWeek(), getWeek()))
                .build();
    }
    
//    public static ContributionsCollection getContributionsCollection() {
//        return ContributionsCollection.builder()
//                .contributionCalendar(getContributionCalendar())
//                .build();
//    }

//    public static User getUser() {
//        return User.builder()
//                .contributionsCollection(getContributionsCollection())
//                .build();
//    }
//
//    public static Data getData() {
//        return Data.builder()
//                .user(getUser())
//                .build();
//    }
//
//    public static GraphQLEnvelope getGraphQLEnvelope() {
//        return GraphQLEnvelope.builder()
//                .data(getData())
//                .build();
//    }

    //output
    public static D3DataPoint getD3DataPoint(Long value) {
        return D3DataPoint.builder()
                .value(value)
                .date(MID_DATE)
                .build();
    }

    public static D3Output getD3Output() {
        ContributionCalendar calendar = getContributionCalendar();

        List<D3DataPoint> points = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream()
                .map(d -> new D3DataPoint(d.contributionCount(), d.date())))
                .toList();

        Long count = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .mapToLong(ContributionDay::contributionCount)
                .sum();

        LocalDate oldest = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .map(ContributionDay::date)
                .min(LocalDate::compareTo)
                .orElse(null);

        LocalDate newest = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .map(ContributionDay::date)
                .max(LocalDate::compareTo)
                .orElse(null);


        return D3Output.builder()
                .points(points)
                .newest(newest)
                .oldest(oldest)
                .totalCommits(count)
                .build();
    }
}
