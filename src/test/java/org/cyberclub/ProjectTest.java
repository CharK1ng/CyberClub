package org.cyberclub;

import org.junit.jupiter.api.Test;

class ProjectTest {
    @Test
    void repository() {
        ProjectChecks.repository();
    }

    @Test
    void invalidComputer() {
        ProjectChecks.invalidComputer();
    }

    @Test
    void invalidCustomer() {
        ProjectChecks.invalidCustomer();
    }

    @Test
    void price() {
        ProjectChecks.price();
    }

    @Test
    void overlap() {
        ProjectChecks.overlap();
    }

    @Test
    void invalidPeriod() {
        ProjectChecks.invalidPeriod();
    }

    @Test
    void unknownReferences() {
        ProjectChecks.unknownReferences();
    }

    @Test
    void maintenance() {
        ProjectChecks.maintenance();
    }

    @Test
    void lifecycle() {
        ProjectChecks.lifecycle();
    }

    @Test
    void startWindow() {
        ProjectChecks.startWindow();
    }

    @Test
    void activeOverrun() {
        ProjectChecks.activeOverrun();
    }

    @Test
    void cancellation() {
        ProjectChecks.cancellation();
    }

    @Test
    void deletion() {
        ProjectChecks.deletion();
    }

    @Test
    void cli() {
        ProjectChecks.cli();
    }

    @Test
    void eof() {
        ProjectChecks.eof();
    }
}
