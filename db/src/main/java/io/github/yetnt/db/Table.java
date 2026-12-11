package io.github.yetnt.db;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.function.Supplier;

/**
 * A table in the database.
 * <p>
 *     From <a href="https://github.com/yetnt/j3engine/tree/pat">J3Engine (PAT branch)</a>
 * </p>
 * See {@link io.github.yetnt.db} on how to set up a table.
 * @param <T> The type of record this table produces
 * @param <C> The column definitions.
 * @author Lehlogonolo Poole
 * @see DBRecord
 * @see TableColumns
 * @see SQLOperator
 * @see RecordField
 */
public interface Table<T extends DBRecord<?>, C extends TableColumns> {

    /**
     * Gets the table name.
     * @return The table name.
     */
    String getName();

    /**
     * Gets the table columns enum.
     * @return The table columns enum.
     */
    ArrayList<C> getColumns();
    /**
     * Gets the table primary key. (Enum)
     * @return The table primary key.
     */
    C getPrimaryKey();

    /**
     * Creates a record for the table to use within
     * @param values The values of the record in order.
     * @return The record.
     * @implNote Nothing outside any implementors of {@link Table} should use this method. Rather use the
     * methods provided by the specific table classes to create a record.
     */
    T of(Object... values);

    /**
     * Finds all records in the table where the given column matches the given value via the given operator.
     * @param connectionSupplier The connection supplier
     * @param columnName The column to match.
     * @param op The operator to use.
     * @param value The value to match.
     * @return The list of records.
     * @param <V> The type of the value.
     * @see #findById(Supplier, int)
     * @throws IllegalArgumentException when the given column name is somehow not apart of the table's
     * defined columns.
     * @throws SQLException when an SQL Exception occurs
     */
    default <V> ArrayList<T> findWhere(Supplier<Connection> connectionSupplier, C columnName, SQLOperator op, V value)
    throws IllegalArgumentException, SQLException {

        ArrayList<T>  list = new ArrayList<>();

        if (!getColumns().contains(columnName))
            throw new IllegalArgumentException(columnName + " is not a valid column of the following table: " + getName());

        String sql = "SELECT * FROM " +  getName() + " WHERE " + columnName.getValue() + " " + op.getValue() + " ?";

        try (Connection con = connectionSupplier.get(); PreparedStatement psmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            switch (value) {
                case Integer i -> psmt.setInt(1, i);
                case String s -> psmt.setString(1, s);
                case Boolean b -> psmt.setBoolean(1, b);
                case Double d -> psmt.setDouble(1, d);
                // If we don't know, just hope prepared statement does.
                case null, default -> psmt.setObject(1, value);
            }

            try (ResultSet rs = psmt.executeQuery()) {
                while (rs.next()) {
                    list.add(of(
                            getObjectStream(rs)
                    ));
                }

                return list;
            }
        }
    }

    @NotNull
    private Object[] getObjectStream(ResultSet rs) throws SQLException {
        ArrayList<Object> objects = new ArrayList<>();
        for (C s : getColumns()) {
            objects.add(rs.getObject(s.getValue()));
        }
        return objects.toArray();
    }

    /**
     * Finds a record by its primary key.
     * @param connectionSupplier The connection supplier
     * @param id The id of the record.
     * @return The record.
     * @see #findWhere(Supplier, TableColumns, SQLOperator, Object)
     */
    @Nullable
    default T findById(Supplier<Connection> connectionSupplier, int id) throws SQLException {
        ArrayList<T> results = findWhere(connectionSupplier, getPrimaryKey(), SQLOperator.EQUALS, id);
        if (results.isEmpty()) return null;
        return results.getFirst();
    }
}
