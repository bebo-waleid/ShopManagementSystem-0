package com.shop.dao;

import com.shop.model.Product;
import com.shop.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Product CRUD and queries against SQLite.
 */
public class ProductDAO {

    private static final String BASE_QUERY =
            "SELECT p.*, c.name AS category_name "
            + "FROM products p "
            + "LEFT JOIN categories c ON p.category_id = c.id ";

    private Product mapResultSet(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getDouble("price"));
        product.setQuantity(rs.getInt("quantity"));
        product.setReorderLevel(rs.getInt("reorder_level"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setCategoryName(rs.getString("category_name"));
        return product;
    }

    /**
     * Inserts a new row into products. Returns true if one row was inserted.
     */
    public boolean add(Product product) {
        if (product == null) {
            return false;
        }
        String sql = "INSERT INTO products "
                + "(name, price, quantity, reorder_level, category_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setInt(3, product.getQuantity());
            ps.setInt(4, product.getReorderLevel());
            ps.setInt(5, product.getCategoryId());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        product.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates the product row whose id equals product.getId().
     */
    public boolean update(Product product) {
        if (product == null) {
            return false;
        }
        String sql = "UPDATE products SET "
                + "name = ?, price = ?, quantity = ?, "
                + "reorder_level = ?, category_id = ? "
                + "WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setInt(3, product.getQuantity());
            ps.setInt(4, product.getReorderLevel());
            ps.setInt(5, product.getCategoryId());
            ps.setInt(6, product.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a product by id. Refuses if the product is used in order_items.
     * Resets SQLite's autoincrement sequence to the current max id so new inserts
     * reuse trailing freed IDs (or start from 1 when the table is empty).
     */
    public boolean delete(int id) {
        if (isUsedInOrders(id)) {
            return false;
        }

        String deleteSql = "DELETE FROM products WHERE id = ?";
        String resetSeqSql =
                "UPDATE sqlite_sequence "
                + "SET seq = COALESCE((SELECT MAX(id) FROM products), 0) "
                + "WHERE name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(deleteSql)) {

            ps.setInt(1, id);
            boolean deleted = ps.executeUpdate() > 0;
            if (deleted) {
                try (PreparedStatement resetPs = con.prepareStatement(resetSeqSql)) {
                    resetPs.setString(1, "products");
                    resetPs.executeUpdate();
                }
            }
            return deleted;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns one product by id, or null if not found.
     */
    public Product getById(int id) {
        String sql = BASE_QUERY + "WHERE p.id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Returns every row of products ordered by id.
     */
    public List<Product> getAll() {
        List<Product> products = new ArrayList<>();
        String sql = BASE_QUERY + "ORDER BY p.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    /**
     * Returns rows matching the keyword with LIKE '%keyword%'.
     */
    public List<Product> search(String keyword) {
        List<Product> products = new ArrayList<>();
        String safeKeyword = keyword == null ? "" : keyword.trim();
        String sql = BASE_QUERY + "WHERE p.name LIKE ? ORDER BY p.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + safeKeyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    /**
     * Returns all products belonging to the given category id.
     */
    public List<Product> getByCategory(int categoryId) {
        List<Product> products = new ArrayList<>();
        String sql = BASE_QUERY + "WHERE p.category_id = ? ORDER BY p.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    /**
     * Returns true if the product exists in order_items (delete must refuse in that case).
     */
    public boolean isUsedInOrders(int productId) {
        String sql = "SELECT COUNT(*) FROM order_items WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
        return false;
    }
}
