package com.xugu.dialect;

import com.xugu.dialect.identity.XuguIdentityColumnSupport;
import com.xugu.dialect.pagination.XuguLimitHandler;
import com.xugu.dialect.sequence.XuguSequenceSupport;
import org.hibernate.PessimisticLockException;
import org.hibernate.Timeouts;
import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.TypeContributions;
import org.hibernate.dialect.*;
import org.hibernate.dialect.function.CommonFunctionFactory;
import org.hibernate.dialect.identity.IdentityColumnSupport;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.dialect.sequence.SequenceSupport;
import org.hibernate.dialect.temptable.LegacyTemporaryTableStrategy;
import org.hibernate.dialect.temptable.TemporaryTableStrategy;
import org.hibernate.engine.jdbc.env.spi.IdentifierCaseStrategy;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelper;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelperBuilder;
import org.hibernate.engine.jdbc.env.spi.NameQualifierSupport;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.exception.LockAcquisitionException;
import org.hibernate.exception.spi.SQLExceptionConversionDelegate;
import org.hibernate.exception.spi.ViolatedConstraintNameExtractor;
import org.hibernate.query.sqm.function.SqmFunctionRegistry;
import org.hibernate.query.sqm.mutation.spi.AfterUseAction;
import org.hibernate.query.sqm.mutation.spi.BeforeUseAction;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.sql.ast.SqlAstTranslator;
import org.hibernate.sql.ast.SqlAstTranslatorFactory;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.spi.StandardSqlAstTranslatorFactory;
import org.hibernate.sql.ast.tree.Statement;
import org.hibernate.sql.exec.spi.JdbcOperation;
import org.hibernate.tool.schema.extract.spi.SequenceInformationExtractor;
import org.hibernate.type.BasicTypeRegistry;
import org.hibernate.type.SqlTypes;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.descriptor.jdbc.BlobJdbcType;
import org.hibernate.type.descriptor.jdbc.ClobJdbcType;
import org.hibernate.type.descriptor.jdbc.NClobJdbcType;
import org.hibernate.type.descriptor.jdbc.TimeUtcAsJdbcTimeJdbcType;
import org.hibernate.type.descriptor.jdbc.TimeUtcAsOffsetTimeJdbcType;
import org.hibernate.type.descriptor.jdbc.TimestampUtcAsJdbcTimestampJdbcType;
import org.hibernate.type.descriptor.jdbc.TimestampUtcAsOffsetDateTimeJdbcType;
import org.hibernate.type.descriptor.jdbc.spi.JdbcTypeRegistry;
import org.hibernate.type.descriptor.sql.internal.DdlTypeImpl;
import org.hibernate.type.descriptor.sql.spi.DdlTypeRegistry;

import java.sql.*;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;

import static org.hibernate.type.SqlTypes.*;

public class XuguDialect extends MySQLDialect {

    public static final XuguDialect INSTANCE = new XuguDialect();

    @Override
    protected String columnType(int sqlTypeCode) {
        switch (sqlTypeCode) {
            case VARBINARY:
                return "binary";
            case NCHAR:
                return "CHAR($l)";
            case NVARCHAR:
            case NCLOB:
                return "clob";
            default:
                return super.columnType(sqlTypeCode);
        }
    }

