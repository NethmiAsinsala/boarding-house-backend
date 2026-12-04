package com.bhms.exception;

public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException(String username) {
        super("The username '" + username + "' is already in use.");
    }
}
