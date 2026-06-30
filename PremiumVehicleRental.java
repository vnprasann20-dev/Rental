import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// ==========================================
// 1. OOP CORE (Models & Logic) 
// ==========================================
abstract class Vehicle {
    private String vehicleId, brand, model;
    private boolean isAvailable;
    private double baseRate;

    public Vehicle(String vehicleId, String brand, String model, double baseRate, boolean isAvailable) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.baseRate = baseRate;
        this.isAvailable = isAvailable;
    }

    public String getVehicleId() { return vehicleId; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public boolean isAvailable() { return isAvailable; }
    public double getBaseRate() { return baseRate; }

    // Abstract method for Polymorphism
    public abstract double calculateRentalAmount(int days);
}

class Car extends Vehicle {
    public Car(String id, String brand, String model, double rate, boolean isAvailable) { 
        super(id, brand, model, rate, isAvailable); 
    }
    @Override
    public double calculateRentalAmount(int days) { return getBaseRate() * days; }
}

class Bike extends Vehicle {
    public Bike(String id, String brand, String model, double rate, boolean isAvailable) { 
        super(id, brand, model, rate, isAvailable); 
    }
    @Override
    public double calculateRentalAmount(int days) { return (getBaseRate() * days) * 0.85; /* 15% discount */ }
}
// ==========================================
// 2. DATABASE INTEGRATION (JDBC)
// ==========================================
class RentalAgency {
    // UPDATE THESE CREDENTIALS FOR YOUR MYSQL SERVER
    private static final String DB_URL = "jdbc:mysql://localhost:3306/VehicleRentalDB";
    private static final String USER = "root"; 
    private static final String PASS = "9999"; 

    // Create / Add
    public void addVehicle(Vehicle v, String type) throws SQLException {
        String query = "INSERT INTO Vehicles (vehicle_id, vehicle_type, brand, model, base_rate, is_available) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, v.getVehicleId());
            pstmt.setString(2, type);
            pstmt.setString(3, v.getBrand());
            pstmt.setString(4, v.getModel());
            pstmt.setDouble(5, v.getBaseRate());
            pstmt.setBoolean(6, v.isAvailable());
            pstmt.executeUpdate();
        }
    }

    // Read / Fetch All
    public List<Vehicle> getFleet() throws SQLException {
        List<Vehicle> fleet = new ArrayList<>();
        String query = "SELECT * FROM Vehicles";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                String id = rs.getString("vehicle_id");
                String type = rs.getString("vehicle_type");
                String brand = rs.getString("brand");
                String model = rs.getString("model");
                double rate = rs.getDouble("base_rate");
                boolean available = rs.getBoolean("is_available");
                
                if (type.equalsIgnoreCase("Car")) {
                    fleet.add(new Car(id, brand, model, rate, available));
                } else {
                    fleet.add(new Bike(id, brand, model, rate, available));
                }
            }
        }
        return fleet;
    }

    // Read / Fetch Single
    public Vehicle findVehicle(String id) throws SQLException {
        String query = "SELECT * FROM Vehicles WHERE vehicle_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String type = rs.getString("vehicle_type");
                if (type.equalsIgnoreCase("Car")) {
                    return new Car(rs.getString("vehicle_id"), rs.getString("brand"), rs.getString("model"), rs.getDouble("base_rate"), rs.getBoolean("is_available"));
                } else {
                    return new Bike(rs.getString("vehicle_id"), rs.getString("brand"), rs.getString("model"), rs.getDouble("base_rate"), rs.getBoolean("is_available"));
                }
            }
        }
        return null;
    }

    // Update Status
    public void updateVehicleStatus(String id, boolean isAvailable) throws SQLException {
        String query = "UPDATE Vehicles SET is_available = ? WHERE vehicle_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setBoolean(1, isAvailable);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        }
    }
}

// ==========================================
// 3. CUSTOM ULTRA-MODERN UI COMPONENTS
// ==========================================
class RoundedButton extends JButton {
    private Color hoverColor;
    private Color normalColor;

