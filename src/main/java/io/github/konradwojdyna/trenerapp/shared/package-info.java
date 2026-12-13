/**
 * Technical code shared by all modules: error handling, security configuration,
 * clock and time zone, common response types.
 * <p>
 * Contains no business logic and depends on no other module (ADR-0006).
 */
@ApplicationModule(allowedDependencies = {})
package io.github.konradwojdyna.trenerapp.shared;

import org.springframework.modulith.ApplicationModule;