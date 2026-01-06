package com.docplatform.user.exception;

/**
 * Exception levée lorsqu'un email est déjà utilisé.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("L'email '" + email + "' est déjà utilisé par un autre compte");
    }
}
