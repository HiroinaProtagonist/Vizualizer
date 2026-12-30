package com.hiroinaprotagonist.vizualizer.util;

import java.time.LocalDate;
import java.util.List;

public class TestConstants {
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String NOT_NOT_FOUND = "NOT_NOT_FOUND";

    public static final List<String> USER_PATH = List.of("user");
    public static final List<String> NOT_USER_PATH = List.of("not", "user");

    public static final String FRONTEND_ORIGIN = "https://frontend.example";
    public static final String NOT_FRONTEND_ORIGIN = "https://other.example";

    public static final String KNOWN_USERNAME = "HiroinaProtagonist";
    public static final String KNOWN_USERNAME_LOWER = "hiroinaprotagonist";
    public static final String KNOWN_USERNAME_UPPER = "HIROINAPROTAGONIST";
    public static final String KNOWN_USERNAME_SEMICOLON = "HiroinaProtagonist;included";
    public static final String UNKNOWN_USERNAME = "unknown-username";
    public static final String UNKNOWN_USERNAME_SEMICOLON = "unknown-username;included";
    public static final String UNKNOWN_USERNAME_CODED_SEMICOLON = "unknown-username%3Bincluded";
    public static final String INVALID_USERNAME = "invalid_username";
    public static final String INVALID_USERNAME_SEMICOLON = "invalid_username;included";
    public static final String INVALID_USERNAME_CODED_SEMICOLON = "invalid_username%3Bincluded";
    public static final String INVALID_PATH = "invalid/path";

    public static final String GITHUB_URL = "https://api.github.invalid/graphql";
    public static final String GITHUB_TOKEN = "github_pat_TestTokenabc357";
    public static final String BEARER_SPACE = "Bearer ";
    public static final String BEARER_GITHUB_TOKEN = BEARER_SPACE + GITHUB_TOKEN;

    public static final Long SAMPLE_COMMITS_VALUE = 5L;

    public static final LocalDate OLDEST_DATE = LocalDate.of(2025, 11, 16);
    public static final LocalDate NEWEST_DATE = LocalDate.of(2026, 11, 17);

    public static final Long OLDEST_DATE_POINTS = 15L;
    public static final Long NEWEST_DATE_POINTS = 9L;
    public static final Long TOTAL_COMMITS = 238L;

    public static final String BAD_CREDENTIALS = "Bad credentials";

    public static final LocalDate FIRST_UNSORTED_CALENDAR_DATE
            = LocalDate.of(2026, 11, 15);
    public static final LocalDate LAST_UNSORTED_CALENDAR_DATE
            = LocalDate.of(2025, 11, 22);

    public static final String WARN = "WARN";
    public static final String ERROR = "ERROR";
    public static final String DEBUG = "DEBUG";
    public static final String STACK_DELIMITER = "\tat ";
}
