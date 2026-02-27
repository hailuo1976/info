package com.company.audit.diff;

import com.company.audit.model.Dependency;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DependencyChangeDetector class.
 * 
 * @author Audit Team
 * @version 1.0.0
 */
class DependencyChangeDetectorTest {

    private final DependencyChangeDetector detector = new DependencyChangeDetector();

    @Test
    void testDetectAddedDependencies() {
        List<Dependency> baseline = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20")
        );
        
        List<Dependency> current = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20"),
            new Dependency("org.springframework", "spring-web", "5.3.21")
        );
        
        DependencyChangeDetector.ChangeResult result = detector.detectChanges(baseline, current);
        
        assertEquals(1, result.getAddedDependencies().size());
        assertEquals("org.springframework:spring-web", result.getAddedDependencies().get(0).getKey());
    }

    @Test
    void testDetectRemovedDependencies() {
        List<Dependency> baseline = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20"),
            new Dependency("org.springframework", "spring-web", "5.3.20")
        );
        
        List<Dependency> current = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20")
        );
        
        DependencyChangeDetector.ChangeResult result = detector.detectChanges(baseline, current);
        
        assertEquals(1, result.getRemovedDependencies().size());
        assertEquals("org.springframework:spring-web", result.getRemovedDependencies().get(0).getKey());
    }

    @Test
    void testDetectVersionChanges() {
        List<Dependency> baseline = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20")
        );
        
        List<Dependency> current = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.21")
        );
        
        DependencyChangeDetector.ChangeResult result = detector.detectChanges(baseline, current);
        
        assertEquals(1, result.getVersionChanges().size());
        assertEquals("5.3.20", result.getVersionChanges().get(0).getOldVersion());
        assertEquals("5.3.21", result.getVersionChanges().get(0).getNewVersion());
    }

    @Test
    void testNoChanges() {
        List<Dependency> baseline = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20")
        );
        
        List<Dependency> current = Arrays.asList(
            new Dependency("org.springframework", "spring-core", "5.3.20")
        );
        
        DependencyChangeDetector.ChangeResult result = detector.detectChanges(baseline, current);
        
        assertFalse(result.hasChanges());
        assertEquals(0, result.getTotalChanges());
    }
}
