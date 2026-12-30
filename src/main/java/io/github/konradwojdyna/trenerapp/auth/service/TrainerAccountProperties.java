package io.github.konradwojdyna.trenerapp.auth.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Values of app.trainer.* from application.properties, filled from TRAINER_EMAIL and TRAINER_PASSWORD. */
@ConfigurationProperties("app.trainer")
public record TrainerAccountProperties(String email, String password) {

    boolean isComplete() {
        return email != null && !email.isBlank() && password != null && !password.isBlank();
    }

    // A record prints all its fields by default. The password must never reach the logs (N-06).
    @Override
    public String toString() {
        return "TrainerAccountProperties[email=" + email + ", password=***]";
    }
}
