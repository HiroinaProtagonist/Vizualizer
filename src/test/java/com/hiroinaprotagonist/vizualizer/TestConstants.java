package com.hiroinaprotagonist.vizualizer;

import java.time.LocalDate;

public class TestConstants {
    public static final String KNOWN_USERNAME = "HiroinaProtagonist";
    public static final String KNOWN_USERNAME_SEMICOLON = "HiroinaProtagonist;included";
    public static final String UNKNOWN_USERNAME = "unknown-username";
    public static final String UNKNOWN_USERNAME_SEMICOLON = "unknown-username;included";
    public static final String UNKNOWN_USERNAME_CODED_SEMICOLON = "unknown-username%3Bincluded";
    public static final String INVALID_USERNAME = "invalid_username";
    public static final String INVALID_USERNAME_SEMICOLON = "invalid_username;included";
    public static final String INVALID_USERNAME_CODED_SEMICOLON = "invalid_username%3Bincluded";
    public static final String INVALID_PATH = "invalid/path";

    public static final String GITHUB_URL = "https://api.github.com/graphql";
    public static final String GITHUB_TOKEN = "github_pat_TestTokenabc357";

    public static final Long TOTAL_COMMITS_VALUE = 5L;

    //One year range
    public static final LocalDate NEWEST_DATE = LocalDate.now();

    //Year
    public static int YEAR = 2026;

    //Month
    public static int MONTH = 11;

    //Day
    public static int FIRST_DAY = 1;

    public static final LocalDate MID_DATE = LocalDate
            .of(NEWEST_DATE.getYear()-1, NEWEST_DATE.getMonth().getValue()-6,
                     NEWEST_DATE.getDayOfMonth());

    public static final LocalDate OLDEST_DATE = LocalDate
            .ofYearDay(NEWEST_DATE.getYear()-1, NEWEST_DATE.getDayOfYear());

    public static Long TOTAL_COMMITS = 28L;

    //GITHUB HEALTH INDICATOR
    public static final Integer RATE_LIMIT_SUCCESSFUL_TEST_VALUE = 4_999;
}
