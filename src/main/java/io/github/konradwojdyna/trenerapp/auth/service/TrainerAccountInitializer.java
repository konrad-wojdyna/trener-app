package io.github.konradwojdyna.trenerapp.auth.service;

import io.github.konradwojdyna.trenerapp.auth.persistence.Account;
import io.github.konradwojdyna.trenerapp.auth.persistence.AccountRepository;
import io.github.konradwojdyna.trenerapp.auth.persistence.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the trainer account on the first start of the application (requirements, section 2).
 * <p>
 * Runs on every start, but does something only while no trainer account exists. Changing
 * TRAINER_PASSWORD later does not change the password of an existing account.
 */
@Component
class TrainerAccountInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TrainerAccountInitializer.class);

    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final TrainerAccountProperties properties;

    TrainerAccountInitializer(AccountRepository accounts, PasswordEncoder passwordEncoder,
                              TrainerAccountProperties properties) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accounts.existsByRole(Role.TRAINER)) {
            return;
        }
        // Fail fast: an application nobody can log in to must not start silently.
        if (!properties.isComplete()) {
            throw new IllegalStateException(
                    "No trainer account exists. Set TRAINER_EMAIL and TRAINER_PASSWORD to create it on start.");
        }
        if (!PasswordPolicy.hasAllowedLength(properties.password())) {
            throw new IllegalStateException("TRAINER_PASSWORD must have " + PasswordPolicy.MIN_LENGTH
                    + "-" + PasswordPolicy.MAX_LENGTH + " characters.");
        }

        String passwordHash = passwordEncoder.encode(properties.password());
        accounts.save(Account.create(properties.email(), passwordHash, Role.TRAINER));
        log.info("Trainer account created.");
    }
}
