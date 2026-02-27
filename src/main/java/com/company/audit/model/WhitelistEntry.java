package com.company.audit.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a whitelist entry for an approved open source component.
 * 
 * <p>This class holds information about an approved dependency including
 * approval ID, date, approver, license, and expiry information.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class WhitelistEntry {

    private String groupId;
    private String artifactId;
    private String version;
    private String versionPattern;
    private String approvalId;
    private LocalDate approvalDate;
    private String approver;
    private String license;
    private ApprovalStatus status;
    private LocalDate expiryDate;
    private String description;

    /**
     * Approval status enumeration.
     */
    public enum ApprovalStatus {
        APPROVED,
        PENDING,
        REJECTED,
        EXPIRED
    }

    /**
     * Default constructor.
     */
    public WhitelistEntry() {
        this.status = ApprovalStatus.APPROVED;
    }

    /**
     * Creates a whitelist entry with the specified coordinates.
     *
     * @param groupId    The group ID
     * @param artifactId The artifact ID
     * @param version    The version
     */
    public WhitelistEntry(String groupId, String artifactId, String version) {
        this();
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
    }

    /**
     * Checks if this entry matches the given dependency.
     *
     * @param dependency The dependency to check
     * @return true if matches, false otherwise
     */
    public boolean matches(Dependency dependency) {
        if (!Objects.equals(groupId, dependency.getGroupId()) ||
            !Objects.equals(artifactId, dependency.getArtifactId())) {
            return false;
        }
        
        if (versionPattern != null && !versionPattern.isEmpty()) {
            return dependency.getVersion().matches(versionPattern);
        }
        
        return version == null || version.isEmpty() || 
               version.equals(dependency.getVersion()) ||
               "*".equals(version);
    }

    /**
     * Checks if this entry is currently valid.
     *
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        if (status != ApprovalStatus.APPROVED) {
            return false;
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            return false;
        }
        return true;
    }

    /**
     * Returns the unique key for this entry (groupId:artifactId).
     *
     * @return The unique key
     */
    public String getKey() {
        return groupId + ":" + artifactId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public void setArtifactId(String artifactId) {
        this.artifactId = artifactId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getVersionPattern() {
        return versionPattern;
    }

    public void setVersionPattern(String versionPattern) {
        this.versionPattern = versionPattern;
    }

    public String getApprovalId() {
        return approvalId;
    }

    public void setApprovalId(String approvalId) {
        this.approvalId = approvalId;
    }

    public LocalDate getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDate approvalDate) {
        this.approvalDate = approvalDate;
    }

    public String getApprover() {
        return approver;
    }

    public void setApprover(String approver) {
        this.approver = approver;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
        this.status = status;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
