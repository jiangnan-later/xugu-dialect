package com.xugu.dialect.temptable;


import org.hibernate.dialect.temptable.MySQLLocalTemporaryTableStrategy;
import org.hibernate.query.sqm.mutation.spi.AfterUseAction;
import org.hibernate.query.sqm.mutation.spi.BeforeUseAction;

public class XuguLocalTemporaryTableStrategy extends MySQLLocalTemporaryTableStrategy {

    public static final XuguLocalTemporaryTableStrategy INSTANCE = new XuguLocalTemporaryTableStrategy();

    @Override
    public String getTemporaryTableDropCommand() {
        return "drop table";
    }

    @Override
    public AfterUseAction getTemporaryTableAfterUseAction() {
        return AfterUseAction.CLEAN;
    }

    @Override
    public BeforeUseAction getTemporaryTableBeforeUseAction() {
        return BeforeUseAction.NONE;
    }
}
