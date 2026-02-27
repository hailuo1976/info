package com.company.audit.cli.command;

import com.company.audit.audit.DependencyAuditor;
import com.company.audit.config.AuditConfig;
import com.company.audit.diff.DependencyChangeDetector;
import com.company.audit.git.GitException;
import com.company.audit.git.GitScanner;
import com.company.audit.model.AuditDetail;
import com.company.audit.model.AuditResult;
import com.company.audit.model.Dependency;
import com.company.audit.pom.PomParser;
import com.company.audit.report.ReportGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

/**
 * CLI command for scanning repositories.
 * 
 * <p>This command scans a Git repository for Maven dependencies
 * and performs audit checks.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
@CommandLine.Command(
    name = "scan",
    description = "Scan a Git repository for open source components"
)
public class ScanCommand implements Callable<Integer> {

    private static final Logger logger = LoggerFactory.getLogger(ScanCommand.class);

    @CommandLine.Option(names = {"--repo", "-r"}, description = "Repository URL", required = true)
    private String repositoryUrl;

    @CommandLine.Option(names = {"--branch", "-b"}, description = "Branch to scan", defaultValue = "main")
    private String branch;

    @CommandLine.Option(names = {"--base-commit"}, description = "Base commit for comparison")
    private String baseCommit;

    @CommandLine.Option(names = {"--local-path"}, description = "Local path to clone repository")
    private String localPath;

    @CommandLine.Option(names = {"--config", "-c"}, description = "Configuration file path")
    private String configPath;

    @CommandLine.Option(names = {"--whitelist"}, description = "Whitelist file path")
    private String whitelistPath;

    @CommandLine.Option(names = {"--blacklist"}, description = "Blacklist file path")
    private String blacklistPath;

    @CommandLine.Option(names = {"--output", "-o"}, description = "Output directory", defaultValue = "./reports")
    private String outputDirectory;

    @CommandLine.Option(names = {"--format", "-f"}, description = "Output format (html/json/excel)", defaultValue = "html")
    private String outputFormat;

    @CommandLine.Option(names = {"--username"}, description = "Git username")
    private String username;

    @CommandLine.Option(names = {"--password"}, description = "Git password")
    private String password;

    @CommandLine.Option(names = {"--token"}, description = "Git personal access token")
    private String token;

    @CommandLine.Option(names = {"--include-test"}, description = "Include test scope dependencies")
    private boolean includeTestScope;

    @CommandLine.Option(names = {"--include-provided"}, description = "Include provided scope dependencies")
    private boolean includeProvidedScope;

    @CommandLine.Option(names = {"--verbose", "-v"}, description = "Verbose output")
    private boolean verbose;

    /**
     * Executes the scan command.
     *
     * @return Exit code (0 for success, non-zero for failure)
     */
    @Override
    public Integer call() {
        try {
            System.out.println("=== OSS Audit Tool - Repository Scan ===");
            System.out.println();
            
            AuditConfig config = loadConfiguration();
            
            GitScanner gitScanner = createGitScanner(config);
            String repoPath = localPath != null ? localPath : 
                    System.getProperty("java.io.tmpdir") + File.separator + "oss-audit-" + 
                    UUID.randomUUID().toString().substring(0, 8);
            
            System.out.println("Cloning/opening repository: " + repositoryUrl);
            gitScanner.cloneOrOpen(repoPath);
            
            System.out.println("Checking out branch: " + branch);
            gitScanner.checkoutBranch(branch);
            
            String currentCommit = gitScanner.getCurrentCommit();
            System.out.println("Current commit: " + currentCommit);
            
            PomParser pomParser = createPomParser(config);
            
            System.out.println("Scanning POM files...");
            List<Dependency> currentDependencies = pomParser.parseAllPomFiles(gitScanner.getLocalPath());
            System.out.println("Found " + currentDependencies.size() + " dependencies");
            
            List<Dependency> newDependencies = currentDependencies;
            
            if (baseCommit != null && !baseCommit.isEmpty()) {
                System.out.println("Comparing with base commit: " + baseCommit);
                gitScanner.checkoutCommit(baseCommit);
                List<Dependency> baselineDependencies = pomParser.parseAllPomFiles(gitScanner.getLocalPath());
                
                gitScanner.checkoutBranch(branch);
                
                DependencyChangeDetector detector = new DependencyChangeDetector();
                DependencyChangeDetector.ChangeResult changes = detector.detectChanges(
                        baselineDependencies, currentDependencies);
                
                newDependencies = changes.getAddedDependencies();
                System.out.println("Detected " + newDependencies.size() + " new dependencies");
            }
            
            System.out.println("Performing audit check...");
            DependencyAuditor auditor = createAuditor(config);
            List<AuditDetail> auditDetails = auditor.auditNewDependencies(currentDependencies, newDependencies);
            
            AuditResult result = createAuditResult(gitScanner, currentCommit, auditDetails);
            
            System.out.println();
            printSummary(result);
            
            System.out.println();
            System.out.println("Generating report...");
            ReportGenerator reportGenerator = new ReportGenerator(outputDirectory);
            String reportPath = reportGenerator.generateReport(result, outputFormat);
            System.out.println("Report generated: " + reportPath);
            
            gitScanner.close();
            
            System.out.println();
            System.out.println("=== Scan completed ===");
            
            return result.isPassed() ? 0 : 1;
            
        } catch (GitException e) {
            System.err.println("Git error: " + e.getMessage());
            logger.error("Git error", e);
            return 2;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            logger.error("Error", e);
            return 1;
        }
    }

    /**
     * Loads the configuration.
     */
    private AuditConfig loadConfiguration() {
        if (configPath != null) {
            try {
                return AuditConfig.loadFromFile(configPath);
            } catch (Exception e) {
                System.err.println("Warning: Failed to load config file: " + e.getMessage());
            }
        }
        return AuditConfig.createDefault();
    }

    /**
     * Creates a Git scanner.
     */
    private GitScanner createGitScanner(AuditConfig config) {
        String user = username;
        String pass = password;
        String tok = token;
        
        if (config.getGit() != null) {
            if (user == null) user = config.getGit().getUsername();
            if (pass == null) pass = config.getGit().getPassword();
            if (tok == null) tok = config.getGit().getToken();
        }
        
        return new GitScanner(repositoryUrl, user, pass, tok);
    }

    /**
     * Creates a POM parser.
     */
    private PomParser createPomParser(AuditConfig config) {
        boolean includeTest = includeTestScope;
        boolean includeProvided = includeProvidedScope;
        
        if (config.getScan() != null) {
            if (!includeTest) includeTest = config.getScan().isIncludeTestScope();
            if (!includeProvided) includeProvided = config.getScan().isIncludeProvidedScope();
        }
        
        return new PomParser(includeTest, includeProvided, true);
    }

    /**
     * Creates a dependency auditor.
     */
    private DependencyAuditor createAuditor(AuditConfig config) {
        String whitelist = whitelistPath != null ? whitelistPath : config.getWhitelistPath();
        String blacklist = blacklistPath != null ? blacklistPath : config.getBlacklistPath();
        
        AuditConfig auditConfig = new AuditConfig();
        auditConfig.setWhitelistPath(whitelist);
        auditConfig.setBlacklistPath(blacklist);
        
        return new DependencyAuditor(auditConfig);
    }

    /**
     * Creates an audit result.
     */
    private AuditResult createAuditResult(GitScanner gitScanner, String commit, 
                                          List<AuditDetail> auditDetails) {
        AuditResult result = new AuditResult();
        result.setScanId("SCAN-" + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")));
        result.setRepository(repositoryUrl);
        result.setBranch(branch);
        result.setCommit(commit);
        result.setBaseCommit(baseCommit);
        
        for (AuditDetail detail : auditDetails) {
            result.addDetail(detail);
        }
        
        return result;
    }

    /**
     * Prints the audit summary.
     */
    private void printSummary(AuditResult result) {
        System.out.println();
        System.out.println("=== Audit Summary ===");
        System.out.println("Total dependencies: " + result.getSummary().getTotalDependencies());
        System.out.println("New dependencies: " + result.getSummary().getNewDependencies());
        System.out.println("Approved: " + result.getSummary().getApprovedDependencies() + " ✓");
        System.out.println("Pending: " + result.getSummary().getPendingDependencies() + " ⚠");
        System.out.println("Rejected: " + result.getSummary().getRejectedDependencies() + " ✗");
        
        if (result.getSummary().getRejectedDependencies() > 0) {
            System.out.println();
            System.out.println("!!! AUDIT FAILED: There are rejected dependencies !!!");
        } else if (result.getSummary().getPendingDependencies() > 0) {
            System.out.println();
            System.out.println("!!! WARNING: There are pending dependencies that need approval !!!");
        } else {
            System.out.println();
            System.out.println("✓ AUDIT PASSED: All dependencies are approved");
        }
    }
}
