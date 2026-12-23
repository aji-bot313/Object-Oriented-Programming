import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookGUI extends JFrame {
    private final BookDAO dao = new BookDAO();

    private JTextField txtId, txtTitle, txtAuthor, txtYear, txtSearch;
    private JComboBox<String> cbCategory, cbStatus;
    private JCheckBox chkVulnerable;
    private JLabel lblClock, lblStatus;
    private JTable table;
    private DefaultTableModel tableModel;

    public BookGUI() {
        setTitle("Mini Library - Book Manager");
        setSize(900, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Header + Real-time Clock Thread
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        JLabel lblTitle = new JLabel("Book Manager (JDBC + Swing + Thread)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblClock = new JLabel("Time: --:--:--");
        lblClock.setFont(new Font("Monospaced", Font.PLAIN, 13));
        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(lblClock, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Form + Search + Table
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        // Input Form
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Details"));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtYear = new JTextField();
        cbCategory = new JComboBox<>(new String[]{"Fiction", "Non-Fiction", "History", "Technology", "Self-Help"});
        cbStatus = new JComboBox<>(new String[]{"Available", "Borrowed"});

        formPanel.add(new JLabel("ID (Auto):"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(txtTitle);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(txtAuthor);
        formPanel.add(new JLabel("Publish Year:"));
        formPanel.add(txtYear);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(cbCategory);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cbStatus);

        // CRUD Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnReset = new JButton("Reset Form");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReset);

        // Search Panel + SQL Injection Demo
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search & SQL Injection Demo"));
        txtSearch = new JTextField(22);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        chkVulnerable = new JCheckBox("Vulnerable Mode (SQL Injection Demo)");
        searchPanel.add(new JLabel("Keyword:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        searchPanel.add(chkVulnerable);

        JPanel upperCenter = new JPanel(new BorderLayout(4, 4));
        upperCenter.add(formPanel, BorderLayout.NORTH);
        upperCenter.add(btnPanel, BorderLayout.CENTER);
        upperCenter.add(searchPanel, BorderLayout.SOUTH);

        // Data Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Year", "Category", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        centerPanel.add(upperCenter, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel: Status bar
        lblStatus = new JLabel("Ready.");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));
        add(lblStatus, BorderLayout.SOUTH);

        // Event Listeners
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r, 0).toString());
                txtTitle.setText(tableModel.getValueAt(r, 1).toString());
                txtAuthor.setText(tableModel.getValueAt(r, 2).toString());
                txtYear.setText(tableModel.getValueAt(r, 3).toString());
                cbCategory.setSelectedItem(tableModel.getValueAt(r, 4).toString());
                cbStatus.setSelectedItem(tableModel.getValueAt(r, 5).toString());
            }
        });

        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnReset.addActionListener(e -> resetForm());
        btnSearch.addActionListener(e -> searchBooks());
        btnShowAll.addActionListener(e -> loadDataAsync());

        // Start Clock Thread & Load Data on Background Thread
        startClockThread();
        loadDataAsync();
    }

    private void startClockThread() {
        Thread clockThread = new Thread(() -> {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
            while (true) {
                String time = LocalTime.now().format(fmt);
                SwingUtilities.invokeLater(() -> lblClock.setText("Time: " + time));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void loadDataAsync() {
        lblStatus.setText("Loading data from database...");
        new Thread(() -> {
            List<Book> data = dao.getAll();
            String err = dao.getLastError();
            SwingUtilities.invokeLater(() -> {
                updateTable(data);
                if (!err.isEmpty()) {
                    lblStatus.setText("DB Error: " + err);
                } else {
                    lblStatus.setText("Total books: " + data.size());
                }
            });
        }).start();
    }

    private void addBook() {
        Book b = readForm(false);
        if (b == null) return;

        lblStatus.setText("Saving book...");
        new Thread(() -> {
            boolean ok = dao.insert(b);
            String err = dao.getLastError();
            SwingUtilities.invokeLater(() -> {
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                    resetForm();
                    loadDataAsync();
                } else {
                    String msg = err.isEmpty() ? "Failed to add book." : "Failed to add book:\n" + err;
                    JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
                    lblStatus.setText("Failed to add book: " + err);
                }
            });
        }).start();
    }

    private void updateBook() {
        Book b = readForm(true);
        if (b == null) return;

        lblStatus.setText("Updating book...");
        new Thread(() -> {
            boolean ok = dao.update(b);
            String err = dao.getLastError();
            SwingUtilities.invokeLater(() -> {
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Book updated successfully!");
                    resetForm();
                    loadDataAsync();
                } else {
                    String msg = err.isEmpty() ? "Failed to update book." : "Failed to update book:\n" + err;
                    JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
                    lblStatus.setText("Failed to update book: " + err);
                }
            });
        }).start();
    }

    private void deleteBook() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a book from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(txtId.getText().trim());
        lblStatus.setText("Deleting book...");
        new Thread(() -> {
            boolean ok = dao.delete(id);
            String err = dao.getLastError();
            SwingUtilities.invokeLater(() -> {
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Book deleted successfully!");
                    resetForm();
                    loadDataAsync();
                } else {
                    String msg = err.isEmpty() ? "Failed to delete book." : "Failed to delete book:\n" + err;
                    JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
                    lblStatus.setText("Failed to delete book: " + err);
                }
            });
        }).start();
    }

    private void searchBooks() {
        String keyword = txtSearch.getText();
        boolean vulnerable = chkVulnerable.isSelected();
        lblStatus.setText(vulnerable ? "Searching (VULNERABLE MODE)..." : "Searching (SAFE MODE)...");

        new Thread(() -> {
            List<Book> data = vulnerable ? dao.searchVulnerable(keyword) : dao.searchSafe(keyword);
            String err = dao.getLastError();
            SwingUtilities.invokeLater(() -> {
                updateTable(data);
                if (!err.isEmpty()) {
                    lblStatus.setText("Search Error: " + err);
                } else {
                    lblStatus.setText("Search results (" + (vulnerable ? "Vulnerable" : "Safe") + "): " + data.size() + " book(s)");
                }
            });
        }).start();
    }

    private Book readForm(boolean needId) {
        if (needId && txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a book from the table first.");
            return null;
        }
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String yearStr = txtYear.getText().trim();

        if (title.isEmpty() || author.isEmpty() || yearStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author, and Publish Year are required.");
            return null;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Publish Year must be a valid number.");
            return null;
        }

        String category = (String) cbCategory.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();

        if (needId) {
            return new Book(Integer.parseInt(txtId.getText().trim()), title, author, year, category, status);
        }
        return new Book(title, author, year, category, status);
    }

    private void updateTable(List<Book> data) {
        tableModel.setRowCount(0);
        for (Book b : data) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(), b.getPublishYear(), b.getCategory(), b.getStatus()
            });
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtYear.setText("");
        cbCategory.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookGUI().setVisible(true));
    }
}
