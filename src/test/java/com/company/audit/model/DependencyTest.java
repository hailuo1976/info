package com.company.audit.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Dependency model class.
 * 
 * @author Audit Team
 * @version 1.0.0
 */
class DependencyTest {

    @Test
    void testGetKey() {
        Dependency dep = new Dependency("org.springframework", "spring-core", "5.3.21");
        assertEquals("org.springframework:spring-core", dep.getKey());
    }

    @Test
    void testGetCoordinate() {
        Dependency dep = new Dependency("org.springframework", "spring-core", "5.3.21");
        assertEquals("org.springframework:spring-core:5.3.21", dep.getCoordinate());
    }

    @Test
    void testEquals() {
        Dependency dep1 = new Dependency("org.springframework", "spring-core", "5.3.21");
        Dependency dep2 = new Dependency("org.springframework", "spring-core", "5.3.21");
        Dependency dep3 = new Dependency("org.springframework", "spring-core", "5.3.22");
        
        assertEquals(dep1, dep2);
        assertNotEquals(dep1, dep3);
    }

    @Test
    void testDefaultScope() {
        Dependency dep = new Dependency();
        assertEquals("compile", dep.getScope());
    }
}
