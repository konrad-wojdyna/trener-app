package io.github.konradwojdyna.trenerapp.auth.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    /** Expects an e-mail already normalized with {@link Account#normalizeEmail(String)}. */
    Optional<Account> findByEmail(String email);

    boolean existsByRole(Role role);
}
