/**
 * haven't done table design in a while so bare with me. This might be complicated.
 * <p>
 *     Say we have a User's table, where a single user has the columns:
 *     <ol>
 *         <li>(PK) userId</li>
 *         <li>(FK) themeId</li>
 *         <li>firstName</li>
 *         <li>lastName</li>
 *         <li>email</li>
 *         <li>passwordSalt</li>
 *         <li>passwordHash</li>
 *     </ol>
 * </p>
 * First off, we need to define the columns, which in this example will be called {@code CUsers}
 * and has to implement the {@link TableColumns} interface.
 * {@snippet :
 * public enum CUsers implements TableColumns {
 *     IDENTIFIER("userId"),
 *     THEME_ID("themeId"),
 *     EMAIL("email"),
 *     FIRST_NAME("firstName"),
 *     LAST_NAME("lastName"),
 *     PASSWORD_HASH("passwordHash"),
 *     PASSWORD_SALT("passwordSalt");
 *
 *     private final String value;
 *
 *     CUsers(String value) {
 *         this.value = value;
 *     }
 *
 *     public String getValue() {
 *         return value;
 *     }
 *  }
 * }
 * Next, for this specific example, I prefer to store the password as a single {@link Record}. But like
 * the other fields it has to wrap them in a {@link RecordField}
 * {@snippet :
 * import java.util.Base64;
 * public record Password(RecordField<String> hash, RecordField<byte[]> salt) {
 *
 *     public Password(String hash, byte[] salt) {
 *         this(new RecordField<>("passwordHash", hash), new RecordField<>("passwordSalt", salt,
 *                 (s) -> Base64.getEncoder().encodeToString(s)
 *         ));
 *     }
 *
 *     public String directHash() {
 *         return hash.getValue();
 *     }
 *
 *     public byte[] directSalt() {
 *         return salt.getValue();
 *     }
 * }
 * }
 * And then we further define the actual user as a {@link DBRecord}
 * {@snippet :
 * import java.util.ArrayList;
 *
 * public class User implements DBRecord<UsersTable> {
 *
 *     public final int id;
 *     public final RecordField<Integer> themeId;
 *     public final RecordField<String> firstName;
 *     public final RecordField<String> lastName;
 *     public final RecordField<String> email;
 *     public final Password password;
 *
 *     protected User(int id, int themeId, String firstName, String lastName, String email, Password password) {
 *         this.id = id;
 *         this.themeId = new RecordField<>("themeId", themeId);
 *         this.firstName = new RecordField<>("firstName", firstName);
 *         this.lastName = new RecordField<>("lastName", lastName);
 *         this.email = new RecordField<>("email", email);
 *         this.password = password;
 *     }
 *
 *     @Override
 *     public UsersTable getTable() {
 *         return; // Wherever the table is
 *     }
 *
 *     @Override
 *     public int getRecordId() {
 *         return id;
 *     }
 *
 *     @Override
 *     public ArrayList<RecordField<?>> getFields() {
 *         ArrayList<RecordField<?>> fields = new ArrayList<>();
 *         fields.add(this.themeId);
 *         fields.add(this.firstName);
 *         fields.add(this.lastName);
 *         fields.add(this.email);
 *         fields.add(this.password.hash());
 *         fields.add(this.password.salt());
 *         return fields;
 *     }
 *
 *     @Override
 *     public String toString() {
 *         return "User {" + firstName.getValue() + " " + lastName.getValue() + ", id=" + id + "}";
 *     }
 * }
 * }
 * Take notice that the primary key, is NOT wrapped within a {@link RecordField}, since the primary key
 * is never going to change, it does not need the wrapper and can be stored directly.
 * <p>
 *     And now finally, we may define the actual UsersTable. using the {@link Table} interface and the rest
 *     of the types we have already defined.
 * </p>
 * {@snippet :
 * public class UsersTable implements Table<User, CUsers> {
 *
 *     @Override
 *     public String getName() {
 *         return "tblUsers";
 *     }
 *
 *     @Override
 *     public CUsers getPrimaryKey() {
 *         return CUsers.IDENTIFIER;
 *     }
 *
 *     public static User getUser(int id) {
 *         return DatabaseManager.tblUsers.findById(id);
 *     }
 *
 *     public static int userExists(String email) {
 *         ArrayList<User> users = DatabaseManager.tblUsers.findWhere(
 *                 CUsers.EMAIL, SQLOperator.EQUALS, email
 *         );
 *         if (users.isEmpty()) return -1;
 *         else return users.getFirst().getRecordId();
 *         //TODO: If multiple users exist throw new custom error.
 *     }
 *
 *
 *     @Override
 *     public User of(Object... values) {
 *         return new User(
 *                 (int) values[0],
 *                 (int) values[1],
 *                 (String) values[3],
 *                 (String) values[4],
 *                 (String) values[2],
 *                 new Password((String) values[5], Base64.getDecoder().decode((String)values[6]))
 *         );
 *     }
 *
 *     @Override
 *     public ArrayList<CUsers> getColumns() {
 *         return new ArrayList<>(
 *                 List.of(CUsers.values())
 *         );
 *     }
 * }
 * }
 *
 * The most important and fragile part of this is overriding and implementing {@link Table#of(Object...)}
 * as that's where you wire the given types into a new concrete {@link DBRecord} implementation. Get it wrong
 * and you're fucked lol.
 * @author Lehlogonolo Poole
 * @see DBRecord
 * @see RecordField
 * @see SQLOperator
 * @see Table
 * @see TableColumns
 */
package io.github.yetnt.db;