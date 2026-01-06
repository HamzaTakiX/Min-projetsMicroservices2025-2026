package com.docplatform.document.exception;

import java.util.UUID;

/**
 * Exception levée lorsqu'un document n'est pas trouvé.
 */
public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(UUID id) {
        super("Document non trouvé avec l'ID: " + id);
    }

    public DocumentNotFoundException(String message) {
        super(message);
    }
}
