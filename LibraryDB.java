import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class LibraryDB {

    // -------------------- MySQL DRIVER --------------------
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL Driver Loaded Successfully!");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found: " + e.getMessage());
        }
    }

    // -------------------- CONNECTION --------------------
    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isEmpty() ? fallback : value;
    }

    public static Connection getConnection() {
    try {
        return DriverManager.getConnection(
            env("DB_URL", "jdbc:mysql://localhost:3306/librarydb"),
            env("DB_USER", "root"),
            env("DB_PASSWORD", "")
        );
    } catch (Exception e) {
        System.out.println("Connection Failed: " + e.getMessage());
    }
    return null;
}

    // -------------------- BOOK CRUD --------------------
    public static boolean addBook(int id, String title, String author, double price, int qty) {
        String sql = "INSERT INTO books (book_id, title, author, price, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, title);
            ps.setString(3, author);
            ps.setDouble(4, price);
            ps.setInt(5, qty);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("ADD ERROR: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("DELETE ERROR: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateBookSelectedField(String searchKey, String fieldToUpdate, String newValue) {
        String column;
        switch (fieldToUpdate) {
            case "Title": column = "title"; break;
            case "Author": column = "author"; break;
            case "Price": column = "price"; break;
            case "Quantity": column = "quantity"; break;
            default: return false;
        }

        String sql = "UPDATE books SET " + column + "=? WHERE book_id=? OR LOWER(title)=LOWER(?) OR LOWER(author)=LOWER(?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (column.equals("price")) ps.setDouble(1, Double.parseDouble(newValue));
            else if (column.equals("quantity")) ps.setInt(1, Integer.parseInt(newValue));
            else ps.setString(1, newValue);

            int id = -1;
            try { id = Integer.parseInt(searchKey); } catch (Exception ignored) {}

            ps.setInt(2, id);
            ps.setString(3, searchKey);
            ps.setString(4, searchKey);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("UPDATE ERROR: " + e.getMessage());
            return false;
        }
    }

    public static int getNextBookId() {
        String sql = "SELECT MAX(book_id) FROM books";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            System.out.println("GET NEXT ID ERROR: " + e.getMessage());
        }
        return 1;
    }

    // -------------------- VIEW & SEARCH --------------------
    public static void fillBooksTable(DefaultTableModel model) {

    try {
        Connection con = getConnection();

        String sql = "SELECT * FROM books";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {

            model.addRow(new Object[]{
                rs.getInt("book_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getDouble("price"),
                rs.getInt("quantity")
            });

        }

        con.close();

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public static void searchBooksToTable(String keyword, DefaultTableModel model) {

    model.setRowCount(0);

    try {
        Connection con = getConnection();

        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR book_id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");

        int id = -1;
        try { id = Integer.parseInt(keyword); } catch(Exception ignored) {}
        ps.setInt(3, id);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            Object[] row = {
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
            };

            model.addRow(row);
        }

        con.close();

    } catch(Exception e){
        e.printStackTrace();
    }
}

    // -------------------- BORROW & RETURN --------------------
    public static String borrowBook(int bookId, String username) {
        String checkSql = "SELECT title, quantity FROM books WHERE book_id=?";
        String updateSql = "UPDATE books SET quantity = quantity - 1 WHERE book_id=?";
        String insertSql = "INSERT INTO borrowed_books (book_id, book_name, borrow_date, username) VALUES (?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkSql)) {

            checkPs.setInt(1, bookId);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) return "Book ID not found.";

            String title = rs.getString("title");
            int qty = rs.getInt("quantity");
            if (qty <= 0) return "Book is currently unavailable.";

            try (PreparedStatement updatePs = con.prepareStatement(updateSql);
                 PreparedStatement insertPs = con.prepareStatement(insertSql)) {

                updatePs.setInt(1, bookId);
                updatePs.executeUpdate();

                insertPs.setInt(1, bookId);
                insertPs.setString(2, title);
                insertPs.setDate(3, new java.sql.Date(System.currentTimeMillis()));
                insertPs.setString(4, username);
                insertPs.executeUpdate();

                return "Book borrowed successfully!";
            }

        } catch (SQLException e) {
            System.out.println("BORROW ERROR: " + e.getMessage());
            return "Database error while borrowing.";
        }
    }

    public static String returnBook(int bookId, String username) {
        String checkSql = "SELECT borrow_id FROM borrowed_books WHERE book_id=? AND username=? AND return_date IS NULL";
        String updateBorrowSql = "UPDATE borrowed_books SET return_date=? WHERE borrow_id=?";
        String updateBookSql = "UPDATE books SET quantity = quantity + 1 WHERE book_id=?";

        try (Connection con = getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkSql)) {

            checkPs.setInt(1, bookId);
            checkPs.setString(2, username);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) return "No active borrowed record found.";

            int borrowId = rs.getInt("borrow_id");

            try (PreparedStatement updateBorrowPs = con.prepareStatement(updateBorrowSql);
                 PreparedStatement updateBookPs = con.prepareStatement(updateBookSql)) {

                updateBorrowPs.setDate(1, new java.sql.Date(System.currentTimeMillis()));
                updateBorrowPs.setInt(2, borrowId);
                updateBorrowPs.executeUpdate();

                updateBookPs.setInt(1, bookId);
                updateBookPs.executeUpdate();

                return "Book returned successfully!";
            }

        } catch (SQLException e) {
            System.out.println("RETURN ERROR: " + e.getMessage());
            return "Database error while returning.";
        }
    }

    // -------------------- BORROWED BOOKS STATUS --------------------
    public static void fillAllBorrowedWithStatus(DefaultTableModel model) {
        String sql = "SELECT username, book_id, book_name, borrow_date, return_date FROM borrowed_books ORDER BY borrow_id ASC";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int serial = 1;
            while (rs.next()) {
                String status = (rs.getDate("return_date") == null) ? "Not Returned" : "Returned";
                model.addRow(new Object[]{
                        serial++,
                        rs.getString("username"),
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getDate("borrow_date"),
                        status
                });
            }

        } catch (SQLException e) {
            System.out.println("BORROW STATUS ERROR: " + e.getMessage());
        }
    }

    public static void fillUserBorrowedWithStatus(String username, DefaultTableModel model) {
        String sql = "SELECT book_id, book_name, borrow_date, return_date FROM borrowed_books WHERE username=? ORDER BY borrow_id ASC";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();

            int serial = 1;
            while (rs.next()) {
                String status = (rs.getDate("return_date") == null) ? "Not Returned" : "Returned";
                model.addRow(new Object[]{
                        serial++,
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getDate("borrow_date"),
                        status
                });
            }

        } catch (SQLException e) {
            System.out.println("USER BORROW STATUS ERROR: " + e.getMessage());
        }
    }

    // -------------------- USER MANAGEMENT --------------------
    public static void fillUsersTable(DefaultTableModel model) {
        String sql = "SELECT username, email, role FROM users";
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int serial = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                        serial++,
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role")
                });
            }

        } catch (SQLException e) {
            System.out.println("FILL USERS ERROR: " + e.getMessage());
        }
    }

    public static boolean registerUser(String username, String password, String email) {

    String sql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'user')";

    try (Connection con = getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, username);
        pst.setString(2, Passwords.hash(password));
        pst.setString(3, email);

        return pst.executeUpdate() > 0;

    } catch (SQLException e) {
        System.out.println("Registration Error: " + e.getMessage());
        return false;
    }
}

    // Accounts made before passwords were hashed are converted when they next sign in.
    private static void replaceWithHash(Connection con, String username, String password) {
        try (PreparedStatement ps = con.prepareStatement("UPDATE users SET password=? WHERE username=?")) {
            ps.setString(1, Passwords.hash(password));
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Could not update the stored password: " + e.getMessage());
        }
    }

    public static String login(String username, String password) {
        String role = null;
        try (Connection con = getConnection()) {
            String sql = "SELECT password, role FROM users WHERE username=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String stored = rs.getString("password");
                if (Passwords.matches(password, stored)) {
                    role = rs.getString("role");
                    if (!Passwords.isHashed(stored)) replaceWithHash(con, username, password);
                }
            }

            rs.close();
            pst.close();

        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }
        return role;
    }
}
