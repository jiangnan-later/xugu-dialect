package com.xugu.dialect.pagination;

import org.hibernate.dialect.pagination.LimitLimitHandler;
import org.hibernate.query.spi.Limit;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XuguLimitHandler extends LimitLimitHandler {

    private static final Pattern LOCK_CLAUSE_PATTERN = Pattern.compile(
            "\\s+(for\\s+update|lock\\s+in\\s+shared\\s+mode)\\s*;?\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    public static final XuguLimitHandler INSTANCE = new XuguLimitHandler();

    @Override
    public String processSql(String sql, Limit limit) {
        if (!hasMaxRows(limit)) {
            return sql;
        }

        String workingSql = sql.trim();
        String lockClause = "";

        final Matcher matcher = LOCK_CLAUSE_PATTERN.matcher(workingSql);
        if (matcher.find()) {
            lockClause = workingSql.substring(matcher.start()).trim();
            workingSql = workingSql.substring(0, matcher.start()).trim();
        }

        final StringBuilder result = new StringBuilder(workingSql.length() + 32);
        result.append(workingSql);

        if (!lockClause.isEmpty()) {
            result.append(' ').append(lockClause);
        }

        if (hasFirstRow(limit)) {
            result.append(" limit ").append(getMaxOrLimit(limit)).append(" offset ").append(getFirstRow(limit));
        } else {
            result.append(" limit ").append(getMaxOrLimit(limit));
        }

        return result.toString();
    }

    @Override
    public int bindLimitParametersAtStartOfQuery(Limit limit, PreparedStatement statement, int index) throws SQLException {
        return 0;
    }

    @Override
    public int bindLimitParametersAtEndOfQuery(Limit limit, PreparedStatement statement, int index) throws SQLException {
        return 0;
    }
}
