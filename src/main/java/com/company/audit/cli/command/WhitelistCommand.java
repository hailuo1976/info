package com.company.audit.cli.command;

import com.company.audit.model.WhitelistEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import picocli.CommandLine;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * CLI command for managing the whitelist.
 * 
 * <p>This command provides operations to add, remove, list, and validate
 * whitelist entries.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
@CommandLine.Command(
    name = "whitelist",
    description = "Manage the whitelist of approved components",
    subcommands = {
        WhitelistCommand.AddCommand.class,
        WhitelistCommand.ListCommand.class,
        WhitelistCommand.RemoveCommand.class
    }
)
public class WhitelistCommand implements Callable<Integer> {

    @CommandLine.Option(names = {"--file", "-f"}, description = "Whitelist file path", 
            defaultValue = "./config/whitelist.yml")
    private String filePath;

    public String getFilePath() {
        return filePath;
    }

    @Override
    public Integer call() {
        System.out.println("Use 'whitelist --help' for usage information.");
        return 0;
    }

    /**
     * Command to add a whitelist entry.
     */
    @CommandLine.Command(
        name = "add",
        description = "Add a component to the whitelist"
    )
    public static class AddCommand implements Callable<Integer> {

        @CommandLine.ParentCommand
        private WhitelistCommand parent;

        @CommandLine.Option(names = {"--groupId", "-g"}, description = "Group ID", required = true)
        private String groupId;

        @CommandLine.Option(names = {"--artifactId", "-a"}, description = "Artifact ID", required = true)
        private String artifactId;

        @CommandLine.Option(names = {"--version", "-v"}, description = "Version (use '*' for any version)")
        private String version;

        @CommandLine.Option(names = {"--approval-id"}, description = "Approval ID")
        private String approvalId;

        @CommandLine.Option(names = {"--approver"}, description = "Approver email")
        private String approver;

        @CommandLine.Option(names = {"--license"}, description = "License type")
        private String license;

        @CommandLine.Option(names = {"--expiry"}, description = "Expiry date (yyyy-MM-dd)")
        private String expiryDate;

        @CommandLine.Option(names = {"--description"}, description = "Description")
        private String description;

        @Override
        public Integer call() {
            try {
                System.out.println("=== Adding whitelist entry ===");
                
                File file = new File(parent.getFilePath());
                List<WhitelistEntry> entries = loadWhitelist(file);
                
                WhitelistEntry entry = new WhitelistEntry(groupId, artifactId, version);
                entry.setApprovalId(approvalId);
                entry.setApprover(approver);
                entry.setLicense(license);
                entry.setApprovalDate(LocalDate.now());
                
                if (expiryDate != null) {
                    entry.setExpiryDate(LocalDate.parse(expiryDate));
                }
                
                entry.setDescription(description);
                
                entries.add(entry);
                saveWhitelist(file, entries);
                
                System.out.println("Added: " + entry.getKey() + 
                        (version != null ? ":" + version : ""));
                System.out.println("Whitelist saved to: " + file.getAbsolutePath());
                
                return 0;
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                return 1;
            }
        }
    }

    /**
     * Command to list whitelist entries.
     */
    @CommandLine.Command(
        name = "list",
        description = "List all whitelist entries"
    )
    public static class ListCommand implements Callable<Integer> {

        @CommandLine.ParentCommand
        private WhitelistCommand parent;

        @CommandLine.Option(names = {"--filter"}, description = "Filter by groupId or artifactId")
        private String filter;

        @Override
        public Integer call() {
            try {
                System.out.println("=== Whitelist Entries ===");
                System.out.println();
                
                File file = new File(parent.getFilePath());
                if (!file.exists()) {
                    System.out.println("Whitelist file not found: " + parent.getFilePath());
                    return 0;
                }
                
                List<WhitelistEntry> entries = loadWhitelist(file);
                
                if (entries.isEmpty()) {
                    System.out.println("No entries found.");
                    return 0;
                }
                
                System.out.printf("%-40s %-20s %-15s %-12s%n", 
                        "Coordinate", "Approval ID", "Status", "Expiry");
                System.out.println("-".repeat(90));
                
                for (WhitelistEntry entry : entries) {
                    if (filter != null && !filter.isEmpty()) {
                        if (!entry.getKey().contains(filter)) {
                            continue;
                        }
                    }
                    
                    String coordinate = entry.getKey() + 
                            (entry.getVersion() != null ? ":" + entry.getVersion() : "");
                    String approvalId = entry.getApprovalId() != null ? 
                            entry.getApprovalId() : "N/A";
                    String status = entry.isValid() ? "VALID" : "INVALID";
                    String expiry = entry.getExpiryDate() != null ? 
                            entry.getExpiryDate().toString() : "N/A";
                    
                    System.out.printf("%-40s %-20s %-15s %-12s%n", 
                            coordinate, approvalId, status, expiry);
                }
                
                System.out.println();
                System.out.println("Total entries: " + entries.size());
                
                return 0;
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                return 1;
            }
        }
    }

