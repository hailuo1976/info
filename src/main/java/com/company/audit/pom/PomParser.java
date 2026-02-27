package com.company.audit.pom;

import com.company.audit.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Parser for Maven POM files.
 * 
 * <p>This class provides functionality to locate and parse pom.xml files,
 * extracting dependencies including version resolution from properties.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class PomParser {

    private static final Logger logger = LoggerFactory.getLogger(PomParser.class);
    private static final String POM_FILE_NAME = "pom.xml";

    private final MavenXpp3Reader reader;
    private final boolean includeTestScope;
    private final boolean includeProvidedScope;
    private final boolean resolveProperties;

    /**
     * Creates a PomParser with default settings.
     */
    public PomParser() {
        this(false, false, true);
    }

    /**
     * Creates a PomParser with specified settings.
     *
     * @param includeTestScope   Whether to include test scope dependencies
     * @param includeProvidedScope Whether to include provided scope dependencies
     * @param resolveProperties  Whether to resolve property placeholders
     */
    public PomParser(boolean includeTestScope, boolean includeProvidedScope, boolean resolveProperties) {
        this.reader = new MavenXpp3Reader();
        this.includeTestScope = includeTestScope;
        this.includeProvidedScope = includeProvidedScope;
        this.resolveProperties = resolveProperties;
    }

    /**
     * Finds all pom.xml files in the specified directory.
     *
     * @param directory The directory to search
     * @return List of pom.xml file paths
     */
    public List<Path> findPomFiles(File directory) {
        List<Path> pomFiles = new ArrayList<>();
        
        try (Stream<Path> paths = Files.walk(directory.toPath())) {
            pomFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals(POM_FILE_NAME))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Failed to walk directory: {}", directory, e);
        }
        
        logger.info("Found {} pom.xml files in {}", pomFiles.size(), directory);
        return pomFiles;
    }

    /**
     * Parses a single pom.xml file and extracts dependencies.
     *
     * @param pomFile The pom.xml file
     * @return List of dependencies
     * @throws PomParseException If parsing fails
     */
    public List<Dependency> parsePomFile(File pomFile) throws PomParseException {
        return parsePomFile(pomFile.toPath());
    }

    /**
     * Parses a single pom.xml file and extracts dependencies.
     *
     * @param pomPath The path to pom.xml
     * @return List of dependencies
     * @throws PomParseException If parsing fails
     */
    public List<Dependency> parsePomFile(Path pomPath) throws PomParseException {
        logger.debug("Parsing POM file: {}", pomPath);
        
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(pomPath.toFile()), StandardCharsets.UTF_8)) {
            
            Model model = this.reader.read(reader);
            Properties properties = buildProperties(model);
            
            List<Dependency> dependencies = new ArrayList<>();
            
            for (org.apache.maven.model.Dependency mavenDep : model.getDependencies()) {
                Dependency dependency = convertDependency(mavenDep, properties);
                dependency.setPomFilePath(pomPath.toString());
                
                if (shouldIncludeDependency(dependency)) {
                    dependencies.add(dependency);
                }
            }
            
            if (model.getDependencyManagement() != null) {
                for (org.apache.maven.model.Dependency mavenDep : 
                        model.getDependencyManagement().getDependencies()) {
                    Dependency dependency = convertDependency(mavenDep, properties);
                    dependency.setPomFilePath(pomPath.toString());
                    
                    if (shouldIncludeDependency(dependency)) {
                        dependencies.add(dependency);
                    }
                }
            }
            
            logger.debug("Found {} dependencies in {}", dependencies.size(), pomPath);
            return dependencies;
            
        } catch (IOException | XmlPullParserException e) {
            throw new PomParseException("Failed to parse POM file: " + pomPath, e);
        }
    }

    /**
     * Parses all pom.xml files in a directory and extracts dependencies.
     *
     * @param directory The directory to search
     * @return List of all dependencies
     */
    public List<Dependency> parseAllPomFiles(File directory) {
        List<Dependency> allDependencies = new ArrayList<>();
        List<Path> pomFiles = findPomFiles(directory);
        
        for (Path pomPath : pomFiles) {
            try {
                List<Dependency> deps = parsePomFile(pomPath);
                allDependencies.addAll(deps);
            } catch (PomParseException e) {
                logger.warn("Failed to parse {}: {}", pomPath, e.getMessage());
            }
        }
        
        return deduplicateDependencies(allDependencies);
    }

    /**
     * Converts a Maven model dependency to our Dependency class.
     *
     * @param mavenDep   The Maven dependency
     * @param properties The properties for resolution
     * @return The converted dependency
     */
    private Dependency convertDependency(org.apache.maven.model.Dependency mavenDep, 
                                          Properties properties) {
        Dependency dependency = new Dependency();
        
        dependency.setGroupId(resolveValue(mavenDep.getGroupId(), properties));
        dependency.setArtifactId(resolveValue(mavenDep.getArtifactId(), properties));
        dependency.setVersion(resolveValue(mavenDep.getVersion(), properties));
        dependency.setScope(mavenDep.getScope() != null ? mavenDep.getScope() : "compile");
        dependency.setType(mavenDep.getType() != null ? mavenDep.getType() : "jar");
        dependency.setClassifier(mavenDep.getClassifier());
        dependency.setOptional(mavenDep.isOptional());
        
        return dependency;
    }

    /**
     * Resolves a value that may contain property placeholders.
     *
     * @param value      The value to resolve
     * @param properties The properties
     * @return The resolved value
     */
    private String resolveValue(String value, Properties properties) {
        if (value == null || !resolveProperties) {
            return value;
        }
        
        String result = value;
        
        if (result.startsWith("${") && result.endsWith("}")) {
            String propertyName = result.substring(2, result.length() - 1);
            String propertyValue = properties.getProperty(propertyName);
            
            if (propertyValue != null) {
                result = propertyValue;
            } else if (propertyName.contains(":")) {
                result = resolvePropertyFromDependencyManagement(propertyName, properties);
            }
        }
        
        return result;
    }

    /**
     * Resolves a property from dependency management.
     *
     * @param property   The property name (groupId:artifactId.version)
     * @param properties The properties
     * @return The resolved value
     */
    private String resolvePropertyFromDependencyManagement(String property, Properties properties) {
        String[] parts = property.split("\\.");
        if (parts.length >= 2) {
            String versionKey = parts[0] + ".version";
            String versionValue = properties.getProperty(versionKey);
            return versionValue != null ? versionValue : property;
        }
        return property;
    }

    /**
     * Builds properties from the model including project properties.
     *
     * @param model The Maven model
     * @return The combined properties
     */
    private Properties buildProperties(Model model) {
        Properties properties = new Properties();
        
        properties.setProperty("project.version", model.getVersion() != null ? 
                model.getVersion() : "0.0.0");
        properties.setProperty("project.groupId", model.getGroupId() != null ? 
                model.getGroupId() : "");
        properties.setProperty("project.artifactId", model.getArtifactId() != null ? 
                model.getArtifactId() : "");
        properties.setProperty("project.name", model.getName() != null ? 
                model.getName() : "");
        properties.setProperty("project.build.sourceEncoding", 
                model.getProperties() != null && 
                model.getProperties().getProperty("project.build.sourceEncoding") != null ?
                model.getProperties().getProperty("project.build.sourceEncoding") : "UTF-8");
        
        if (model.getProperties() != null) {
            properties.putAll(model.getProperties());
        }
        
        return properties;
    }

    /**
     * Checks if a dependency should be included based on scope settings.
     *
     * @param dependency The dependency to check
     * @return true if should be included
     */
    private boolean shouldIncludeDependency(Dependency dependency) {
        if (dependency.getGroupId() == null || dependency.getArtifactId() == null) {
            return false;
        }
        
        String scope = dependency.getScope();
        
        if ("test".equals(scope) && !includeTestScope) {
            return false;
        }
        
        if ("provided".equals(scope) && !includeProvidedScope) {
            return false;
        }
        
        return true;
    }

    /**
     * Deduplicates dependencies by coordinate.
     *
     * @param dependencies The list of dependencies
     * @return Deduplicated list
     */
    private List<Dependency> deduplicateDependencies(List<Dependency> dependencies) {
        Map<String, Dependency> dedupMap = new HashMap<>();
        
        for (Dependency dep : dependencies) {
            String key = dep.getCoordinate();
            if (!dedupMap.containsKey(key)) {
                dedupMap.put(key, dep);
            }
        }
        
        return new ArrayList<>(dedupMap.values());
    }
}
