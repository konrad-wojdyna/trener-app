package io.github.konradwojdyna.trenerapp.auth.service;

import io.github.konradwojdyna.trenerapp.auth.persistence.AccountRepository;
import io.github.konradwojdyna.trenerapp.auth.persistence.Role;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Startup rules without a database: the repository is a mock. */
class TrainerAccountInitializerTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    @Test
    void failsWhenNoTrainerAndNoSettings() {
        when(accounts.existsByRole(Role.TRAINER)).thenReturn(false);
        var initializer = new TrainerAccountInitializer(accounts, encoder, new TrainerAccountProperties("", ""));

        assertThatThrownBy(() -> initializer.run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TRAINER_EMAIL");
        verify(accounts, never()).save(any());
    }

    @Test
    void failsWhenPasswordIsTooShort() {
        when(accounts.existsByRole(Role.TRAINER)).thenReturn(false);
        var initializer = new TrainerAccountInitializer(accounts, encoder,
                new TrainerAccountProperties("trainer@example.com", "short"));

        assertThatThrownBy(() -> initializer.run(null)).isInstanceOf(IllegalStateException.class);
        verify(accounts, never()).save(any());
    }

    @Test
    void doesNothingWhenTrainerExistsEvenWithoutSettings() {
        when(accounts.existsByRole(Role.TRAINER)).thenReturn(true);
        var initializer = new TrainerAccountInitializer(accounts, encoder, new TrainerAccountProperties("", ""));

        initializer.run(null);

        verify(accounts, never()).save(any());
    }
}