    public RoundedButton(String text, Color normal, Color hover) {
        super(text);
        this.normalColor = normal;
        this.hoverColor = hover;
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { normalColor = hoverColor; repaint(); }
            public void mouseExited(MouseEvent e) { normalColor = normal; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(normalColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 30, 30));
        super.paintComponent(g);
        g2.dispose();
    }
}

class ModernTextField extends JTextField {
    public ModernTextField() {
        setOpaque(false);
        setForeground(Color.WHITE);
        setCaretColor(new Color(3, 218, 198)); 
        setFont(new Font("SansSerif", Font.PLAIN, 16));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(45, 45, 45)); 
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        super.paintComponent(g);
        g2.setColor(new Color(3, 218, 198)); 
        if (hasFocus()) g2.fillRect(0, getHeight() - 2, getWidth(), 2);
        g2.dispose();
    }
}

// ==========================================
// 4. MAIN GUI APPLICATION
// ==========================================
public class PremiumVehicleRental extends JFrame {
    
    private RentalAgency agency = new RentalAgency();
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContent;
    private DefaultTableModel tableModel;

    private final Color BG_DARK = new Color(18, 18, 18);
    private final Color BG_SURFACE = new Color(30, 30, 30);
    private final Color ACCENT_TEAL = new Color(3, 218, 198);
    private final Color ACCENT_HOVER = new Color(1, 162, 146);
    private final Color TEXT_LIGHT = new Color(224, 224, 224);

    public PremiumVehicleRental() {
        setTitle("Byte Rentals - Hackathon Edition");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        initSidebar();
        initMainContent();
        refreshTable();
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel(new GridLayout(6, 1, 0, 15));
        sidebar.setBackground(BG_SURFACE);
        sidebar.setPreferredSize(new Dimension(250, 650));
        sidebar.setBorder(new EmptyBorder(40, 20, 40, 20));

        JLabel logo = new JLabel("Byte Rentals");
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(ACCENT_TEAL);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(logo);

        String[] buttons = {"Fleet   Dashboard", "Add Vehicle", "Rent Vehicle", "Return Vehicle"};
        String[] cards = {"VIEW", "ADD", "RENT", "RETURN"};

        for (int i = 0; i < buttons.length; i++) {
            RoundedButton btn = new RoundedButton(buttons[i], BG_SURFACE, new Color(45, 45, 45));
            btn.setForeground(TEXT_LIGHT);
            int index = i;
            btn.addActionListener(e -> {
                cardLayout.show(mainContent, cards[index]);
                if (cards[index].equals("VIEW")) refreshTable();
            });
            sidebar.add(btn);
        }
        add(sidebar, BorderLayout.WEST);
    }

