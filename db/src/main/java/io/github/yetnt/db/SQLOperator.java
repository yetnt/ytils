package io.github.yetnt.db;

import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Represents an... SQL operator? not even sure what exactly this means man.
 * <p>
 *     From <a href="https://github.com/yetnt/j3engine/tree/pat">J3Engine (PAT branch)</a>
 * </p>
 * See {@link io.github.yetnt.db} on how to set up a table.
 * @author Lehlogonolo Poole
 * @see Table
 * @see Table#findWhere(Supplier, TableColumns, SQLOperator, Object) 
 */
public enum SQLOperator {
    LIKE("LIKE"),
    EQUALS("="),
    //    IN("IN"),
    GREATER_THAN(">"),
    LESS_THAN("<"),
    GREATER_THAN_OR_EQUAL_TO(">="),
    LESS_THAN_OR_EQUAL_TO("<="),
    NOT_EQUAL("<>");

    private final String value;

    SQLOperator(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Turns text like {@code *a*} into {@code %a%}.
     * @param statement The statement to convert.
     * @return The converted statement.
     */
    @NotNull
    public static String accessSyntaxToMySQL(@NotNull String statement) {
        // Turn Access LIKE Syntax into MySQL Syntax
        return statement.replace('*', '%').replace('?', '_');
    }
}
