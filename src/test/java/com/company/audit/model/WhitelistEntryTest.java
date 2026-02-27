package com.company.audit.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for WhitelistEntry model class.
 * 
 * @author Audit Team
 * @version 1.0.0
 */
class WhitelistEntryTest {

    @Test
    void testMatchesExactVersion() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", "5.3.21");
        Dependency dep = new Dependency("org.springframework", "spring-core", "5.3.21");
        
        assertTrue(entry.matches(dep));
    }

    @Test
    void testMatchesWildcardVersion() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", "*");
        Dependency dep = new Dependency("org.springframework", "spring-core", "5.3.22");
        
        assertTrue(entry.matches(dep));
    }

    @Test
    void testMatchesVersionPattern() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", null);
        entry.setVersionPattern("5\\.3\\..*");
        
        Dependency dep1 = new Dependency("org.springframework", "spring-core", "5.3.21");
        Dependency dep2 = new Dependency("org.springframework", "spring-core", "6.0.0");
        
        assertTrue(entry.matches(dep1));
        assertFalse(entry.matches(dep2));
    }

    @Test
    void testIsValid() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", "5.3.21");
        entry.setStatus(WhitelistEntry.ApprovalStatus.APPROVED);
        
        assertTrue(entry.isValid());
    }

    @Test
    void testIsExpired() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", "5.3.21");
        entry.setStatus(WhitelistEntry.ApprovalStatus.APPROVED);
        entry.setExpiryDate(LocalDate.now().minusDays(1));
        
        assertFalse(entry.isValid());
    }

    @Test
    void testNotApproved() {
        WhitelistEntry entry = new WhitelistEntry("org.springframework", "spring-core", "5.3.21");
        entry.setStatus(WhitelistEntry.ApprovalStatus.PENDING);
        
        assertFalse(entry.isValid());
    }
}
