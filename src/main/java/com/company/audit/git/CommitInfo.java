package com.company.audit.git;

import java.time.LocalDateTime;

/**
 * Represents information about a Git commit.
 * 
 * <p>This class holds metadata about a commit including hash, author,
 * date, and message.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class CommitInfo {

    private final String hash;
    private final String authorName;
    private final String authorEmail;
    private final LocalDateTime date;
    private final String message;

    /**
     * Creates a CommitInfo with the specified details.
     *
     * @param hash        The commit hash
     * @param authorName  The author name
     * @param authorEmail The author email
     * @param date        The commit date
     * @param message     The commit message
     */
    public CommitInfo(String hash, String authorName, String authorEmail, 
                      LocalDateTime date, String message) {
        this.hash = hash;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.date = date;
        this.message = message;
    }

    /**
     * Returns the short hash (first 7 characters).
     *
     * @return The short hash
     */
    public String getShortHash() {
        return hash != null && hash.length() >= 7 ? hash.substring(0, 7) : hash;
    }

    public String getHash() {
        return hash;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return String.format("%s by %s on %s", getShortHash(), authorName, date);
    }
}
