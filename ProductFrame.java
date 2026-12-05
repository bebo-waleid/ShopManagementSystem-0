package com.shop.ui;

import com.shop.dao.CategoryDAO;
import com.shop.dao.ProductDAO;
import com.shop.model.Category;
import com.shop.model.Product;
import com.shop.model.User;
import com.shop.util.Session;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Member 3: Products Management Screen (extends JPanel for MainFrame CardLayout).
 */
public class ProductFrame extends JPanel {

    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtQuantity;
    private JTextField txtReorderLevel;
    private JTextField txtSearch;
    private JComboBox<Category> cmbCategory;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;

    private JTable tblProducts;
    private DefaultTableModel tableModel;

    private JLabel lblPermissionBadge;

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;
    private int selectedProductId = -1;

    public ProductFrame() {
        this.productDAO = new ProductDAO();
        this.categoryDAO = new CategoryDAO();

        initUI();
        loadCategories();
        loadProducts();
        applyPermissions();
    }

    private void initUI() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIComponents.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Top Header + Form Card
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setOpaque(false);
        topContainer.add(buildHeaderPanel(), BorderLayout.NORTH);
        topContainer.add(buildFormCard(), BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleGroup = new JPanel(new BorderLayout(0, 2));
        titleGroup.setOpaque(false);

        JLabel lblTitle = new JLabel("Products Management");
        lblTitle.setFont(UIComponents.FONT_TITLE);
        lblTitle.setForeground(UIComponents.TEXT_PRIMARY);

        JLabel lblSubtitle = new JLabel("Add, view, edit, delete, and search shop products");
        lblSubtitle.setFont(UIComponents.FONT_INPUT);
        lblSubtitle.setForeground(UIComponents.TEXT_MUTED);

        titleGroup.add(lblTitle, BorderLayout.NORTH);
        titleGroup.add(lblSubtitle, BorderLayout.SOUTH);

        lblPermissionBadge = new JLabel();
        lblPermissionBadge.setFont(UIComponents.FONT_LABEL);
        lblPermissionBadge.setOpaque(true);
        lblPermissionBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblPermissionBadge);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UIComponents.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIComponents.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblSection = new JLabel("Product Details");
        lblSection.setFont(UIComponents.FONT_SECTION);
        lblSection.setForeground(UIComponents.TEXT_PRIMARY);
        card.add(lblSection, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 8, 12);

        txtName = new JTextField();
        txtPrice = new JTextField();
        txtQuantity = new JTextField();
        txtReorderLevel = new JTextField();
        cmbCategory = new JComboBox<>();

        UIComponents.styleTextField(txtName);
        UIComponents.styleTextField(txtPrice);
        UIComponents.styleTextField(txtQuantity);
        UIComponents.styleTextField(txtReorderLevel);
        UIComponents.styleComboBox(cmbCategory);

        // Row 0: Labels for Name & Price
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.5;
        fieldsPanel.add(UIComponents.createFieldLabel("Product Name *"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(4, 12, 4, 6);
        fieldsPanel.add(UIComponents.createFieldLabel("Price *"), gbc);

        // Row 1: Fields for Name & Price
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 6, 10, 12);
        fieldsPanel.add(txtName, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 12, 10, 6);
        fieldsPanel.add(txtPrice, gbc);

        // Row 2: Labels for Quantity & Reorder Level
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.insets = new Insets(2, 6, 4, 12);
        fieldsPanel.add(UIComponents.createFieldLabel("Quantity *"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(2, 12, 4, 6);
        fieldsPanel.add(UIComponents.createFieldLabel("Reorder Level *"), gbc);

        // Row 3: Fields for Quantity & Reorder Level
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 6, 10, 12);
        fieldsPanel.add(txtQuantity, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 12, 10, 6);
        fieldsPanel.add(txtReorderLevel, gbc);

        // Row 4: Label for Category
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.insets = new Insets(2, 6, 4, 12);
        fieldsPanel.add(UIComponents.createFieldLabel("Category *"), gbc);

        // Row 5: Category ComboBox
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 6, 4, 12);
        fieldsPanel.add(cmbCategory, gbc);

        // Row 5 col 1: Hint text
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 12, 4, 6);
        JLabel lblHint = new JLabel("Tip: Click any table row below to edit or delete a product.");
        lblHint.setFont(UIComponents.FONT_INPUT);
        lblHint.setForeground(UIComponents.TEXT_MUTED);
        fieldsPanel.add(lblHint, gbc);

