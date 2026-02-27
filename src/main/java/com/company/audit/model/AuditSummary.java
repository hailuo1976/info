package com.company.audit.model;

/**
 * Summary statistics for an audit result.
 * 
 * <p>This class holds summary counts for different dependency statuses.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class AuditSummary {

    private int totalDependencies;
    private int newDependencies;
    private int approvedDependencies;
    private int pendingDependencies;
    private int rejectedDependencies;
    private int removedDependencies;

    /**
     * Default constructor.
     */
    public AuditSummary() {
    }

    /**
     * Increments the approved count.
     */
    public void incrementApproved() {
        this.approvedDependencies++;
    }

    /**
     * Increments the pending count.
     */
    public void incrementPending() {
        this.pendingDependencies++;
    }

    /**
     * Increments the rejected count.
     */
    public void incrementRejected() {
        this.rejectedDependencies++;
    }

    /**
     * Increments the new count.
     */
    public void incrementNew() {
        this.newDependencies++;
    }

    public int getTotalDependencies() {
        return totalDependencies;
    }

    public void setTotalDependencies(int totalDependencies) {
        this.totalDependencies = totalDependencies;
    }

    public int getNewDependencies() {
        return newDependencies;
    }

    public void setNewDependencies(int newDependencies) {
        this.newDependencies = newDependencies;
    }

    public int getApprovedDependencies() {
        return approvedDependencies;
    }

    public void setApprovedDependencies(int approvedDependencies) {
        this.approvedDependencies = approvedDependencies;
    }

    public int getPendingDependencies() {
        return pendingDependencies;
    }

    public void setPendingDependencies(int pendingDependencies) {
        this.pendingDependencies = pendingDependencies;
    }

    public int getRejectedDependencies() {
        return rejectedDependencies;
    }

    public void setRejectedDependencies(int rejectedDependencies) {
        this.rejectedDependencies = rejectedDependencies;
    }

    public int getRemovedDependencies() {
        return removedDependencies;
    }

    public void setRemovedDependencies(int removedDependencies) {
        this.removedDependencies = removedDependencies;
    }
}
