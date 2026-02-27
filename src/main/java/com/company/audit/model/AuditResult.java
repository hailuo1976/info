package com.company.audit.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the result of an audit scan.
 * 
 * <p>This class holds all information about an audit scan including
 * scan metadata, summary statistics, and detailed audit results.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class AuditResult {

    private String scanId;
    private LocalDateTime scanTime;
    private String repository;
    private String branch;
    private String commit;
    private String baseCommit;
    private AuditSummary summary;
    private List<AuditDetail> details;
    private List<String> errors;

    /**
     * Default constructor.
     */
    public AuditResult() {
        this.scanTime = LocalDateTime.now();
        this.details = new ArrayList<>();
        this.errors = new ArrayList<>();
        this.summary = new AuditSummary();
    }

    /**
     * Adds an audit detail to the result.
     *
     * @param detail The audit detail to add
     */
    public void addDetail(AuditDetail detail) {
        details.add(detail);
        updateSummary(detail);
    }

    /**
     * Updates the summary based on the audit detail.
     *
     * @param detail The audit detail
     */
    private void updateSummary(AuditDetail detail) {
        summary.setTotalDependencies(details.size());
        
        switch (detail.getStatus()) {
            case APPROVED:
                summary.incrementApproved();
                break;
            case PENDING:
                summary.incrementPending();
                break;
            case REJECTED:
                summary.incrementRejected();
                break;
            case NEW:
                summary.incrementNew();
                break;
        }
    }

    /**
     * Adds an error message.
     *
     * @param error The error message
     */
    public void addError(String error) {
        errors.add(error);
    }

    /**
     * Checks if the audit passed (no rejected dependencies).
     *
     * @return true if passed, false otherwise
     */
    public boolean isPassed() {
        return summary.getRejectedDependencies() == 0 && errors.isEmpty();
    }

    public String getScanId() {
        return scanId;
    }

    public void setScanId(String scanId) {
        this.scanId = scanId;
    }

    public LocalDateTime getScanTime() {
        return scanTime;
    }

    public void setScanTime(LocalDateTime scanTime) {
        this.scanTime = scanTime;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getCommit() {
        return commit;
    }

    public void setCommit(String commit) {
        this.commit = commit;
    }

    public String getBaseCommit() {
        return baseCommit;
    }

    public void setBaseCommit(String baseCommit) {
        this.baseCommit = baseCommit;
    }

    public AuditSummary getSummary() {
        return summary;
    }

    public void setSummary(AuditSummary summary) {
        this.summary = summary;
    }

    public List<AuditDetail> getDetails() {
        return details;
    }

    public void setDetails(List<AuditDetail> details) {
        this.details = details;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