        card.add(fieldsPanel, BorderLayout.CENTER);

        // Action Buttons Row
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttonsPanel.setOpaque(false);

        btnAdd = UIComponents.createButton("Add", UIComponents.COLOR_SUCCESS);
        btnUpdate = UIComponents.createButton("Update", UIComponents.COLOR_PRIMARY);
        btnDelete = UIComponents.createButton("Delete", UIComponents.COLOR_DANGER);
        btnClear = UIComponents.createButton("Clear", UIComponents.COLOR_NEUTRAL);

        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);

        card.add(buttonsPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UIComponents.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIComponents.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        // Search Bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);

        JLabel lblSearch = new JLabel("Products List");
        lblSearch.setFont(UIComponents.FONT_SECTION);
        lblSearch.setForeground(UIComponents.TEXT_PRIMARY);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchControls.setOpaque(false);

        JLabel lblSearchHint = UIComponents.createFieldLabel("Search:");
        txtSearch = new JTextField();
        UIComponents.styleTextField(txtSearch);
        txtSearch.setPreferredSize(new Dimension(240, 34));
        txtSearch.setToolTipText("Search by product name (leave empty to show all)");
        txtSearch.addActionListener(e -> handleSearch());

        btnSearch = UIComponents.createButton("Search", UIComponents.COLOR_PRIMARY);
        btnSearch.setPreferredSize(new Dimension(100, 34));
        btnSearch.addActionListener(e -> handleSearch());

        searchControls.add(lblSearchHint);
        searchControls.add(txtSearch);
        searchControls.add(btnSearch);

        searchBar.add(lblSearch, BorderLayout.WEST);
        searchBar.add(searchControls, BorderLayout.EAST);
        card.add(searchBar, BorderLayout.NORTH);

        // Products Table
        String[] columns = {"ID", "Product Name", "Price", "Quantity", "Reorder Level", "Category"};
        tableModel = UIComponents.createReadOnlyTableModel(columns);

        tblProducts = new JTable(tableModel);
        UIComponents.styleTable(tblProducts);
        tblProducts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configureTableRenderers();

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblProducts);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIComponents.BORDER_LIGHT, 1));
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void configureTableRenderers() {
        DefaultTableCellRenderer cellRenderer = new ProductCellRenderer();

        for (int i = 0; i < tblProducts.getColumnCount(); i++) {
            tblProducts.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        tblProducts.getColumnModel().getColumn(0).setPreferredWidth(55);
        tblProducts.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblProducts.getColumnModel().getColumn(2).setPreferredWidth(90);
        tblProducts.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblProducts.getColumnModel().getColumn(4).setPreferredWidth(110);
        tblProducts.getColumnModel().getColumn(5).setPreferredWidth(140);
    }

    /**
     * Reads all rows with productDAO.getAll() and calls fillTable().
     */
    public void loadProducts() {
        List<Product> products = productDAO.getAll();
        fillTable(products);
    }

    /**
     * Clears tableModel and adds one row per item.
     */
    public void fillTable(List<Product> products) {
        tableModel.setRowCount(0);
        if (products == null) {
            return;
        }
        for (Product p : products) {
            Object[] row = {
                p.getId(),
                p.getName(),
                String.format("%.2f", p.getPrice()),
                p.getQuantity(),
                p.getReorderLevel(),
                p.getCategoryName() != null ? p.getCategoryName() : ""
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Validates, builds Product with readForm(), calls productDAO.add(), reloads table.
     */
    public void handleAdd() {
        if (!validateInput()) {
            return;
        }
        Product product = readForm();
        product.setId(0);

        if (productDAO.add(product)) {
            UIComponents.showSuccess(this, "Product added successfully!");
            loadProducts();
            clearForm();
        } else {
            UIComponents.showError(this, "Failed to add product.");
        }
    }

    /**
     * Validates, builds Product with readForm(), calls productDAO.update() for selected row.
     */
    public void handleUpdate() {
        if (selectedProductId == -1) {
            UIComponents.showError(this, "Please select a product from the table first.");
            return;
        }
        if (!validateInput()) {
            return;
        }
        Product product = readForm();
        product.setId(selectedProductId);

        if (productDAO.update(product)) {
            UIComponents.showSuccess(this, "Product updated successfully!");
            loadProducts();
            clearForm();
        } else {
            UIComponents.showError(this, "Failed to update product.");
        }
    }

    /**
     * Asks confirmation with UIComponents.confirm() and calls productDAO.delete(selectedProductId).
     */
    public void handleDelete() {
        if (selectedProductId == -1) {
            UIComponents.showError(this, "Please select a product from the table first.");
            return;
        }
        if (productDAO.isUsedInOrders(selectedProductId)) {
            UIComponents.showError(this, "Cannot delete this product because it is used in order_items.");
            return;
        }
        if (!UIComponents.confirm(this, "Are you sure you want to delete this product?")) {
            return;
        }

        if (productDAO.delete(selectedProductId)) {
            UIComponents.showSuccess(this, "Product deleted successfully!");
            loadProducts();
            clearForm();
        } else {
            UIComponents.showError(this, "Cannot delete this product because it is used in orders or no longer exists.");
        }
    }

    /**
     * Calls productDAO.search(txtSearch.getText()) and updates the table; empty keyword shows all.
     */
    public void handleSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }
        List<Product> products = productDAO.search(keyword);
        fillTable(products);
    }

    /**
     * Validates all form fields according to business rules and shows first error via UIComponents.showError().
     */
    public boolean validateInput() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            UIComponents.showError(this, "Product name cannot be empty.");
            txtName.requestFocus();
            return false;
        }

        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException e) {
            UIComponents.showError(this, "Price must be a valid number greater than 0.");
            txtPrice.requestFocus();
            return false;
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0) {
            UIComponents.showError(this, "Price must be greater than 0.");
            txtPrice.requestFocus();
            return false;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException e) {
            UIComponents.showError(this, "Quantity must be a whole number (0 or more).");
            txtQuantity.requestFocus();
            return false;
        }
        if (quantity < 0) {
            UIComponents.showError(this, "Quantity must be 0 or more.");
            txtQuantity.requestFocus();
            return false;
        }

        int reorderLevel;
        try {
            reorderLevel = Integer.parseInt(txtReorderLevel.getText().trim());
        } catch (NumberFormatException e) {
            UIComponents.showError(this, "Reorder level must be a whole number (0 or more).");
            txtReorderLevel.requestFocus();
            return false;
        }
        if (reorderLevel < 0) {
            UIComponents.showError(this, "Reorder level must be 0 or more.");
            txtReorderLevel.requestFocus();
            return false;
        }

        Category selectedCategory = (Category) cmbCategory.getSelectedItem();
        if (selectedCategory == null || selectedCategory.getId() <= 0) {
            UIComponents.showError(this, "Please select a valid category.");
            cmbCategory.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Builds a Product object from the current form fields.
     */
    public Product readForm() {
        String name = txtName.getText().trim();
        double price = Double.parseDouble(txtPrice.getText().trim());
        int quantity = Integer.parseInt(txtQuantity.getText().trim());
        int reorderLevel = Integer.parseInt(txtReorderLevel.getText().trim());
        Category selectedCategory = (Category) cmbCategory.getSelectedItem();
        int categoryId = selectedCategory != null ? selectedCategory.getId() : 0;

        Product product = new Product(
                selectedProductId > 0 ? selectedProductId : 0,
                name,
                price,
                quantity,
                reorderLevel,
                categoryId
        );
        if (selectedCategory != null) {
            product.setCategoryName(selectedCategory.getName());
        }
        return product;
    }

    /**
     * Populates form fields and stores selectedProductId when a table row is clicked.
     */
    public void onRowSelected() {
        int selectedRow = tblProducts.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }

        selectedProductId = Integer.parseInt(tblProducts.getValueAt(selectedRow, 0).toString());
        Product product = productDAO.getById(selectedProductId);
        if (product == null) {
            return;
        }

        txtName.setText(product.getName());
        txtPrice.setText(String.valueOf(product.getPrice()));
        txtQuantity.setText(String.valueOf(product.getQuantity()));
        txtReorderLevel.setText(String.valueOf(product.getReorderLevel()));
        selectCategoryById(product.getCategoryId());
    }

    private void selectCategoryById(int categoryId) {
        for (int i = 0; i < cmbCategory.getItemCount(); i++) {
            Category item = cmbCategory.getItemAt(i);
            if (item != null && item.getId() == categoryId) {
                cmbCategory.setSelectedIndex(i);
                return;
            }
        }
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
    }

    /**
     * Empties all form fields and resets selectedProductId to -1.
     */
    public void clearForm() {
        txtName.setText("");
        txtPrice.setText("");
        txtQuantity.setText("");
        txtReorderLevel.setText("");
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
        selectedProductId = -1;
        tblProducts.clearSelection();
    }

    /**
     * Fills cmbCategory with categories from categoryDAO.getAll().
     */
    public void loadCategories() {
        cmbCategory.removeAllItems();
        cmbCategory.addItem(new Category(-1, "-- Select Category --", ""));

        List<Category> categories = categoryDAO.getAll();
        for (Category category : categories) {
            cmbCategory.addItem(category);
        }
    }

    /**
     * Applies role permissions: Admin has full CRUD; Staff can only view and search.
     */
    public void applyPermissions() {
        boolean isAdmin = Session.isAdmin();

        btnAdd.setVisible(isAdmin);
        btnUpdate.setVisible(isAdmin);
        btnDelete.setVisible(isAdmin);

        txtName.setEditable(isAdmin);
        txtPrice.setEditable(isAdmin);
        txtQuantity.setEditable(isAdmin);
        txtReorderLevel.setEditable(isAdmin);
        cmbCategory.setEnabled(isAdmin);

        if (isAdmin) {
            lblPermissionBadge.setText("Role: Admin (Full Access)");
            lblPermissionBadge.setBackground(new Color(220, 252, 231));
            lblPermissionBadge.setForeground(new Color(22, 101, 52));
        } else {
            lblPermissionBadge.setText("Role: Staff (View & Search Only)");
            lblPermissionBadge.setBackground(new Color(254, 243, 199));
            lblPermissionBadge.setForeground(new Color(146, 64, 14));
        }

        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        if (Session.getCurrentUser() == null) {
            Session.login(new User(1, "admin", "", User.ROLE_ADMIN));
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Products Management");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new ProductFrame());
            frame.setSize(960, 720);
            frame.setMinimumSize(new Dimension(820, 620));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

class ProductCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        if (column == 0 || column == 2 || column == 3 || column == 4) {
            setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (!isSelected) {
            int qty = Integer.parseInt(table.getValueAt(row, 3).toString());
            int reorder = Integer.parseInt(table.getValueAt(row, 4).toString());
            if (qty <= reorder) {
                c.setBackground(new Color(254, 242, 242));
            } else if (row % 2 == 1) {
                c.setBackground(new Color(248, 250, 252));
            } else {
                c.setBackground(Color.WHITE);
            }
        }
        return c;
    }
}
