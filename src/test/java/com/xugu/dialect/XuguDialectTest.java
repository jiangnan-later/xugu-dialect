package com.xugu.dialect;

import org.hibernate.dialect.temptable.TemporaryTableKind;
import org.hibernate.dialect.temptable.TemporaryTableStrategy;
import org.hibernate.query.sqm.mutation.spi.AfterUseAction;
import org.hibernate.query.sqm.mutation.spi.BeforeUseAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class XuguDialectTest {

    private final XuguDialect dialect = new XuguDialect();

    @Test
    void localTemporaryTableStrategyUsesExistingTemporaryTableSettings() {
        TemporaryTableStrategy temporaryTableStrategy = dialect.getLocalTemporaryTableStrategy();

        assertNotNull(temporaryTableStrategy);
        assertEquals(TemporaryTableKind.LOCAL, temporaryTableStrategy.getTemporaryTableKind());
        assertEquals("create temporary table if not exists", temporaryTableStrategy.getTemporaryTableCreateCommand());
        assertEquals("drop  table", temporaryTableStrategy.getTemporaryTableDropCommand());
        assertEquals(AfterUseAction.CLEAN, temporaryTableStrategy.getTemporaryTableAfterUseAction());
        assertEquals(BeforeUseAction.NONE, temporaryTableStrategy.getTemporaryTableBeforeUseAction());
    }
}
