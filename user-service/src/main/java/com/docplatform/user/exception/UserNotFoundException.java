package com.docplatform.user.exception;

import java.util.UUID;

/**
 * Exception levée lorsqu'un utilisateur n'est pas trouvé.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(UUID id) {
        super("Utilisateur non trouvé avec l'ID: " + id);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}