    private void initMainContent() {
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(BG_DARK);
        mainContent.add(createViewPanel(), "VIEW");
        mainContent.add(createAddPanel(), "ADD");
        mainContent.add(createRentPanel(), "RENT");
        mainContent.add(createReturnPanel(), "RETURN");
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createViewPanel() {
        JPanel panel = createBasePanel("Fleet Dashboard");
        String[] cols = {"ID", "Type", "Brand", "Model", "Rate/Day", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_LIGHT);
        table.setGridColor(new Color(45, 45, 45));
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setSelectionBackground(ACCENT_TEAL);
        table.setSelectionForeground(BG_DARK);
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_SURFACE);
        header.setForeground(ACCENT_TEAL);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(100, 40));
        header.setBorder(BorderFactory.createEmptyBorder());

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 45), 1));
        
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAddPanel() {
        JPanel panel = createBasePanel("Onboard New Vehicle");
        JPanel form = new JPanel(new GridLayout(6, 2, 15, 25));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(30, 50, 150, 200));

        ModernTextField txtId = new ModernTextField();
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Car", "Bike"});
        cbType.setBackground(BG_SURFACE); cbType.setForeground(TEXT_LIGHT);
        ModernTextField txtBrand = new ModernTextField();
        ModernTextField txtModel = new ModernTextField();
        ModernTextField txtRate = new ModernTextField();

        form.add(createLabel("Vehicle ID")); form.add(txtId);
        form.add(createLabel("Classification")); form.add(cbType);
        form.add(createLabel("Make / Brand")); form.add(txtBrand);
        form.add(createLabel("Model")); form.add(txtModel);
        form.add(createLabel("Daily Rate (₹)")); form.add(txtRate);

        RoundedButton btnSubmit = new RoundedButton("Add to Database", ACCENT_TEAL, ACCENT_HOVER);
        btnSubmit.setForeground(BG_DARK);
        form.add(new JLabel("")); form.add(btnSubmit);

        btnSubmit.addActionListener(e -> {
            try {
                if(txtId.getText().isEmpty() || txtBrand.getText().isEmpty() || txtModel.getText().isEmpty()) {
                    throw new IllegalArgumentException("Fields cannot be empty.");
                }
                
                String type = cbType.getSelectedItem().toString();
                Vehicle v = type.equals("Car") ?
                    new Car(txtId.getText(), txtBrand.getText(), txtModel.getText(), Double.parseDouble(txtRate.getText()), true) :
                    new Bike(txtId.getText(), txtBrand.getText(), txtModel.getText(), Double.parseDouble(txtRate.getText()), true);
                
                agency.addVehicle(v, type);
                JOptionPane.showMessageDialog(this, "Vehicle saved to database successfully!");
                txtId.setText(""); txtBrand.setText(""); txtModel.setText(""); txtRate.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid data entry. Please check your inputs.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRentPanel() {
        JPanel panel = createBasePanel("Process Rental");
        JPanel form = new JPanel(new GridLayout(4, 2, 15, 30));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(50, 50, 300, 200));

        ModernTextField txtId = new ModernTextField();
        ModernTextField txtDays = new ModernTextField();
        form.add(createLabel("Vehicle ID")); form.add(txtId);
        form.add(createLabel("Rental Duration (Days)")); form.add(txtDays);

        RoundedButton btnRent = new RoundedButton("Authorize Rental", ACCENT_TEAL, ACCENT_HOVER);
        btnRent.setForeground(BG_DARK);
        form.add(new JLabel("")); form.add(btnRent);

        btnRent.addActionListener(e -> {
            try {
                Vehicle v = agency.findVehicle(txtId.getText());
                int days = Integer.parseInt(txtDays.getText());
                
                if (v != null && v.isAvailable()) {
                    agency.updateVehicleStatus(v.getVehicleId(), false); // Set unavailable in DB
                    double cost = v.calculateRentalAmount(days); // Polymorphism in action
                    JOptionPane.showMessageDialog(this, "Rental Authorized!\nTotal Cost: ₹" + String.format("%.2f", cost));
                    txtId.setText(""); txtDays.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Vehicle unavailable or not found.", "Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(this, "Invalid entry for days.", "Error", JOptionPane.WARNING_MESSAGE); 
            }
        });
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReturnPanel() {
        JPanel panel = createBasePanel("Process Return");
        JPanel form = new JPanel(new GridLayout(3, 2, 15, 30));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(50, 50, 350, 200));

        ModernTextField txtId = new ModernTextField();
        form.add(createLabel("Vehicle ID")); form.add(txtId);

        RoundedButton btnReturn = new RoundedButton("Check-In Vehicle", ACCENT_TEAL, ACCENT_HOVER);
        btnReturn.setForeground(BG_DARK);
        form.add(new JLabel("")); form.add(btnReturn);

        btnReturn.addActionListener(e -> {
            try {
                Vehicle v = agency.findVehicle(txtId.getText());
                if (v != null && !v.isAvailable()) {
                    agency.updateVehicleStatus(v.getVehicleId(), true); // Set available in DB
                    JOptionPane.showMessageDialog(this, "Vehicle checked in successfully.");
                    txtId.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Vehicle is not currently rented or does not exist.", "Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBasePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 30));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 28));
        lbl.setForeground(TEXT_LIGHT);
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(170, 170, 170));
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        return l;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Vehicle> fleet = agency.getFleet();
            for (Vehicle v : fleet) {
                tableModel.addRow(new Object[]{
                    v.getVehicleId(), (v instanceof Car ? "Car" : "Bike"), 
                    v.getBrand(), v.getModel(), "₹" + v.getBaseRate(), 
                    (v.isAvailable() ? "AVAILABLE" : "RENTED")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load data from Database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PremiumVehicleRental().setVisible(true));
    }
}