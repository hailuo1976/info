package com.company.audit.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a Maven dependency with full metadata.
 * 
 * <p>This class holds all information about a Maven dependency including
 * group ID, artifact ID, version, scope, and additional metadata.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class Dependency {

    private String groupId;
    private String artifactId;
    private String version;
    private String scope;
    private String type;
    private String classifier;
    private boolean optional;
    private LocalDateTime introducedDate;
    private String introducedCommit;
    private String introducedBy;
    private String pomFilePath;

    /**
     * Default constructor.
     */
    public Dependency() {
        this.scope = "compile";
        this.type = "jar";
        this.optional = false;
    }

    /**
     * Creates a dependency with the specified coordinates.
     *
     * @param groupId    The group ID
     * @param artifactId The artifact ID
     * @param version    The version
     */
    public Dependency(String groupId, String artifactId, String version) {
        this();
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
    }

    /**
     * Returns the unique key for this dependency (groupId:artifactId).
     *
     * @return The unique key
     */
    public String getKey() {
        return groupId + ":" + artifactId;
    }

    /**
     * Returns the full coordinate string (groupId:artifactId:version).
     *
     * @return The full coordinate string
     */
    public String getCoordinate() {
        return groupId + ":" + artifactId + ":" + version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dependency that = (Dependency) o;
        return Objects.equals(groupId, that.groupId) &&
               Objects.equals(artifactId, that.artifactId) &&
               Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactId, version);
    }

    @Override
    public String toString() {
        return getCoordinate();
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

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getClassifier() {
        return classifier;
    }

    public void setClassifier(String classifier) {
        this.classifier = classifier;
    }

    public boolean isOptional() {
        return optional;
    }

    public void setOptional(boolean optional) {
        this.optional = optional;
    }

    public LocalDateTime getIntroducedDate() {
        return introducedDate;
    }

    public void setIntroducedDate(LocalDateTime introducedDate) {
        this.introducedDate = introducedDate;
    }

    public String getIntroducedCommit() {
        return introducedCommit;
    }

    public void setIntroducedCommit(String introducedCommit) {
        this.introducedCommit = introducedCommit;
    }

    public String getIntroducedBy() {
        return introducedBy;
    }

    public void setIntroducedBy(String introducedBy) {
        this.introducedBy = introducedBy;
    }

    public String getPomFilePath() {
        return pomFilePath;
    }

    public void setPomFilePath(String pomFilePath) {
        this.pomFilePath = pomFilePath;
    }
}
