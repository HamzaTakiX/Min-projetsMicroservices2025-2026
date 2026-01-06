package com.docplatform.share.exception;

import java.util.UUID;

public class ShareNotFoundException extends RuntimeException {
    public ShareNotFoundException(UUID id) {
        super("Partage non trouvé avec l'ID: " + id);
    }
}
