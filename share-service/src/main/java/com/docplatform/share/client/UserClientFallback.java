package com.docplatform.share.client;

import com.docplatform.share.client.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fallback pour UserClient en cas d'indisponibilité du service.
 */
@Component
@Slf4j
public class UserClientFallback implements UserClient {

    @Override
    public UserDTO getUser(UUID id) {
        log.warn("User Service indisponible. Fallback pour user ID: {}", id);
        return null;
    }
}
