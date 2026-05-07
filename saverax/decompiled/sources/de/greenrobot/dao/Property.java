package de.greenrobot.dao;

import ch.qos.logback.core.CoreConstants;
import de.greenrobot.dao.internal.SqlUtils;
import de.greenrobot.dao.query.WhereCondition;
import java.util.Collection;

/* loaded from: classes19.dex */
public class Property {
    public final String columnName;
    public final String name;
    public final int ordinal;
    public final boolean primaryKey;
    public final Class<?> type;

    public Property(int ordinal, Class<?> type, String name, boolean primaryKey, String columnName) {
        this.ordinal = ordinal;
        this.type = type;
        this.name = name;
        this.primaryKey = primaryKey;
        this.columnName = columnName;
    }

    /* renamed from: eq */
    public WhereCondition m411eq(Object value) {
        return new WhereCondition.PropertyCondition(this, "=?", value);
    }

    public WhereCondition notEq(Object value) {
        return new WhereCondition.PropertyCondition(this, "<>?", value);
    }

    public WhereCondition like(String value) {
        return new WhereCondition.PropertyCondition(this, " LIKE ?", value);
    }

    public WhereCondition between(Object value1, Object value2) {
        Object[] values = {value1, value2};
        return new WhereCondition.PropertyCondition(this, " BETWEEN ? AND ?", values);
    }

    /* renamed from: in */
    public WhereCondition m415in(Object... inValues) {
        StringBuilder condition = new StringBuilder(" IN (");
        SqlUtils.appendPlaceholders(condition, inValues.length).append(CoreConstants.RIGHT_PARENTHESIS_CHAR);
        return new WhereCondition.PropertyCondition(this, condition.toString(), inValues);
    }

    /* renamed from: in */
    public WhereCondition m414in(Collection<?> inValues) {
        return m415in(inValues.toArray());
    }

    public WhereCondition notIn(Object... notInValues) {
        StringBuilder condition = new StringBuilder(" NOT IN (");
        SqlUtils.appendPlaceholders(condition, notInValues.length).append(CoreConstants.RIGHT_PARENTHESIS_CHAR);
        return new WhereCondition.PropertyCondition(this, condition.toString(), notInValues);
    }

    public WhereCondition notIn(Collection<?> notInValues) {
        return notIn(notInValues.toArray());
    }

    /* renamed from: gt */
    public WhereCondition m413gt(Object value) {
        return new WhereCondition.PropertyCondition(this, ">?", value);
    }

    /* renamed from: lt */
    public WhereCondition m417lt(Object value) {
        return new WhereCondition.PropertyCondition(this, "<?", value);
    }

    /* renamed from: ge */
    public WhereCondition m412ge(Object value) {
        return new WhereCondition.PropertyCondition(this, ">=?", value);
    }

    /* renamed from: le */
    public WhereCondition m416le(Object value) {
        return new WhereCondition.PropertyCondition(this, "<=?", value);
    }

    public WhereCondition isNull() {
        return new WhereCondition.PropertyCondition(this, " IS NULL");
    }

    public WhereCondition isNotNull() {
        return new WhereCondition.PropertyCondition(this, " IS NOT NULL");
    }
}
