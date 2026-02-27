package com.company.audit.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Configuration for the audit tool.
 * 
 * <p>This class holds all configuration settings for the OSS audit tool
 * including Git settings, scan settings, and file paths.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class AuditConfig {

    private static final Logger logger = LoggerFactory.getLogger(AuditConfig.class);

    private String whitelistPath;
    private String blacklistPath;
    private String outputDirectory;
    private String outputFormat;
    private GitConfig git;
    private ScanConfig scan;
    private List<RepositoryConfig> repositories;

    /**
     * Git configuration settings.
     */
    public static class GitConfig {
        private String username;
        private String password;
        private String token;
        private String proxyHost;
        private int proxyPort;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getProxyHost() {
            return proxyHost;
        }

        public void setProxyHost(String proxyHost) {
            this.proxyHost = proxyHost;
        }

        public int getProxyPort() {
            return proxyPort;
        }

        public void setProxyPort(int proxyPort) {
            this.proxyPort = proxyPort;
        }
    }

    /**
     * Scan configuration settings.
     */
    public static class ScanConfig {
        private boolean includeTestScope;
        private boolean includeProvidedScope;
        private boolean resolveProperties;
        private List<String> excludePatterns;

        public ScanConfig() {
            this.includeTestScope = false;
            this.includeProvidedScope = false;
            this.resolveProperties = true;
            this.excludePatterns = new ArrayList<>();
        }

        public boolean isIncludeTestScope() {
            return includeTestScope;
        }

        public void setIncludeTestScope(boolean includeTestScope) {
            this.includeTestScope = includeTestScope;
        }

        public boolean isIncludeProvidedScope() {
            return includeProvidedScope;
        }

        public void setIncludeProvidedScope(boolean includeProvidedScope) {
            this.includeProvidedScope = includeProvidedScope;
        }

        public boolean isResolveProperties() {
            return resolveProperties;
        }

        public void setResolveProperties(boolean resolveProperties) {
            this.resolveProperties = resolveProperties;
        }

        public List<String> getExcludePatterns() {
            return excludePatterns;
        }

        public void setExcludePatterns(List<String> excludePatterns) {
            this.excludePatterns = excludePatterns;
        }
    }

    /**
     * Repository configuration for batch scanning.
     */
    public static class RepositoryConfig {
        private String name;
        private String url;
        private String branch;
        private String baseCommit;
        private String localPath;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getBranch() {
            return branch;
        }

        public void setBranch(String branch) {
            this.branch = branch;
        }

        public String getBaseCommit() {
            return baseCommit;
        }

        public void setBaseCommit(String baseCommit) {
            this.baseCommit = baseCommit;
        }

        public String getLocalPath() {
            return localPath;
        }

        public void setLocalPath(String localPath) {
            this.localPath = localPath;
        }
    }

    /**
     * Default constructor.
     */
    public AuditConfig() {
        this.outputFormat = "html";
        this.repositories = new ArrayList<>();
        this.scan = new ScanConfig();
    }

    /**
     * Loads configuration from a YAML file.
     *
     * @param filePath The path to the configuration file
     * @return The loaded configuration
     * @throws IOException If loading fails
     */
    public static AuditConfig loadFromFile(String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new IOException("Configuration file not found: " + filePath);
        }
        
        AuditConfig config = mapper.readValue(file, AuditConfig.class);
        logger.info("Loaded configuration from {}", filePath);
        return config;
    }

    /**
     * Saves configuration to a YAML file.
     *
     * @param filePath The path to save the configuration
     * @throws IOException If saving fails
     */
    public void saveToFile(String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.writeValue(new File(filePath), this);
        logger.info("Saved configuration to {}", filePath);
    }

    /**
     * Creates a default configuration.
     *
     * @return The default configuration
     */
    public static AuditConfig createDefault() {
        AuditConfig config = new AuditConfig();
        config.setOutputDirectory("./reports");
        config.setWhitelistPath("./config/whitelist.yml");
        config.setBlacklistPath("./config/blacklist.yml");
        return config;
    }

    public String getWhitelistPath() {
        return whitelistPath;
    }

    public void setWhitelistPath(String whitelistPath) {
        this.whitelistPath = whitelistPath;
    }

    public String getBlacklistPath() {
        return blacklistPath;
    }

    public void setBlacklistPath(String blacklistPath) {
        this.blacklistPath = blacklistPath;
    }

    public String getOutputDirectory() {
        return outputDirectory;
    }

    public void setOutputDirectory(String outputDirectory) {
        this.outputDirectory = outputDirectory;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }

    public GitConfig getGit() {
        return git;
    }

    public void setGit(GitConfig git) {
        this.git = git;
    }

    public ScanConfig getScan() {
        return scan;
    }

    public void setScan(ScanConfig scan) {
        this.scan = scan;
    }

    public List<RepositoryConfig> getRepositories() {
        return repositories;
    }

    public void setRepositories(List<RepositoryConfig> repositories) {
        this.repositories = repositories;
    }
}
