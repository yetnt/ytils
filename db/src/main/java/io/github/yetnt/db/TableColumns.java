package io.github.yetnt.db;

/**
 * The table's columns.
 * <p>
 *     From <a href="https://github.com/yetnt/j3engine/tree/pat">J3Engine (PAT branch)</a>
 * </p>
 * See {@link io.github.yetnt.db} on how to set up a table.
 * @implSpec Implementors of this interface are to be enums which hold string values (The actual column name)
 * that {@link #getValue()} can fetch.
 * @see Table
 * @see RecordField
 * @see DBRecord
 * @author Lehlogonolo Poole
 */
public interface TableColumns {
    /**
     * Gets the column name of the specified enum.
     * @return The column name.
     */
    String getValue();
}