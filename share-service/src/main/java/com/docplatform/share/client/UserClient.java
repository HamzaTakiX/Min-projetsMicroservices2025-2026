package com.docplatform.share.client;

import com.docplatform.share.client.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign Client pour communiquer avec le User Service.
 * 
 * Permet de vérifier l'existence des utilisateurs.
 */
@FeignClient(
    name = "user-service",
    fallback = UserClientFallback.class
)
public interface UserClient {

    /**
     * Récupère un utilisateur par son ID.
     */
    @GetMapping("/api/users/{id}")
    UserDTO getUser(@PathVariable("id") UUID id);
}
