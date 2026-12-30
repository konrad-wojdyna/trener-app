package io.github.konradwojdyna.trenerapp.auth;

import io.github.konradwojdyna.trenerapp.TestcontainersConfiguration;
import io.github.konradwojdyna.trenerapp.auth.persistence.Account;
import io.github.konradwojdyna.trenerapp.auth.persistence.AccountRepository;
import io.github.konradwojdyna.trenerapp.auth.persistence.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Whole application on a real PostgreSQL 18 (Testcontainers): migration, entity and startup together. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "app.trainer.email=  Trainer@Example.COM ",
        "app.trainer.password=test-password-123"
})
class TrainerAccountStartupTests {

    @Autowired
    AccountRepository accounts;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    ApplicationRunner trainerAccountInitializer;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void createsTrainerOnFirstStartWithNormalizedEmailAndHashedPassword() {
        Account trainer = accounts.findByEmail("trainer@example.com").orElseThrow();

        assertThat(trainer.getRole()).isEqualTo(Role.TRAINER);
        assertThat(trainer.isBlocked()).isFalse();
        assertThat(trainer.getId().version()).isEqualTo(7);
        assertThat(trainer.getPasswordHash()).startsWith("$argon2id$").doesNotContain("test-password-123");
        assertThat(passwordEncoder.matches("test-password-123", trainer.getPasswordHash())).isTrue();
    }

    @Test
    void secondStartDoesNotCreateAnotherTrainer() throws Exception {
        trainerAccountInitializer.run(null);

        long trainers = accounts.findAll().stream().filter(a -> a.getRole() == Role.TRAINER).count();
        assertThat(trainers).isEqualTo(1);
    }

    @Test
    void databaseRejectsSameEmailInDifferentLetterCase() {
        // Account.create normalizes the e-mail, so this is the same address as the trainer's (R-01)
        assertThatThrownBy(() -> accounts.saveAndFlush(
                Account.create("TRAINER@example.com", "irrelevant-hash", Role.CLIENT)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void databaseRejectsEmailNotInLowerCaseEvenWhenCodeIsBypassed() {
        // Plain SQL skips Account.create; the CHECK in the migration is the last line of defense
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO accounts (email, password_hash, role) VALUES ('Ala@example.com', 'x', 'CLIENT')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
