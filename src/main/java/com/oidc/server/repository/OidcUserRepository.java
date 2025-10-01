package com.oidc.server.repository;

import com.oidc.server.entity.OidcUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OidcUserRepository extends JpaRepository<OidcUser, Long> {

    Optional<OidcUser> findByUsername(String username);

    Optional<OidcUser> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
