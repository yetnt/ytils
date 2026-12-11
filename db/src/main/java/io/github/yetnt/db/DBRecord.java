package io.github.yetnt.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * A singular record within a table.
 * <p>
 *     From <a href="https://github.com/yetnt/j3engine/tree/pat">J3Engine (PAT branch)</a>
 * </p>
 * See {@link io.github.yetnt.db} on how to set up a table.
 * @param <I> The table identity.
 * @author Lehlogonolo Poole
 */
public interface DBRecord<I extends Table> {

    /**
     * Gets the table itself.
     * @return The table.
     */
    I getTable();

    /**
     * Gets the record id. (An int because both table's primary keys are of type AutoNumber in the database)
     * @return The record id.
     */
    int getRecordId();

    /**
     * Gets the fields of the record.
     * @return The fields of the record.
     */
    ArrayList<RecordField<?>> getFields();

    /**
     * Saves the record to the database. Honestly I never used this method before so im not even sure
     * why I implemented it and kept it...
     * @param connectionSupplier The connection supplier
     * @implNote This method make use of the updated fields to generate an SQL query that only
     *           updates the affected fields.
     */
    default void save(Supplier<Connection> connectionSupplier) throws SQLException {
        ArrayList<RecordField<?>> updatedFields = getFields().stream().filter(
                RecordField::consumeUpdated
        ).collect(Collectors.toCollection(ArrayList::new));
        if (updatedFields.isEmpty()) return;
        StringBuilder setString = new StringBuilder();
        updatedFields.forEach(
                f -> {
                    setString.append(f.name).append(" = ?,");
                }
        );
        setString.deleteCharAt(setString.length() - 1);
        String sql = "UPDATE " + getTable().getName() + " SET " + setString + " WHERE " + getTable().getPrimaryKey().getValue() + " = ?";

        try (Connection conn = connectionSupplier.get(); PreparedStatement psmt = conn.prepareStatement(sql)) {
            int i = 1;
            for (RecordField<?> f : updatedFields) {
                psmt.setObject(i, f.getDbValue());
                i++;
            }
            psmt.setInt(i, getRecordId());
            psmt.executeUpdate();
        }

    }

}