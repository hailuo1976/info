package com.company.audit.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a blacklist entry for a prohibited open source component.
 * 
 * <p>This class holds information about a prohibited dependency including
 * the reason for prohibition and related CVE information.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class BlacklistEntry {

    private String groupId;
    private String artifactId;
    private String version;
    private String versionPattern;
    private String reason;
    private String cveId;
    private String severity;
    private LocalDateTime addedDate;
    private String addedBy;

    /**
     * Severity levels for blacklisted components.
     */
    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    /**
     * Default constructor.
     */
    public BlacklistEntry() {
    }

    /**
     * Creates a blacklist entry with the specified coordinates.
     *
     * @param groupId    The group ID
     * @param artifactId The artifact ID
     * @param version    The version
     */
    public BlacklistEntry(String groupId, String artifactId, String version) {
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCveId() {
        return cveId;
    }

    public void setCveId(String cveId) {
        this.cveId = cveId;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(String addedBy) {
        this.addedBy = addedBy;
    }
}
