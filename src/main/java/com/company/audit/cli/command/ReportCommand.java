package com.company.audit.cli.command;

import com.company.audit.model.AuditDetail;
import com.company.audit.model.AuditResult;
import com.company.audit.report.ReportGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import picocli.CommandLine;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * CLI command for generating reports from existing scan results.
 * 
 * <p>This command generates reports from previously saved scan results.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
@CommandLine.Command(
    name = "report",
    description = "Generate report from existing scan result"
)
public class ReportCommand implements Callable<Integer> {

    @CommandLine.Option(names = {"--input", "-i"}, description = "Input scan result file (JSON)", required = true)
    private String inputFile;

    @CommandLine.Option(names = {"--output", "-o"}, description = "Output directory", defaultValue = "./reports")
    private String outputDirectory;

    @CommandLine.Option(names = {"--format", "-f"}, description = "Output format (html/json/excel)", defaultValue = "html")
    private String outputFormat;

    /**
     * Executes the report command.
     *
     * @return Exit code (0 for success, non-zero for failure)
     */
    @Override
    public Integer call() {
        try {
            System.out.println("=== OSS Audit Tool - Report Generation ===");
            System.out.println();
            
            File jsonFile = new File(inputFile);
            if (!jsonFile.exists()) {
                System.err.println("Error: Input file not found: " + inputFile);
                return 1;
            }
            
            System.out.println("Loading scan result from: " + inputFile);
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            AuditResult result = mapper.readValue(jsonFile, AuditResult.class);
            
            System.out.println("Generating " + outputFormat.toUpperCase() + " report...");
            ReportGenerator generator = new ReportGenerator(outputDirectory);
            String reportPath = generator.generateReport(result, outputFormat);
            
            System.out.println("Report generated: " + reportPath);
            System.out.println();
            System.out.println("=== Report generation completed ===");
            
            return 0;
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
