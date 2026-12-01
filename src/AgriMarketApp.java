package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.List;

public class AgriMarketApp extends JFrame implements MarketUI {
    private final MarketRepository repository;
    private final BuyerRepository buyerRepository;
    private final OrderRepository orderRepository;
    private final DefaultTableModel tableModel;
    private final JTable productsTable;
    private final JLabel lblRoleStatusBar;
    private final JPanel contextualControlDock;
    private JTextArea txtChatWindow;
    private TableRowSorter<DefaultTableModel> sorter;
    private String activeRole = "Farmer";
    private Buyer currentBuyer = null;

    public AgriMarketApp() {
        super("AgriMarket Connect ? Decentralized Agricultural Network Platform");
        repository = new MarketRepository("farmers_products.csv");
        buyerRepository = new BuyerRepository("buyers.csv");
        orderRepository = new OrderRepository("orders.csv");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 760);
        setLocationRelativeTo(null);

        getContentPane().setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        lblRoleStatusBar = new JLabel();

        add(buildNavigationBarComponent(), BorderLayout.NORTH);
        contextualControlDock = new JPanel(new BorderLayout());
        contextualControlDock.setPreferredSize(new Dimension(280, 0));
        contextualControlDock.setBorder(new EmptyBorder(8, 8, 8, 8));
        add(contextualControlDock, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Farmer", "Location", "Product", "Category", "Price/kg", "Quantity", "Harvest Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(tableModel);
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productsTable.setFillsViewportHeight(true);
        sorter = new TableRowSorter<>(tableModel);
        productsTable.setRowSorter(sorter);

        add(buildCenterWorkspaceGrid(), BorderLayout.CENTER);
        refreshControlDockContext();
        loadTableData();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AgriMarketApp().buildMainFrame().setVisible(true));
    }

    @Override
    public JFrame buildMainFrame() {
        return this;
    }

    private JPanel buildNavigationBarComponent() {
        JPanel navBar = new JPanel(new BorderLayout(10, 10));
        navBar.setBackground(new Color(6, 95, 70));

        JPanel titleArea = new JPanel();
        titleArea.setOpaque(false);
        titleArea.setLayout(new BoxLayout(titleArea, BoxLayout.Y_AXIS));
        JLabel systemTitle = new JLabel("AgriMarket Connect");
        systemTitle.setForeground(new Color(34, 197, 94));
        systemTitle.setFont(systemTitle.getFont().deriveFont(Font.BOLD, 22f));
        JLabel systemSubtitle = new JLabel("Direct-to-Consumer Digital Capstone Logistics Engine");
        systemSubtitle.setForeground(new Color(210, 250, 230));
        systemSubtitle.setFont(systemSubtitle.getFont().deriveFont(11f));
        titleArea.add(systemTitle);
        titleArea.add(systemSubtitle);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        lblRoleStatusBar.setForeground(Color.WHITE);
        lblRoleStatusBar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(24, 64, 45)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        lblRoleStatusBar.setOpaque(true);
        lblRoleStatusBar.setBackground(new Color(8, 56, 43));
        JButton btnAccount = new JButton("Account");
        btnAccount.addActionListener(e -> showAccountDialog());
        JButton btnToggleRole = new JButton("Switch View Profile Context");
        btnToggleRole.addActionListener(e -> {
            activeRole = activeRole.equals("Farmer") ? "Buyer" : "Farmer";
            lblRoleStatusBar.setText("Logged in as: " + activeRole.toUpperCase() + (currentBuyer != null ? " - " + currentBuyer.getName() : ""));
            refreshControlDockContext();
        });
        rightPanel.add(lblRoleStatusBar);
        rightPanel.add(btnAccount);
        rightPanel.add(btnToggleRole);

        navBar.add(titleArea, BorderLayout.WEST);
        navBar.add(rightPanel, BorderLayout.EAST);
        return navBar;
    }

    private void refreshControlDockContext() {
        contextualControlDock.removeAll();
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        lblRoleStatusBar.setText("Logged in as: " + activeRole.toUpperCase());

        if (activeRole.equals("Farmer")) {
            panel.add(createSectionLabel("Farmer Management Terminal", new Color(34,197,94)));
            JTextField txtId = createTextField("Product ID (e.g., PRD-105)");
            JTextField txtFarmer = createTextField("Your Name");
            JTextField txtLocation = createTextField("Harvest Location");
            JTextField txtCropName = createTextField("Crop/Commodity Name");
            JComboBox<String> cmbCategory = new JComboBox<>(new String[]{"Rice", "Vegetables", "Fruits", "Livestock", "Organic"});
            cmbCategory.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            JTextField txtPrice = createTextField("Price per Kilo (PHP)");
            JTextField txtQty = createTextField("Available Volume (kg)");
            JTextField txtHarvestDate = createTextField("Harvest Date (YYYY-MM-DD)");

            JButton btnInsert = new JButton("Publish Product to Open Marketplace");
            styleGreenButton(btnInsert);
            btnInsert.addActionListener(e -> {
                if (txtId.getText().isBlank() || txtCropName.getText().isBlank() || txtPrice.getText().isBlank()) {
                    showErrorDialog("Product ID, product name, and price are required.");
                    return;
                }
                try {
                    String categoryValue = cmbCategory.getSelectedItem() == null ? "Uncategorized" : cmbCategory.getSelectedItem().toString();
                    MarketItem newItem = new MarketItem(
                            txtId.getText().trim(), txtFarmer.getText().trim(), txtLocation.getText().trim(),
                            txtCropName.getText().trim(), categoryValue,
                            Double.parseDouble(txtPrice.getText().trim()), Integer.parseInt(txtQty.getText().trim()),
                            txtHarvestDate.getText().trim()
                    );
                    repository.create(newItem);
                    clearFields(txtId, txtFarmer, txtLocation, txtCropName, txtPrice, txtQty, txtHarvestDate);
                    cmbCategory.setSelectedIndex(-1);
                    loadTableData();
                } catch (NumberFormatException ex) {
                    showErrorDialog("Please enter valid numeric values for price and quantity.");
                }
            });

            panel.add(txtId);
            panel.add(txtFarmer);
            panel.add(txtLocation);
            panel.add(txtCropName);
            panel.add(cmbCategory);
            panel.add(txtPrice);
            panel.add(txtQty);
            panel.add(txtHarvestDate);
            panel.add(Box.createVerticalStrut(10));
            panel.add(btnInsert);
            panel.add(Box.createVerticalStrut(16));
            panel.add(createSectionLabel("Update Selection Stock Settings", new Color(200, 245, 220)));

            JTextField txtNewPrice = createTextField("New Revised Price (PHP)");
            JTextField txtNewQty = createTextField("Adjusted Inventory Weight (kg)");
            JButton btnUpdate = new JButton("Commit Records Modification");
            styleGreenButton(btnUpdate);
            btnUpdate.addActionListener(e -> {
                MarketItem item = getSelectedMarketItem();
                if (item == null) {
                    showErrorDialog("Please select an item to update.");
                    return;
                }
                if (txtNewPrice.getText().isBlank() || txtNewQty.getText().isBlank()) {
                    showErrorDialog("Please provide both a new price and updated quantity.");
                    return;
                }
                try {
                    item.updateStockAndPrice(Double.parseDouble(txtNewPrice.getText().trim()), Integer.parseInt(txtNewQty.getText().trim()));
                    repository.update(item);
                    loadTableData();
                    txtNewPrice.setText("");
                    txtNewQty.setText("");
                } catch (NumberFormatException ex) {
                    showErrorDialog("Please enter valid numeric values for price and quantity.");
                }
            });

            panel.add(txtNewPrice);
            panel.add(txtNewQty);
            panel.add(btnUpdate);
        } else {
            panel.add(createSectionLabel("Buyer Procurement Center", new Color(34,197,94)));
            panel.add(createSmallLabel("Query Filtering Search Profiles:"));

            JTextField txtSearch = createTextField("Search via Crop Name...");
            txtSearch.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    String query = txtSearch.getText().trim();
                    if (query.isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query, 3));
                    }
                }
            });

            panel.add(txtSearch);
            panel.add(Box.createVerticalStrut(12));
            panel.add(createSectionLabel("Direct-to-Farmer Negotiator Chat", new Color(34,197,94)));

            txtChatWindow = new JTextArea(8, 20);
            txtChatWindow.setEditable(false);
            txtChatWindow.setLineWrap(true);
            txtChatWindow.setWrapStyleWord(true);
            txtChatWindow.setText("--- Secure Messaging Channel Opened ---\nSelect an item and write a message below to arrange delivery.\n");
            JScrollPane chatScroll = new JScrollPane(txtChatWindow);
            chatScroll.setPreferredSize(new Dimension(Integer.MAX_VALUE, 160));
            panel.add(chatScroll);

            JTextField txtMessageInput = createTextField("Type negotiation message...");
            JButton btnSendMsg = new JButton("Dispatch Message Packet");
            styleGreenButton(btnSendMsg);
            btnSendMsg.addActionListener(e -> {
                MarketItem selected = getSelectedMarketItem();
                if (selected != null && !txtMessageInput.getText().isBlank()) {
                    txtChatWindow.append("\n[You ? " + selected.getFarmerName() + "]: " + txtMessageInput.getText().trim());
                    txtMessageInput.setText("");
                }
            });
            panel.add(txtMessageInput);
            panel.add(btnSendMsg);
        }

        contextualControlDock.add(panel, BorderLayout.NORTH);
        contextualControlDock.revalidate();
        contextualControlDock.repaint();
    }

    private JPanel buildCenterWorkspaceGrid() {
        JPanel centerPane = new JPanel(new BorderLayout(12, 12));
        centerPane.setOpaque(false);

        JScrollPane tableScroll = new JScrollPane(productsTable);
        centerPane.add(tableScroll, BorderLayout.CENTER);

        JPanel actionFooterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));

        JButton btnDeleteRecord = new JButton("Remove Crop Posting");
        styleGreenButton(btnDeleteRecord);
        btnDeleteRecord.addActionListener(e -> {
            MarketItem item = getSelectedMarketItem();
            if (item != null) {
                repository.delete(item);
                loadTableData();
            }
        });

        JButton btnPurchaseOrder = new JButton("Lock In Purchase Agreement");
        styleGreenButton(btnPurchaseOrder);
        btnPurchaseOrder.addActionListener(e -> {
            MarketItem item = getSelectedMarketItem();
            if (item != null) {
                if (currentBuyer == null) {
                    int opt = JOptionPane.showConfirmDialog(this, "You must be logged in to place an order.\nOpen account dialog now?", "Login Required", JOptionPane.YES_NO_OPTION);
                    if (opt == JOptionPane.YES_OPTION) showAccountDialog();
                    return;
                }

                String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity to purchase (kg):", "1");
                if (qtyStr == null) return;
                try {
                    int q = Integer.parseInt(qtyStr.trim());
                    if (q <= 0 || q > item.getQuantityAvailable()) {
                        showErrorDialog("Invalid quantity or insufficient stock.");
                        return;
                    }
                    String orderId = "ORD-" + System.currentTimeMillis();
                    Order o = new Order(orderId, currentBuyer.getId(), item.getProductId(), q, item.getPricePerKg(), LocalDate.now().toString());
                    orderRepository.create(o);
                    item.updateStockAndPrice(item.getPricePerKg(), item.getQuantityAvailable() - q);
                    repository.update(item);
                    loadTableData();
                    JOptionPane.showMessageDialog(this, "Order created: " + orderId, "Order Logged Successfully", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                    showErrorDialog("Please enter a valid integer quantity.");
                }
            }
        });


        actionFooterRow.add(btnPurchaseOrder);
        actionFooterRow.add(btnDeleteRecord);
        centerPane.add(actionFooterRow, BorderLayout.SOUTH);
        return centerPane;
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        List<MarketItem> items = repository.readAll();
        for (MarketItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getProductId(),
                    item.getFarmerName(),
                    item.getLocation(),
                    item.getProductName(),
                    item.getCategory(),
                    item.getPricePerKg(),
                    item.getQuantityAvailable(),
                    item.getHarvestDate()
            });
        }
    }

    private MarketItem getSelectedMarketItem() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        int modelRow = productsTable.convertRowIndexToModel(selectedRow);
        String id = tableModel.getValueAt(modelRow, 0).toString();
        return repository.findById(id);
    }

    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setPreferredSize(new Dimension(200, 32));
        field.setFont(field.getFont().deriveFont(14f));
        field.setBorder(BorderFactory.createTitledBorder(placeholder));
        return field;
    }

    private void styleGreenButton(AbstractButton b) {
        b.setBackground(new Color(34, 197, 94));
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
    }

    private JLabel createSectionLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        return label;
    }

    private JLabel createSmallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(148, 163, 184));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        return label;
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showAccountDialog() {
        String[] options = {"Login", "Register", "Profile/Logout", "Cancel"};
        int sel = JOptionPane.showOptionDialog(this, "Account actions", "Account",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (sel == 0) showLoginDialog();
        else if (sel == 1) showRegisterDialog();
        else if (sel == 2) showProfileDialog();
    }

    private void showLoginDialog() {
        JPanel p = new JPanel(new GridLayout(0, 1));
        JTextField idField = new JTextField();
        p.add(new JLabel("Buyer ID:"));
        p.add(idField);
        int res = JOptionPane.showConfirmDialog(this, p, "Login", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            if (id.isEmpty()) { showErrorDialog("Enter buyer ID"); return; }
            Buyer b = buyerRepository.findById(id);
            if (b == null) { showErrorDialog("Buyer not found. Please register first."); return; }
            currentBuyer = b;
            lblRoleStatusBar.setText("Logged in as: " + activeRole.toUpperCase() + " - " + currentBuyer.getName());
        }
    }

    private void showRegisterDialog() {
        JPanel p = new JPanel(new GridLayout(0, 1));
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addrField = new JTextField();
        p.add(new JLabel("Buyer ID:")); p.add(idField);
        p.add(new JLabel("Name:")); p.add(nameField);
        p.add(new JLabel("Email:")); p.add(emailField);
        p.add(new JLabel("Phone:")); p.add(phoneField);
        p.add(new JLabel("Address:")); p.add(addrField);
        int res = JOptionPane.showConfirmDialog(this, p, "Register Buyer", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            if (id.isEmpty() || nameField.getText().trim().isEmpty()) { showErrorDialog("ID and name required"); return; }
            if (buyerRepository.findById(id) != null) { showErrorDialog("ID already exists"); return; }
            Buyer b = new Buyer(id, nameField.getText().trim(), emailField.getText().trim(), phoneField.getText().trim(), addrField.getText().trim());
            buyerRepository.create(b);
            currentBuyer = b;
            lblRoleStatusBar.setText("Logged in as: " + activeRole.toUpperCase() + " - " + currentBuyer.getName());
        }
    }

    private void showProfileDialog() {
        if (currentBuyer == null) { showErrorDialog("No buyer logged in."); return; }
        String[] opts = {"Logout", "Close"};
        int sel = JOptionPane.showOptionDialog(this, "Buyer: " + currentBuyer.getName() + "\nEmail: " + currentBuyer.getEmail() + "\nPhone: " + currentBuyer.getPhone() + "\nAddress: " + currentBuyer.getAddress(), "Profile", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[1]);
        if (sel == 0) {
            currentBuyer = null;
            lblRoleStatusBar.setText("Logged in as: " + activeRole.toUpperCase());
        }
    }

    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }
}
