package com.company.audit.model;

/**
 * Detailed audit result for a single dependency.
 * 
 * <p>This class holds audit information for a specific dependency including
 * its status, matching whitelist/blacklist entries, and recommendations.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class AuditDetail {

    private Dependency dependency;
    private AuditStatus status;
    private String matchedWhitelistId;
    private String matchedBlacklistReason;
    private String matchedCveId;
    private String recommendation;
    private boolean isNew;

    /**
     * Audit status enumeration.
     */
    public enum AuditStatus {
        APPROVED,
        PENDING,
        REJECTED,
        NEW,
        UNKNOWN
    }

    /**
     * Default constructor.
     */
    public AuditDetail() {
        this.status = AuditStatus.UNKNOWN;
        this.isNew = false;
    }

    /**
     * Creates an audit detail for the specified dependency.
     *
     * @param dependency The dependency
     */
    public AuditDetail(Dependency dependency) {
        this();
        this.dependency = dependency;
    }

    /**
     * Returns the status icon for display.
     *
     * @return The status icon
     */
    public String getStatusIcon() {
        switch (status) {
            case APPROVED:
                return "✓";
            case PENDING:
                return "⚠";
            case REJECTED:
                return "✗";
            case NEW:
                return "+";
            default:
                return "?";
        }
    }

    /**
     * Returns a formatted status string.
     *
     * @return The formatted status
     */
    public String getFormattedStatus() {
        return String.format("[%s] %s", getStatusIcon(), status);
    }

    public Dependency getDependency() {
        return dependency;
    }

    public void setDependency(Dependency dependency) {
        this.dependency = dependency;
    }

    public AuditStatus getStatus() {
        return status;
    }

    public void setStatus(AuditStatus status) {
        this.status = status;
    }

    public String getMatchedWhitelistId() {
        return matchedWhitelistId;
    }

    public void setMatchedWhitelistId(String matchedWhitelistId) {
        this.matchedWhitelistId = matchedWhitelistId;
    }

    public String getMatchedBlacklistReason() {
        return matchedBlacklistReason;
    }

    public void setMatchedBlacklistReason(String matchedBlacklistReason) {
        this.matchedBlacklistReason = matchedBlacklistReason;
    }

    public String getMatchedCveId() {
        return matchedCveId;
    }

    public void setMatchedCveId(String matchedCveId) {
        this.matchedCveId = matchedCveId;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }
}
