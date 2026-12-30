package io.github.konradwojdyna.trenerapp.auth.service;

/**
 * Password rules from N-02: at least 8 characters, at most 128 (the requirement asks for a maximum
 * of at least 64). No rules about character types.
 * <p>
 * Rejecting passwords from leak lists (also N-02) comes with the first form where users set
 * their own password (W-02, W-06).
 */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 128;

    private PasswordPolicy() {
    }

    /** Length counted in characters as a user sees them, so "ł" or an emoji counts as one. */
    public static boolean hasAllowedLength(String password) {
        int length = password.codePointCount(0, password.length());
        return length >= MIN_LENGTH && length <= MAX_LENGTH;
    }
}
