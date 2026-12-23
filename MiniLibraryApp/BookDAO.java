import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    // Adjust host/port/user/password if needed (default XAMPP: port 3306, user root, empty password)
    private static final String URL = "jdbc:mysql://localhost:3306/mini_library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private String lastError = "";

    public String getLastError() {
        return lastError;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // CREATE with manual transaction (commit / rollback)
    public boolean insert(Book book) {
        String sql = "INSERT INTO books (title, author, publish_year, category, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        lastError = "";
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, book.getTitle());
                ps.setString(2, book.getAuthor());
                ps.setInt(3, book.getPublishYear());
                ps.setString(4, book.getCategory());
                ps.setString(5, book.getStatus());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // READ ALL
    public List<Book> getAll() {
        List<Book> list = new ArrayList<>();
        lastError = "";
        String sql = "SELECT id, title, author, publish_year, category, status FROM books ORDER BY id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
        }
        return list;
    }

    // UPDATE with manual transaction (commit / rollback)
    public boolean update(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, publish_year = ?, category = ?, status = ? WHERE id = ?";
        Connection conn = null;
        lastError = "";
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, book.getTitle());
                ps.setString(2, book.getAuthor());
                ps.setInt(3, book.getPublishYear());
                ps.setString(4, book.getCategory());
                ps.setString(5, book.getStatus());
                ps.setInt(6, book.getId());
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // DELETE with manual transaction (commit / rollback)
    public boolean delete(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        Connection conn = null;
        lastError = "";
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int affected = ps.executeUpdate();
                conn.commit();
                return affected > 0;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // SAFE SEARCH (PreparedStatement - immune to SQL Injection)
    public List<Book> searchSafe(String keyword) {
        List<Book> list = new ArrayList<>();
        lastError = "";
        String sql = "SELECT id, title, author, publish_year, category, status FROM books WHERE title LIKE ? OR author LIKE ? ORDER BY id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
        }
        return list;
    }

    // VULNERABLE SEARCH (String concatenation - for SQL Injection demo only)
    public List<Book> searchVulnerable(String keyword) {
        List<Book> list = new ArrayList<>();
        lastError = "";
        String sql = "SELECT id, title, author, publish_year, category, status FROM books WHERE title LIKE '%" + keyword + "%'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            e.printStackTrace();
        }
        return list;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getInt("publish_year"),
            rs.getString("category"),
            rs.getString("status")
        );
    }
}