    @Override
    protected void registerColumnTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.registerColumnTypes(typeContributions, serviceRegistry);
        final DdlTypeRegistry ddlTypeRegistry = typeContributions.getTypeConfiguration().getDdlTypeRegistry();
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(BIT, "BINARY", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(REAL, "FLOAT", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(DECIMAL, "NUMERIC($p,$s)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(CHAR, "CHAR($l)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(VARCHAR, "VARCHAR($l)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(LONGVARCHAR, "clob", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(VARBINARY, "BINARY", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(LONGVARBINARY, "BLOB", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(CLOB, "clob", this));
    }

    @Override
    public int getPreferredSqlTypeCodeForBoolean() {
        return BOOLEAN;
    }

    @Override
    public String getNullColumnString(String columnType) {
        return "";
    }

    @Override
    public int getFloatPrecision() {
        return 24;
    }

    @Override
    public String currentTimestamp() {
        return "current_timestamp";
    }

    @Override
    public long getFractionalSecondPrecisionInNanos() {
        return 1;
    }

    @Override
    public boolean supportsCascadeDelete() {
        return false;
    }

    @Override
    public String getTableTypeString() {
        return "";
    }

    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);
        CommonFunctionFactory functionFactory = new CommonFunctionFactory(functionContributions);
        functionFactory.radians();
        functionFactory.degrees();
        functionFactory.cot();
        functionFactory.log();
        functionFactory.log2();
        functionFactory.log10();
        functionFactory.pi();
        functionFactory.trim2();
        functionFactory.reverse();
        functionFactory.space();
        functionFactory.repeat();
        functionFactory.pad_space();
        functionFactory.md5();
        functionFactory.yearMonthDay();
        functionFactory.hourMinuteSecond();
        functionFactory.dayofweekmonthyear();
        functionFactory.weekQuarter();
        functionFactory.daynameMonthname();
        functionFactory.lastDay();
        functionFactory.date();
        functionFactory.timestamp();
        functionFactory.utcDateTimeTimestamp();
        functionFactory.rand();
        functionFactory.bitLength();
        functionFactory.ascii();
        functionFactory.chr_char();
        functionFactory.instr();
        functionFactory.substr();
        functionFactory.position();
        functionFactory.nowCurdateCurtime();
        functionFactory.trunc_truncate();
        functionFactory.insert();
        functionFactory.bitandorxornot_operator();
        functionFactory.bitAndOr();
        functionFactory.stddev();
        functionFactory.stddevPopSamp();
        functionFactory.variance();
        functionFactory.varPopSamp();
        functionFactory.datediff();
        functionFactory.adddateSubdateAddtimeSubtime();
        functionFactory.format_dateFormat();
        functionFactory.makedateMaketime();
        functionFactory.localtimeLocaltimestamp();

        BasicTypeRegistry basicTypeRegistry = functionContributions.getTypeConfiguration().getBasicTypeRegistry();
        SqmFunctionRegistry functionRegistry = functionContributions.getFunctionRegistry();
        functionRegistry.noArgsBuilder("localtime")
                .setInvariantType(basicTypeRegistry.resolve(StandardBasicTypes.TIMESTAMP))
                .setUseParenthesesWhenNoArgs(false)
                .register();
        functionFactory.listagg_groupConcat();
    }

    @Override
    public void contributeTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.contributeTypes(typeContributions, serviceRegistry);
        final JdbcTypeRegistry jdbcTypeRegistry = typeContributions.getTypeConfiguration().getJdbcTypeRegistry();
        if (useInputStreamToInsertBlob()) {
            jdbcTypeRegistry.addDescriptor(Types.CLOB, ClobJdbcType.STREAM_BINDING);
        }
        if (getTimeZoneSupport() == TimeZoneSupport.NATIVE) {
            jdbcTypeRegistry.addDescriptor(TimestampUtcAsOffsetDateTimeJdbcType.INSTANCE);
            jdbcTypeRegistry.addDescriptor(TimeUtcAsOffsetTimeJdbcType.INSTANCE);
        } else {
            jdbcTypeRegistry.addDescriptor(TimestampUtcAsJdbcTimestampJdbcType.INSTANCE);
            jdbcTypeRegistry.addDescriptor(TimeUtcAsJdbcTimeJdbcType.INSTANCE);
        }
        if (supportsMaterializedLobAccess()) {
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_BLOB, BlobJdbcType.MATERIALIZED);
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_CLOB, ClobJdbcType.MATERIALIZED);
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_NCLOB, NClobJdbcType.MATERIALIZED);
        }
    }

    @Override
    public SqlAstTranslatorFactory getSqlAstTranslatorFactory() {
        return new StandardSqlAstTranslatorFactory() {
            @Override
            protected <T extends JdbcOperation> SqlAstTranslator<T> buildTranslator(SessionFactoryImplementor sessionFactory, Statement statement) {
                return new XuguSqlAstTranslator<>(sessionFactory, statement,INSTANCE);
            }
        };
    }

    @Override
    public SelectItemReferenceStrategy getGroupBySelectItemReferenceStrategy() {
        return SelectItemReferenceStrategy.ALIAS;
    }

    @Override
    public SequenceSupport getSequenceSupport() {
        return XuguSequenceSupport.INSTANCE;
    }

    @Override
    public ViolatedConstraintNameExtractor getViolatedConstraintNameExtractor() {
        return super.getViolatedConstraintNameExtractor();
    }

    @Override
    public String getDropForeignKeyString() {
        return " drop constraint ";
    }

    @Override
    public String getDropUniqueKeyString() {
        return "drop constraint";
    }

    @Override
    public String getAlterColumnTypeString(String columnName, String columnType, String columnDefinition) {
        return "alter column " + columnName + " " + columnType;
    }

    @Override
    public LimitHandler getLimitHandler() {
        return XuguLimitHandler.INSTANCE;
    }

    @Override
    public String getTableComment(String comment) {
        return " comment '" + comment + "'";
    }

    @Override
    public NullOrdering getNullOrdering() {
        return NullOrdering.GREATEST;
    }

    @Override
    public String getTemporaryTableDropCommand() {
        return "drop  table";
    }

    @Override
    public TemporaryTableStrategy getLocalTemporaryTableStrategy() {
        return new LegacyTemporaryTableStrategy(this);
    }

    public AfterUseAction getTemporaryTableAfterUseAction() {
        return AfterUseAction.CLEAN;
    }

    @Override
    public BeforeUseAction getTemporaryTableBeforeUseAction() {
        return BeforeUseAction.NONE;
    }

    @Override
    public String getQuerySequencesString() {
        return "SELECT * FROM all_sequences sq, all_schemas sh WHERE sq.schema_id = sh.schema_id AND sh.schema_name IN (SELECT  current_schema)";
    }

    @Override
    public SequenceInformationExtractor getSequenceInformationExtractor() {
        return SequenceInformationExtractorXuguDatabaseImpl.INSTANCE;
    }

    @Override
    public int registerResultSetOutParameter(CallableStatement statement, int col) throws SQLException {
        statement.registerOutParameter(col, Types.OTHER);
        return col;
    }

    @Override
    public SQLExceptionConversionDelegate buildSQLExceptionConversionDelegate() {
        return (sqlException, message, sql) -> {
            switch (sqlException.getErrorCode()) {
                case 14001:
                    return new PessimisticLockException(message, sqlException, sql);
                case 14011:
                case 14012:
                case 14014:
                case 14015:
                case 14016:
                case 14017:
                case 14018:
                    return new LockAcquisitionException(message, sqlException, sql);
                default:
                    return null;
            }
        };
    }

    @Override
    public NameQualifierSupport getNameQualifierSupport() {
        return NameQualifierSupport.SCHEMA;
    }

    @Override
    public IdentifierHelper buildIdentifierHelper(IdentifierHelperBuilder builder, DatabaseMetaData dbMetaData) throws SQLException {
        if (dbMetaData == null) {
            builder.setUnquotedCaseStrategy(IdentifierCaseStrategy.MIXED);
            builder.setQuotedCaseStrategy(IdentifierCaseStrategy.MIXED);
        }
        return super.buildIdentifierHelper(builder, dbMetaData);
    }

    @Override
    public IdentityColumnSupport getIdentityColumnSupport() {
        return XuguIdentityColumnSupport.INSTANCE;
    }

    @Override
    public boolean hasSelfReferentialForeignKeyBug() {
        return true;
    }

    @Override
    public boolean dropConstraints() {
        return false;
    }

    @Override
    public void appendLiteral(SqlAppender appender, String literal) {
        appender.appendSql('\'');
        for (int i = 0; i < literal.length(); i++) {
            final char c = literal.charAt(i);
            switch (c) {
                case '\'':
                    appender.appendSql('\'');
                    break;
                case '\\':
                    appender.appendSql('\\');
                    break;
                default:
                    break;
            }
            appender.appendSql(c);
        }
        appender.appendSql('\'');
    }

    @Override
    public void appendDatetimeFormat(SqlAppender appender, String format) {
        appender.appendSql(datetimeFormat(format, true, true).result());
    }

    public static Replacer datetimeFormat(String format, boolean useFm, boolean resetFm) {
        String fm = useFm ? "fm" : "";
        String fmReset = resetFm ? fm : "";
        return new Replacer(format, "'", "\"")
                .replace("GG", "AD").replace("G", "AD")
                .replace("yyyy", "YYYY").replace("yyy", fm + "YYYY" + fmReset).replace("yy", "YY").replace("y", fm + "YYYY" + fmReset)
                .replace("MMMM", fm + "Month" + fmReset).replace("MMM", "Mon").replace("MM", "MM").replace("M", fm + "MM" + fmReset)
                .replace("ww", "IW").replace("w", fm + "IW" + fmReset)
                .replace("YYYY", "IYYY").replace("YYY", fm + "IYYY" + fmReset).replace("YY", "IY").replace("Y", fm + "IYYY" + fmReset)
                .replace("W", "W")
                .replace("EEEE", fm + "Day" + fmReset).replace("EEE", "Dy").replace("ee", "D").replace("e", fm + "D" + fmReset)
                .replace("dd", "DD").replace("d", fm + "DD" + fmReset)
                .replace("DDD", "DDD").replace("DD", fm + "DDD" + fmReset).replace("D", fm + "DDD" + fmReset)
                .replace("a", "AM")
                .replace("hh", "HH12").replace("HH", "HH24").replace("h", fm + "HH12" + fmReset).replace("H", fm + "HH24" + fmReset)
                .replace("mm", "MI").replace("m", fm + "MI" + fmReset)
                .replace("ss", "SS").replace("s", fm + "SS" + fmReset)
                .replace("SSSSSS", "FF6").replace("SSSSS", "FF5").replace("SSSS", "FF4").replace("SSS", "FF3").replace("SS", "FF2").replace("S", "FF1")
                .replace("zzz", "TZR").replace("zz", "TZR").replace("z", "TZR")
                .replace("ZZZ", "TZHTZM").replace("ZZ", "TZHTZM").replace("Z", "TZHTZM")
                .replace("xxx", "TZH:TZM").replace("xx", "TZHTZM").replace("x", "TZH");
    }

    private String withTimeout(String lockString, int timeout) {
        return switch (timeout) {
            case Timeouts.NO_WAIT_MILLI -> supportsNoWait() ? lockString + " nowait" : lockString;
            case Timeouts.SKIP_LOCKED_MILLI -> supportsSkipLocked() ? lockString + " skip locked" : lockString;
            case Timeouts.WAIT_FOREVER_MILLI -> lockString;
            default -> supportsWait() ? lockString + " wait " + getTimeoutInSeconds( timeout ) : lockString;
        };
    }

    @Override
    public String getWriteLockString(int timeout) {
        return withTimeout(getForUpdateString(), timeout);
    }

    @Override
    public String getWriteLockString(String aliases, int timeout) {
        return withTimeout(getForUpdateString(aliases), timeout);
    }

    @Override
    public String getReadLockString(int timeout) {
        return getWriteLockString(timeout);
    }

    @Override
    public boolean supportsNoWait() {
        return false;
    }

    @Override
    public boolean supportsSkipLocked() {
        return false;
    }
    @Override
    public String getReadLockString(String aliases, int timeout) {
        return getWriteLockString(aliases, timeout);
    }

    /*
    做任务队列/并发消费时常用：别人锁住的行我跳过，直接拿没锁的。（暂不支持）
     */
    @Override
    public String getForUpdateSkipLockedString() {
        return getForUpdateString();
    }

    @Override
    public String getForUpdateSkipLockedString(String aliases) {
        return getForUpdateString(aliases);
    }

    @Override
    public String getForUpdateNowaitString() {
        return getForUpdateString();
    }

    @Override
    public String getForUpdateNowaitString(String aliases) {
        return getForUpdateString(aliases);
    }

    @Override
    public String getForUpdateString(String aliases) {
        return getForUpdateString();
    }

    @Override
    public boolean supportsWindowFunctions() {
        return true;
    }

    @Override
    public boolean supportsLateral() {
        return true;
    }

    @Override
    public boolean supportsRecursiveCTE() {
        return false;
    }

    @Override
    public RowLockStrategy getWriteRowLockStrategy() {
        return RowLockStrategy.COLUMN;
    }



    @Override
    protected void registerDefaultKeywords() {
        super.registerDefaultKeywords();
        registerKeyword("key");
    }

    /*
    这是 Hibernate 用来判断 GROUP BY 语句里哪些列可以不写 的能力声明（和函数依赖/SQL 标准有关）。
返回 TABLE_GROUP 大意是：在某些情况下允许 Hibernate 做更激进的 SQL 简化/推断（MySQLDialect 也是这么配的）。（暂不支持）
     */
    @Override
    public FunctionalDependencyAnalysisSupport getFunctionalDependencyAnalysisSupport() {
        return FunctionalDependencyAnalysisSupportImpl.NONE;
    }

    @Override
    public String getDisableConstraintsStatement() {
        return null;
    }

    @Override
    public String getEnableConstraintsStatement() {
        return null;
    }

    @Override
    public String getDisableConstraintStatement(String tableName, String name) {
        return "alter table " + tableName + " disable constraint " + name;
    }

    @Override
    public String getEnableConstraintStatement(String tableName, String name) {
        return "alter table " + tableName + " enable constraint " + name;
    }

    @Override
    public int getMaxAliasLength() {
        return 128;
    }

    @Override
    public int getMaxIdentifierLength() {
        return 128;
    }

    @Override
    public boolean supportsNullPrecedence() {
        return true;
    }

    /*
    LOB（CLOB/BLOB）字段更新时，某些数据库/JDBC 驱动对“就地修改”是否能被检测并正确同步；返回 false 意味着 Hibernate 不依赖这类传播能力，采取更保守策略。
    更多是 JDBC/驱动层行为，不太适合用 SQL 片段精确举例；可以理解为“对大字段更新走保守路径”。
     */
    @Override
    public boolean supportsLobValueChangePropagation() {
        return false;
    }

    /*
    是否默认把 JDBC warnings 打到日志里；返回 false 表示默认不啰嗦。
     */
    @Override
    public boolean isJdbcLogWarningsEnabledByDefault() {
        return false;
    }

}
