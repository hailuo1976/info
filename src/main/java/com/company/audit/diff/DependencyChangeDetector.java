package com.company.audit.diff;

import com.company.audit.model.Dependency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Detects changes in dependencies between two sets.
 * 
 * <p>This class compares dependency sets and identifies added, removed,
 * and modified dependencies.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class DependencyChangeDetector {

    private static final Logger logger = LoggerFactory.getLogger(DependencyChangeDetector.class);

    /**
     * Result of dependency change detection.
     */
    public static class ChangeResult {
        private final List<Dependency> addedDependencies;
        private final List<Dependency> removedDependencies;
        private final List<DependencyVersionChange> versionChanges;

        public ChangeResult() {
            this.addedDependencies = new ArrayList<>();
            this.removedDependencies = new ArrayList<>();
            this.versionChanges = new ArrayList<>();
        }

        public List<Dependency> getAddedDependencies() {
            return addedDependencies;
        }

        public List<Dependency> getRemovedDependencies() {
            return removedDependencies;
        }

        public List<DependencyVersionChange> getVersionChanges() {
            return versionChanges;
        }

        public boolean hasChanges() {
            return !addedDependencies.isEmpty() || 
                   !removedDependencies.isEmpty() || 
                   !versionChanges.isEmpty();
        }

        public int getTotalChanges() {
            return addedDependencies.size() + removedDependencies.size() + versionChanges.size();
        }
    }

    /**
     * Represents a version change for a dependency.
     */
    public static class DependencyVersionChange {
        private final String groupId;
        private final String artifactId;
        private final String oldVersion;
        private final String newVersion;
        private final Dependency oldDependency;
        private final Dependency newDependency;

        public DependencyVersionChange(Dependency oldDep, Dependency newDep) {
            this.groupId = oldDep.getGroupId();
            this.artifactId = oldDep.getArtifactId();
            this.oldVersion = oldDep.getVersion();
            this.newVersion = newDep.getVersion();
            this.oldDependency = oldDep;
            this.newDependency = newDep;
        }

        public String getGroupId() {
            return groupId;
        }

        public String getArtifactId() {
            return artifactId;
        }

        public String getOldVersion() {
            return oldVersion;
        }

        public String getNewVersion() {
            return newVersion;
        }

        public Dependency getOldDependency() {
            return oldDependency;
        }

        public Dependency getNewDependency() {
            return newDependency;
        }

        public String getKey() {
            return groupId + ":" + artifactId;
        }

        @Override
        public String toString() {
            return String.format("%s:%s [%s -> %s]", groupId, artifactId, oldVersion, newVersion);
        }
    }

    /**
     * Detects changes between baseline and current dependencies.
     *
     * @param baselineDeps The baseline dependencies
     * @param currentDeps  The current dependencies
     * @return The change result
     */
    public ChangeResult detectChanges(List<Dependency> baselineDeps, List<Dependency> currentDeps) {
        logger.info("Detecting changes between {} baseline and {} current dependencies", 
                baselineDeps.size(), currentDeps.size());
        
        ChangeResult result = new ChangeResult();
        
        Map<String, Dependency> baselineMap = buildDependencyMap(baselineDeps);
        Map<String, Dependency> currentMap = buildDependencyMap(currentDeps);
        
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(baselineMap.keySet());
        allKeys.addAll(currentMap.keySet());
        
        for (String key : allKeys) {
            Dependency baselineDep = baselineMap.get(key);
            Dependency currentDep = currentMap.get(key);
            
            if (baselineDep == null && currentDep != null) {
                result.getAddedDependencies().add(currentDep);
                logger.debug("Added dependency: {}", currentDep.getCoordinate());
            } else if (baselineDep != null && currentDep == null) {
                result.getRemovedDependencies().add(baselineDep);
                logger.debug("Removed dependency: {}", baselineDep.getCoordinate());
            } else if (baselineDep != null && currentDep != null) {
                if (!baselineDep.getVersion().equals(currentDep.getVersion())) {
                    result.getVersionChanges().add(
                        new DependencyVersionChange(baselineDep, currentDep)
                    );
                    logger.debug("Version change: {} -> {}", 
                            baselineDep.getCoordinate(), currentDep.getCoordinate());
                }
            }
        }
        
        logger.info("Detected {} added, {} removed, {} version changes",
                result.getAddedDependencies().size(),
                result.getRemovedDependencies().size(),
                result.getVersionChanges().size());
        
        return result;
    }

    /**
     * Builds a map of dependencies keyed by groupId:artifactId.
     *
     * @param dependencies The list of dependencies
     * @return The dependency map
     */
    private Map<String, Dependency> buildDependencyMap(List<Dependency> dependencies) {
        Map<String, Dependency> map = new HashMap<>();
        
        for (Dependency dep : dependencies) {
            String key = dep.getKey();
            if (!map.containsKey(key)) {
                map.put(key, dep);
            }
        }
        
        return map;
    }

    /**
     * Filters dependencies to only include those matching the specified keys.
     *
     * @param dependencies The list of dependencies
     * @param keys         The keys to match
     * @return Filtered list of dependencies
     */
    public List<Dependency> filterDependencies(List<Dependency> dependencies, Set<String> keys) {
        List<Dependency> filtered = new ArrayList<>();
        
        for (Dependency dep : dependencies) {
            if (keys.contains(dep.getKey())) {
                filtered.add(dep);
            }
        }
        
        return filtered;
    }

    /**
     * Merges two dependency lists, keeping unique dependencies.
     *
     * @param list1 First dependency list
     * @param list2 Second dependency list
     * @return Merged list
     */
    public List<Dependency> mergeDependencies(List<Dependency> list1, List<Dependency> list2) {
        Map<String, Dependency> mergedMap = new HashMap<>();
        
        for (Dependency dep : list1) {
            mergedMap.put(dep.getKey(), dep);
        }
        
        for (Dependency dep : list2) {
            if (!mergedMap.containsKey(dep.getKey())) {
                mergedMap.put(dep.getKey(), dep);
            }
        }
        
        return new ArrayList<>(mergedMap.values());
    }
}
