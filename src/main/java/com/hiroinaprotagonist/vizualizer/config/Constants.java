package com.hiroinaprotagonist.vizualizer.config;

public class Constants {
    //TODO move all hardcoded strings to constants
    public final static String USERNAME_REGEX =
            "^[A-Za-z0-9](?:[A-Za-z0-9]|-(?=[A-Za-z0-9])){0,38}$";
    public final static String TOKEN_REGEX = "^(github_pat_|ghp_)[A-Za-z0-9_]+$";
    public final static int WIREMOCK_PORT = 9098;

}
