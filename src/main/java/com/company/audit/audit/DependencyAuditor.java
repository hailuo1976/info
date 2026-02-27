package com.company.audit.audit;

import com.company.audit.model.AuditDetail;
import com.company.audit.model.BlacklistEntry;
import com.company.audit.model.Dependency;
import com.company.audit.model.WhitelistEntry;
import com.company.audit.config.AuditConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Auditor for checking dependencies against whitelist and blacklist.
 * 
 * <p>This class performs audit checks on dependencies to determine if they
 * are approved, pending, or rejected based on whitelist and blacklist entries.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class DependencyAuditor {

    private static final Logger logger = LoggerFactory.getLogger(DependencyAuditor.class);

    private final List<WhitelistEntry> whitelist;
    private final List<BlacklistEntry> blacklist;
    private final ObjectMapper yamlMapper;

    /**
     * Creates a DependencyAuditor with the specified configuration.
     *
     * @param config The audit configuration
     */
    public DependencyAuditor(AuditConfig config) {
        this.whitelist = new ArrayList<>();
        this.blacklist = new ArrayList<>();
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        
        loadWhitelist(config.getWhitelistPath());
        loadBlacklist(config.getBlacklistPath());
    }

    /**
     * Creates a DependencyAuditor with specified whitelist and blacklist.
     *
     * @param whitelist The list of whitelist entries
     * @param blacklist The list of blacklist entries
     */
    public DependencyAuditor(List<WhitelistEntry> whitelist, List<BlacklistEntry> blacklist) {
        this.whitelist = whitelist != null ? whitelist : new ArrayList<>();
        this.blacklist = blacklist != null ? blacklist : new ArrayList<>();
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
    }

    /**
     * Loads the whitelist from a YAML file.
     *
     * @param filePath The path to the whitelist file
     */
    private void loadWhitelist(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            logger.warn("Whitelist file path not specified");
            return;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            logger.warn("Whitelist file not found: {}", filePath);
            return;
        }
        
        try {
            WhitelistWrapper wrapper = yamlMapper.readValue(file, WhitelistWrapper.class);
            if (wrapper != null && wrapper.getEntries() != null) {
                whitelist.addAll(wrapper.getEntries());
                logger.info("Loaded {} whitelist entries from {}", whitelist.size(), filePath);
            }
        } catch (IOException e) {
            logger.error("Failed to load whitelist from {}: {}", filePath, e.getMessage());
        }
    }

    /**
     * Loads the blacklist from a YAML file.
     *
     * @param filePath The path to the blacklist file
     */
    private void loadBlacklist(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            logger.warn("Blacklist file path not specified");
            return;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            logger.warn("Blacklist file not found: {}", filePath);
            return;
        }
        
        try {
            BlacklistWrapper wrapper = yamlMapper.readValue(file, BlacklistWrapper.class);
            if (wrapper != null && wrapper.getEntries() != null) {
                blacklist.addAll(wrapper.getEntries());
                logger.info("Loaded {} blacklist entries from {}", blacklist.size(), filePath);
            }
        } catch (IOException e) {
            logger.error("Failed to load blacklist from {}: {}", filePath, e.getMessage());
        }
    }

    /**
     * Audits a single dependency.
     *
     * @param dependency The dependency to audit
     * @return The audit detail
     */
    public AuditDetail auditDependency(Dependency dependency) {
        AuditDetail detail = new AuditDetail(dependency);
        
        BlacklistEntry blacklistMatch = findBlacklistMatch(dependency);
        if (blacklistMatch != null) {
            detail.setStatus(AuditDetail.AuditStatus.REJECTED);
            detail.setMatchedBlacklistReason(blacklistMatch.getReason());
            detail.setMatchedCveId(blacklistMatch.getCveId());
            detail.setRecommendation(buildBlacklistRecommendation(blacklistMatch));
            return detail;
        }
        
        WhitelistEntry whitelistMatch = findWhitelistMatch(dependency);
        if (whitelistMatch != null) {
            if (whitelistMatch.isValid()) {
                detail.setStatus(AuditDetail.AuditStatus.APPROVED);
                detail.setMatchedWhitelistId(whitelistMatch.getApprovalId());
                detail.setRecommendation("Component is approved for use.");
            } else {
                detail.setStatus(AuditDetail.AuditStatus.REJECTED);
                detail.setRecommendation("Component approval has expired or is not valid.");
            }
            return detail;
        }
        
        detail.setStatus(AuditDetail.AuditStatus.PENDING);
        detail.setRecommendation("Component is not in whitelist. Please submit approval request.");
        
        return detail;
    }

    /**
     * Audits a list of dependencies.
     *
     * @param dependencies The dependencies to audit
     * @return List of audit details
     */
    public List<AuditDetail> auditDependencies(List<Dependency> dependencies) {
        List<AuditDetail> details = new ArrayList<>();
        
        for (Dependency dep : dependencies) {
            AuditDetail detail = auditDependency(dep);
            details.add(detail);
        }
        
        logger.info("Audited {} dependencies", details.size());
        return details;
    }

    /**
     * Audits only new dependencies (not in baseline).
     *
     * @param allDependencies  All current dependencies
     * @param newDependencies  Only new dependencies
     * @return List of audit details for new dependencies
     */
    public List<AuditDetail> auditNewDependencies(List<Dependency> allDependencies, 
                                                   List<Dependency> newDependencies) {
        List<AuditDetail> details = new ArrayList<>();
        
        for (Dependency dep : newDependencies) {
            AuditDetail detail = auditDependency(dep);
            detail.setNew(true);
            details.add(detail);
        }
        
        logger.info("Audited {} new dependencies", details.size());
        return details;
    }

    /**
     * Finds a matching whitelist entry for the dependency.
     *
     * @param dependency The dependency to match
     * @return The matching whitelist entry, or null if not found
     */
    private WhitelistEntry findWhitelistMatch(Dependency dependency) {
        for (WhitelistEntry entry : whitelist) {
            if (entry.matches(dependency)) {
                return entry;
            }
        }
        return null;
    }

    /**
     * Finds a matching blacklist entry for the dependency.
     *
     * @param dependency The dependency to match
     * @return The matching blacklist entry, or null if not found
     */
    private BlacklistEntry findBlacklistMatch(Dependency dependency) {
        for (BlacklistEntry entry : blacklist) {
            if (entry.matches(dependency)) {
                return entry;
            }
        }
        return null;
    }

    /**
     * Builds a recommendation string for a blacklisted component.
     *
     * @param entry The blacklist entry
     * @return The recommendation string
     */
    private String buildBlacklistRecommendation(BlacklistEntry entry) {
        StringBuilder sb = new StringBuilder();
        sb.append("This component is blacklisted. Reason: ");
        sb.append(entry.getReason() != null ? entry.getReason() : "Unknown");
        
        if (entry.getCveId() != null) {
            sb.append(". CVE: ").append(entry.getCveId());
        }
        
        sb.append(". Please remove this dependency.");
        return sb.toString();
    }

    /**
     * Gets the whitelist entries.
     *
     * @return The whitelist
     */
    public List<WhitelistEntry> getWhitelist() {
        return whitelist;
    }

    /**
     * Gets the blacklist entries.
     *
     * @return The blacklist
     */
    public List<BlacklistEntry> getBlacklist() {
        return blacklist;
    }

    /**
     * Adds a whitelist entry.
     *
     * @param entry The entry to add
     */
    public void addWhitelistEntry(WhitelistEntry entry) {
        whitelist.add(entry);
    }

    /**
     * Adds a blacklist entry.
     *
     * @param entry The entry to add
     */
    public void addBlacklistEntry(BlacklistEntry entry) {
        blacklist.add(entry);
    }

    /**
     * Wrapper class for YAML whitelist deserialization.
     */
    private static class WhitelistWrapper {
        private List<WhitelistEntry> entries;

        public List<WhitelistEntry> getEntries() {
            return entries;
        }

        public void setEntries(List<WhitelistEntry> entries) {
            this.entries = entries;
        }
    }

    /**
     * Wrapper class for YAML blacklist deserialization.
     */
    private static class BlacklistWrapper {
        private List<BlacklistEntry> entries;

        public List<BlacklistEntry> getEntries() {
            return entries;
        }

        public void setEntries(List<BlacklistEntry> entries) {
            this.entries = entries;
        }
    }
}
