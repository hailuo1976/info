package com.company.audit.cli;

import com.company.audit.cli.command.ReportCommand;
import com.company.audit.cli.command.ScanCommand;
import com.company.audit.cli.command.WhitelistCommand;
import picocli.CommandLine;

/**
 * Main CLI Command for OSS Audit Tool
 * 
 * <p>Provides the root command with subcommands for scanning, reporting,
 * and whitelist management.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
@CommandLine.Command(
    name = "oss-audit",
    description = "Open Source Component Audit Tool",
    version = "1.0.0",
    subcommands = {
        ScanCommand.class,
        ReportCommand.class,
        WhitelistCommand.class
    },
    mixinStandardHelpOptions = true
)
public class AuditCommand implements Runnable {

    /**
     * Default execution when no subcommand is specified.
     */
    @Override
    public void run() {
        System.out.println("OSS Audit Tool - Open Source Component Audit Tool");
        System.out.println("Use 'oss-audit --help' for usage information.");
    }
}
