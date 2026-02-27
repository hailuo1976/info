package com.company.audit;

import com.company.audit.cli.AuditCommand;
import picocli.CommandLine;

/**
 * OSS Audit Tool - Main Entry Point
 * 
 * <p>This tool audits open source components in Maven projects from Git repositories,
 * ensuring all introduced components are properly registered and approved.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class OssAuditTool {

    /**
     * Main entry point for the OSS Audit Tool.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new AuditCommand()).execute(args);
        System.exit(exitCode);
    }
}
