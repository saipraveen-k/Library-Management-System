import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Needs an empty librarydb. CI runs it against MySQL. */
public class LoginTest {
    public static void main(String[] args) throws Exception {
        check(LibraryDB.registerUser("asha", "correct horse", "asha@example.com"), "register");
        check("user".equals(LibraryDB.login("asha", "correct horse")), "right password signs in");
        check(LibraryDB.login("asha", "wrong") == null, "wrong password is refused");
        check(LibraryDB.login("nobody", "x") == null, "unknown user is refused");
        check(Passwords.isHashed(stored("asha")), "new password is stored hashed");

        try (Connection con = LibraryDB.getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate("INSERT INTO users VALUES ('old', 'plain-text', 'old@example.com', 'admin')");
        }
        check(LibraryDB.login("old", "wrong") == null, "old account refuses a wrong password");
        check("admin".equals(LibraryDB.login("old", "plain-text")), "old account can still sign in");
        check(Passwords.isHashed(stored("old")), "old password is replaced with a hash");
        check("admin".equals(LibraryDB.login("old", "plain-text")), "and still works afterwards");
    }

    private static String stored(String username) throws Exception {
        try (Connection con = LibraryDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT password FROM users WHERE username='" + username + "'")) {
            rs.next();
            return rs.getString(1);
        }
    }

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError("FAILED: " + name);
        System.out.println("ok: " + name);
    }
}
