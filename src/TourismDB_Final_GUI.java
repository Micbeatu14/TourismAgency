// File: TourismDB_Final_GUI.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class TourismDB_Final_GUI extends JFrame {
    private Connection conn;
    private JScrollPane centerScrollPane;
    private JTextArea logArea;

    public TourismDB_Final_GUI() {
        setTitle("Tourism Agency System");
        setSize(1350, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(230, 245, 255));
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("TOURISM AGENCY BOOKING SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(new Color(0, 90, 180));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Log area
        logArea = new JTextArea(5, 100);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.BOLD, 14));
        logArea.setBackground(new Color(255, 255, 240));
        add(new JScrollPane(logArea), BorderLayout.SOUTH);

        connectAndShowMainMenu();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void connectAndShowMainMenu() {
        try {
            JTextField urlField = new JTextField("jdbc:oracle:thin:@localhost:1521/XEPDB1", 30);
            JTextField userField = new JTextField(30);
            JPasswordField passField = new JPasswordField(30);

            JPanel form = new JPanel(new GridLayout(0, 1));
            form.add(new JLabel("Database URL:"));
            form.add(urlField);
            form.add(new JLabel("Username:"));
            form.add(userField);
            form.add(new JLabel("Password:"));
            form.add(passField);

            int result = JOptionPane.showConfirmDialog(this, form, "Login",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION)
                System.exit(0);

            String url = urlField.getText().trim();
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            conn = DriverManager.getConnection(url, user, pass);
            log("Connected successfully!");
            showMainMenu();
        } catch (Exception e) {
            log("Connection failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Cannot connect to database.");
            System.exit(0);
        }
    }

    private void showMainMenu() {
        JPanel menu = createMenuPanel();
        menu.setBackground(new Color(135, 206, 250));

        String[] options = { "1. Drop Tables", "2. Create Tables", "3. Populate Tables", "4. Query Menu",
                "5. Add New Customer", "6. Search Customer", "7. Edit Customer", "8. Delete Customer",
                "9. Relational Algebra Tools", "10. Exit" };

        for (String opt : options) {
            JButton btn = createMenuButton(opt);
            btn.addActionListener(e -> handleMainMenu(opt.substring(0, opt.indexOf('.'))));
            menu.add(Box.createVerticalStrut(20));
            menu.add(btn);
        }
        menu.add(Box.createVerticalGlue());

        setCenterContent(new JScrollPane(menu));
        log("Main Menu ready");
    }

    private void showQueryMenu() {
        JPanel menu = createMenuPanel();
        menu.setBackground(new Color(135, 206, 250));

        String[] queries = {
                "1. Total Bookings Per Customer",
                "2. Customer and Flight Details",
                "3. Average Flight Price",
                "4. Cities With Flights OR Hotels",
                "5. Customers With >1 Booking",
                "6. Flights Not Yet Booked (MINUS)",
                "7. Customers With Bookings (EXISTS)",
                "8. Most Expensive Activity per City",
                "9. Show All Customers"
        };

        for (int i = 0; i < queries.length; i++) {
            JButton btn = createMenuButton(queries[i]);
            int idx = i + 1;
            btn.addActionListener(e -> runQueryAndShowBack(idx));
            menu.add(Box.createVerticalStrut(18));
            menu.add(btn);
        }

        // Back button
        JButton backBtn = createBackButton("Back to Main Menu");
        backBtn.addActionListener(e -> showMainMenu());
        menu.add(Box.createVerticalStrut(30));
        menu.add(backBtn);
        menu.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(menu);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        setCenterContent(scroll);
        log("Query Menu opened");
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 200, 50, 200));
        return panel;
    }

    private JButton createMenuButton(String text) {
        JButton b = new JButton("<html><h3 style='padding:15px'>" + text + "</h3></html>");
        b.setMaximumSize(new Dimension(800, 90));
        b.setPreferredSize(new Dimension(800, 90));
        b.setFont(new Font("Segoe UI", Font.BOLD, 22));
        b.setBackground(new Color(30, 144, 255));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton createBackButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 20));
        b.setBackground(new Color(255, 90, 90));
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(300, 60));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Make New Customer
    private void insertCustomer(String id, String name, String address, String email, String phone, String dob) {
        java.sql.Date birthDate = null;
        if (!dob.trim().isEmpty()) {
            try {
                birthDate = java.sql.Date.valueOf(dob.trim());
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format.\nUse YYYY-MM-DD.");
                return;
            }
        }

        String sql = "INSERT INTO Customer (CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, address);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setDate(6, birthDate);

            ps.executeUpdate();
            log("Customer added successfully: " + name);
            JOptionPane.showMessageDialog(this, "New customer added!");
        } catch (SQLException e) {
            log("Insert failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error adding customer:\n" + e.getMessage());
        }
    }

    // Remove Customer
    private void deleteCustomer() {
        String id = JOptionPane.showInputDialog(
                this,
                "Enter the CustomerID to delete:",
                "Delete Customer",
                JOptionPane.PLAIN_MESSAGE);

        if (id == null || id.trim().isEmpty()) {
            log("Delete cancelled (no ID entered).");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete customer ID " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            log("Delete cancelled by user.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM Customer WHERE CustomerID = ?")) {
            ps.setString(1, id.trim());
            int rows = ps.executeUpdate();

            if (rows == 0) {
                log("No customer found with ID " + id);
                JOptionPane.showMessageDialog(this, "No customer exists with that ID.");
            } else {
                log("Customer " + id + " deleted successfully.");
                JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
            }

        } catch (SQLException e) {
            log("Delete failed: " + e.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete customer.\nReason: " + e.getMessage(),
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddCustomerForm() {
        JDialog dialog = new JDialog(this, "Add New Customer", true);
        dialog.setSize(500, 500);
        dialog.setLayout(new GridLayout(8, 2, 10, 10));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField dobField = new JTextField(); // YYYY-MM-DD

        dialog.add(new JLabel("Customer ID:"));
        dialog.add(idField);
        dialog.add(new JLabel("Name:"));
        dialog.add(nameField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Phone Number:"));
        dialog.add(phoneField);
        dialog.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        dialog.add(dobField);

        JButton submitButton = new JButton("Insert Customer");
        submitButton.addActionListener(e -> {
            insertCustomer(
                    idField.getText(),
                    nameField.getText(),
                    addressField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    dobField.getText());
            dialog.dispose();
        });

        dialog.add(new JLabel());
        dialog.add(submitButton);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void editCustomer() {
        String id = JOptionPane.showInputDialog(
                this,
                "Enter CustomerID to edit:",
                "Edit Customer",
                JOptionPane.PLAIN_MESSAGE);

        if (id == null || id.trim().isEmpty()) {
            log("Edit cancelled (no ID).");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT Name, Address, Email, PhoneNumber, DateOfBirth FROM Customer WHERE CustomerID = ?")) {
            ps.setString(1, id.trim());
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Customer not found.");
                log("Customer " + id + " not found.");
                return;
            }

            String name = rs.getString("Name");
            String address = rs.getString("Address");
            String email = rs.getString("Email");
            String phone = rs.getString("PhoneNumber");

            java.sql.Date sqlDob = rs.getDate("DateOfBirth");
            String dob = (sqlDob != null) ? sqlDob.toString() : "";

            JTextField nameField = new JTextField(name, 20);
            JTextField addrField = new JTextField(address, 20);
            JTextField emailField = new JTextField(email, 20);
            JTextField phoneField = new JTextField(phone, 20);
            JTextField dobField = new JTextField(dob, 20);

            JPanel form = new JPanel(new GridLayout(0, 1));
            form.add(new JLabel("Name:"));
            form.add(nameField);
            form.add(new JLabel("Address:"));
            form.add(addrField);
            form.add(new JLabel("Email:"));
            form.add(emailField);
            form.add(new JLabel("Phone Number:"));
            form.add(phoneField);
            form.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
            form.add(dobField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Edit Customer " + id,
                    JOptionPane.OK_CANCEL_OPTION);

            if (result != JOptionPane.OK_OPTION) {
                log("Edit cancelled.");
                return;
            }

            java.sql.Date newDob = null;
            String dobInput = dobField.getText().trim();
            if (!dobInput.isEmpty()) {
                try {
                    newDob = java.sql.Date.valueOf(dobInput);
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid date format.\nUse YYYY-MM-DD.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE Customer SET Name=?, Address=?, Email=?, PhoneNumber=?, DateOfBirth=? WHERE CustomerID=?")) {
                ps2.setString(1, nameField.getText().trim());
                ps2.setString(2, addrField.getText().trim());
                ps2.setString(3, emailField.getText().trim());
                ps2.setString(4, phoneField.getText().trim());
                ps2.setDate(5, newDob);
                ps2.setString(6, id.trim());

                ps2.executeUpdate();

                JOptionPane.showMessageDialog(this, "Customer updated!");
                log("Customer " + id + " updated successfully.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Update failed: " + e.getMessage());
            log("Update failed: " + e.getMessage());
        }
    }

    private void searchCustomers() {
        JPanel searchPanel = new JPanel(new GridLayout(0, 1));

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField idField = new JTextField(20);

        searchPanel.add(new JLabel("Customer ID (optional):"));
        searchPanel.add(idField);

        searchPanel.add(new JLabel("Name contains (optional):"));
        searchPanel.add(nameField);

        searchPanel.add(new JLabel("Email contains (optional):"));
        searchPanel.add(emailField);

        searchPanel.add(new JLabel("Phone contains (optional):"));
        searchPanel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(
                this,
                searchPanel,
                "Search Customers",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            log("Search cancelled.");
            return;
        }

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        // Build dynamic WHERE clause
        StringBuilder sql = new StringBuilder(
                "SELECT CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth FROM Customer WHERE 1=1");

        if (!id.isEmpty())
            sql.append(" AND CustomerID = ?");
        if (!name.isEmpty())
            sql.append(" AND LOWER(Name) LIKE ?");
        if (!email.isEmpty())
            sql.append(" AND LOWER(Email) LIKE ?");
        if (!phone.isEmpty())
            sql.append(" AND PhoneNumber LIKE ?");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (!id.isEmpty())
                ps.setString(index++, id);
            if (!name.isEmpty())
                ps.setString(index++, "%" + name.toLowerCase() + "%");
            if (!email.isEmpty())
                ps.setString(index++, "%" + email.toLowerCase() + "%");
            if (!phone.isEmpty())
                ps.setString(index++, "%" + phone + "%");

            ResultSet rs = ps.executeQuery();

            // Convert result set to JTable
            JTable table = buildTableFromResultSet(rs);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(700, 300));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Search Results",
                    JOptionPane.PLAIN_MESSAGE);

            log("Search completed.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
            log("Search failed: " + e.getMessage());
        }
    }

    private JTable buildTableFromResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        Vector<String> columnNames = new Vector<>();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(meta.getColumnName(i));
        }

        Vector<Vector<Object>> data = new Vector<>();

        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }

        return new JTable(data, columnNames);
    }

    private void runQueryAndShowBack(int q) {

        log("Running Query " + q + "...");
        String sql = switch (q) {
            case 1 ->
                "SELECT c.CustomerID, c.Name, NVL(COUNT(bf.FlightID),0) AS Bookings FROM Customer c LEFT JOIN BooksFlight bf ON c.CustomerID=bf.CustomerID GROUP BY c.CustomerID,c.Name ORDER BY Bookings DESC";
            case 2 ->
                "SELECT c.Name, f.FlightNumber, f.DepartureAirport, f.ArrivalAirport FROM Customer c JOIN BooksFlight bf ON c.CustomerID=bf.CustomerID JOIN Flight f ON bf.FlightID=f.FlightID ORDER BY c.Name";
            case 3 -> "SELECT ROUND(AVG(Price),2) AS AveragePrice FROM Flight";
            case 4 -> "SELECT DepartureAirport AS City FROM Flight UNION SELECT City FROM Location ORDER BY City";
            case 5 ->
                "SELECT c.Name, COUNT(*) FROM Customer c JOIN BooksFlight bf ON c.CustomerID=bf.CustomerID GROUP BY c.Name HAVING COUNT(*)>1";
            case 6 ->
                "SELECT FlightNumber FROM Flight MINUS SELECT f.FlightNumber FROM Flight f JOIN BooksFlight bf ON f.FlightID=bf.FlightID";
            case 7 ->
                "SELECT c.Name FROM Customer c WHERE EXISTS (SELECT 1 FROM BooksFlight bf WHERE bf.CustomerID=c.CustomerID)";
            case 8 ->
                "SELECT l.City, a.ActivityName, a.Price FROM Activity a JOIN ActivityLocation al ON a.ActivityID=al.ActivityID JOIN Location l ON al.LocationID=l.LocationID WHERE (l.City,a.Price) IN (SELECT City,MAX(Price) FROM Activity a2 JOIN ActivityLocation al2 ON a2.ActivityID=al2.ActivityID JOIN Location l2 ON al2.LocationID=l2.LocationID GROUP BY City) ORDER BY a.Price DESC";
            case 9 ->
                "SELECT CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth FROM Customer ORDER BY CustomerID";
            default -> "";
        };

        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            DefaultTableModel model = new DefaultTableModel();
            JTable table = new JTable(model);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            table.setRowHeight(35);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++)
                model.addColumn(meta.getColumnName(i));
            while (rs.next()) {
                Object[] row = new Object[meta.getColumnCount()];
                for (int i = 1; i <= meta.getColumnCount(); i++)
                    row[i - 1] = rs.getObject(i);
                model.addRow(row);
            }

            JPanel resultPanel = new JPanel(new BorderLayout());
            resultPanel.add(new JScrollPane(table), BorderLayout.CENTER);

            JButton backBtn = createBackButton("Back to Query Menu");
            backBtn.addActionListener(e -> showQueryMenu());
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.add(backBtn);
            resultPanel.add(btnPanel, BorderLayout.SOUTH);

            JScrollPane scroll = new JScrollPane(resultPanel);
            scroll.getVerticalScrollBar().setUnitIncrement(20);
            setCenterContent(scroll);
            log("Query " + q + " completed — " + model.getRowCount() + " rows");

        } catch (Exception e) {
            log("Error: " + e.getMessage());
        }
    }

    private void showRelAlgMenu() {

        JPanel menu = createMenuPanel();
        menu.setBackground(new Color(200, 240, 255));

        String[] raOptions = {
                "1. π Projection: Customer Names + Emails",
                "2. σ Selection: Customers Born After 2000",
                "3. × Cross Product: Customer × Flight",
                "4. ∪ Union: Cities from Flights ∪ Cities from Locations",
                "5. − Set Difference: Flights Not Booked"
        };

        for (int i = 0; i < raOptions.length; i++) {
            JButton btn = createMenuButton(raOptions[i]);
            int idx = i + 1;
            btn.addActionListener(e -> runRelAlgQuery(idx));
            menu.add(Box.createVerticalStrut(18));
            menu.add(btn);
        }

        JButton backBtn = createBackButton("Back to Main Menu");
        backBtn.addActionListener(e -> showMainMenu());

        menu.add(Box.createVerticalStrut(30));
        menu.add(backBtn);
        menu.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(menu);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        setCenterContent(scroll);
        log("Relational Algebra Menu opened");
    }

    // Relational Algebra Queries
    private void runRelAlgQuery(int raNum) {

        String sql = switch (raNum) {

            // π Projection
	// π{Name, Email}(Customer)
            case 1 -> """
                        SELECT Name, Email
                        FROM Customer
                    """;

            // σ Selection
	// σ{DateOfBirth > '2000-01-01'}(Customer)
            case 2 -> """
                        SELECT *
                        FROM Customer
                        WHERE DateOfBirth > DATE '2000-01-01'
                    """;

            // × Cross Product
	// Customer × Flight
            case 3 -> """
                        SELECT *
                        FROM Customer
                        CROSS JOIN Flight
                    """;

            // ∪ Union
	// π{DepartureAirport}(Flight)    ∪    π{City}(Location)
            case 4 -> """
                        SELECT DepartureAirport AS City
                        FROM Flight
                        UNION
                        SELECT City
                        FROM Location
                    """;

            // − Set Difference
	// π{FlightID}(Flight)   −   π{FlightID}(BooksFlight)
            case 5 -> """
                        SELECT FlightID
                        FROM Flight
                        MINUS
                        SELECT FlightID
                        FROM BooksFlight
                    """;

            default -> null;
        };

        if (sql == null)
            return;

        try (Statement s = conn.createStatement();
                ResultSet rs = s.executeQuery(sql)) {

            DefaultTableModel model = new DefaultTableModel();
            JTable table = new JTable(model);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            table.setRowHeight(35);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++)
                model.addColumn(meta.getColumnName(i));

            while (rs.next()) {
                Object[] row = new Object[meta.getColumnCount()];
                for (int i = 1; i <= meta.getColumnCount(); i++)
                    row[i - 1] = rs.getObject(i);
                model.addRow(row);
            }

            JPanel resultPanel = new JPanel(new BorderLayout());
            resultPanel.add(new JScrollPane(table), BorderLayout.CENTER);

            JButton backBtn = createBackButton("Back to Relational Algebra Menu");
            backBtn.addActionListener(e -> showRelAlgMenu());

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
            bottom.add(backBtn);
            resultPanel.add(bottom, BorderLayout.SOUTH);

            setCenterContent(new JScrollPane(resultPanel));
            log("RA Query " + raNum + " executed.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            log("RA error: " + e.getMessage());
        }
    }

    private void setCenterContent(JScrollPane scrollPane) {
        if (centerScrollPane != null)
            remove(centerScrollPane);
        centerScrollPane = scrollPane;
        centerScrollPane.getVerticalScrollBar().setUnitIncrement(20);
        add(centerScrollPane, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void handleMainMenu(String choice) {
        switch (choice) {
            case "1" -> {
                dropTables();
                showMainMenu();
            }
            case "2" -> {
                createTables();
                showMainMenu();
            }
            case "3" -> {
                populateTables();
                showMainMenu();
            }
            case "4" -> showQueryMenu();
            case "5" -> showAddCustomerForm();
            case "6" -> searchCustomers();
            case "7" -> editCustomer();
            case "8" -> deleteCustomer();
            case "9" -> showRelAlgMenu();
            case "10" -> {
                log("Thank you! Goodbye!");
                System.exit(0);
            }
        }
    }

    private void dropTables() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "This deletes every table and all of its data. Continue?",
                "Confirm Drop",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            log("Drop cancelled.");
            return;
        }
        runScript("drop_tables.sql", "Tables dropped.");
    }

    private void createTables() {
        runScript("create_tables.sql", "Tables created.");
    }

    private void populateTables() {
        runScript("sample_data.sql", "Sample data added.");
    }

    // Runs every statement in one of the files in the sql folder, stopping at the first error
    private void runScript(String fileName, String doneMessage) {
        try (Statement s = conn.createStatement()) {
            for (String sql : readStatements(Path.of("sql", fileName))) {
                try {
                    s.executeUpdate(sql);
                } catch (SQLException e) {
                    // ORA-00942: the table does not exist, so there is nothing to drop
                    if (!(sql.startsWith("DROP TABLE") && e.getErrorCode() == 942))
                        throw e;
                }
            }
            log(doneMessage);
        } catch (IOException e) {
            log("Cannot read " + e.getMessage() + ". Start the program from the project folder.");
        } catch (SQLException e) {
            log(fileName + " failed: " + e.getMessage());
            JOptionPane.showMessageDialog(this, fileName + " failed:\n" + e.getMessage());
        }
    }

    // Splits a SQL file into statements, skipping comment lines
    private static List<String> readStatements(Path file) throws IOException {
        StringBuilder text = new StringBuilder();
        for (String line : Files.readAllLines(file)) {
            if (!line.trim().startsWith("--"))
                text.append(line).append("\n");
        }
        List<String> statements = new ArrayList<>();
        for (String sql : text.toString().split(";")) {
            if (!sql.isBlank())
                statements.add(sql.trim());
        }
        return statements;
    }

    private void log(String msg) {
        logArea.append("→ " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TourismDB_Final_GUI::new);
    }
}
