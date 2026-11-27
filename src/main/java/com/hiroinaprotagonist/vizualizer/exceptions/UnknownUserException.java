package com.hiroinaprotagonist.vizualizer.exceptions;

public class UnknownUserException extends RuntimeException {

    public UnknownUserException(String username) {
        super("Unsupported username: " + username);
    }
}