    /**
     * Command to remove a whitelist entry.
     */
    @CommandLine.Command(
        name = "remove",
        description = "Remove a component from the whitelist"
    )
    public static class RemoveCommand implements Callable<Integer> {

        @CommandLine.ParentCommand
        private WhitelistCommand parent;

        @CommandLine.Option(names = {"--groupId", "-g"}, description = "Group ID", required = true)
        private String groupId;

        @CommandLine.Option(names = {"--artifactId", "-a"}, description = "Artifact ID", required = true)
        private String artifactId;

        @CommandLine.Option(names = {"--version", "-v"}, description = "Version")
        private String version;

        @Override
        public Integer call() {
            try {
                System.out.println("=== Removing whitelist entry ===");
                
                File file = new File(parent.getFilePath());
                if (!file.exists()) {
                    System.err.println("Whitelist file not found: " + parent.getFilePath());
                    return 1;
                }
                
                List<WhitelistEntry> entries = loadWhitelist(file);
                String key = groupId + ":" + artifactId;
                
                boolean removed = entries.removeIf(entry -> {
                    if (!entry.getKey().equals(key)) {
                        return false;
                    }
                    if (version != null && entry.getVersion() != null) {
                        return entry.getVersion().equals(version);
                    }
                    return true;
                });
                
                if (removed) {
                    saveWhitelist(file, entries);
                    System.out.println("Removed: " + key + 
                            (version != null ? ":" + version : ""));
                    System.out.println("Whitelist saved to: " + file.getAbsolutePath());
                } else {
                    System.out.println("Entry not found: " + key);
                }
                
                return removed ? 0 : 1;
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                return 1;
            }
        }
    }

    /**
     * Loads the whitelist from a YAML file.
     */
    private static List<WhitelistEntry> loadWhitelist(File file) {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            Map<String, Object> data = mapper.readValue(file, Map.class);
            
            List<WhitelistEntry> entries = new ArrayList<>();
            List<Map<String, Object>> entryList = (List<Map<String, Object>>) data.get("entries");
            
            if (entryList != null) {
                for (Map<String, Object> entryMap : entryList) {
                    WhitelistEntry entry = new WhitelistEntry();
                    entry.setGroupId((String) entryMap.get("groupId"));
                    entry.setArtifactId((String) entryMap.get("artifactId"));
                    entry.setVersion((String) entryMap.get("version"));
                    entry.setVersionPattern((String) entryMap.get("versionPattern"));
                    entry.setApprovalId((String) entryMap.get("approvalId"));
                    entry.setApprover((String) entryMap.get("approver"));
                    entry.setLicense((String) entryMap.get("license"));
                    entry.setDescription((String) entryMap.get("description"));
                    
                    if (entryMap.get("approvalDate") != null) {
                        entry.setApprovalDate(LocalDate.parse((String) entryMap.get("approvalDate")));
                    }
                    if (entryMap.get("expiryDate") != null) {
                        entry.setExpiryDate(LocalDate.parse((String) entryMap.get("expiryDate")));
                    }
                    if (entryMap.get("status") != null) {
                        entry.setStatus(WhitelistEntry.ApprovalStatus.valueOf(
                                (String) entryMap.get("status")));
                    }
                    
                    entries.add(entry);
                }
            }
            
            return entries;
            
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Saves the whitelist to a YAML file.
     */
    private static void saveWhitelist(File file, List<WhitelistEntry> entries) throws Exception {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            file.createNewFile();
        }
        
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        
        Map<String, Object> data = new HashMap<>();
        List<Map<String, Object>> entryList = new ArrayList<>();
        
        for (WhitelistEntry entry : entries) {
            Map<String, Object> entryMap = new HashMap<>();
            entryMap.put("groupId", entry.getGroupId());
            entryMap.put("artifactId", entry.getArtifactId());
            entryMap.put("version", entry.getVersion());
            entryMap.put("versionPattern", entry.getVersionPattern());
            entryMap.put("approvalId", entry.getApprovalId());
            entryMap.put("approver", entry.getApprover());
            entryMap.put("license", entry.getLicense());
            entryMap.put("description", entry.getDescription());
            entryMap.put("status", entry.getStatus().name());
            
            if (entry.getApprovalDate() != null) {
                entryMap.put("approvalDate", entry.getApprovalDate().toString());
            }
            if (entry.getExpiryDate() != null) {
                entryMap.put("expiryDate", entry.getExpiryDate().toString());
            }
            
            entryList.add(entryMap);
        }
        
        data.put("entries", entryList);
        mapper.writeValue(file, data);
    }
}
