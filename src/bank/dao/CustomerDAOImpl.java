package bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import bank.config.DBConnection;
import bank.exception.DuplicateCustomerException;
import bank.model.Customer;
import bank.model.CustomerStatus;

/**
 * Concrete JDBC implementation of CustomerDAO.
 * Demonstrates: PreparedStatement, ResultSet mapping, Oracle error handling, Polymorphism.
 */
public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public boolean insertCustomer(Customer customer) throws SQLException, DuplicateCustomerException {
        Connection conn = DBConnection.getConnection();
        
        // 1. Fetch next sequence value first to populate the Customer object
        String sqlSeq = "SELECT customer_seq.NEXTVAL FROM DUAL";
        long nextId;
        try (PreparedStatement psSeq = conn.prepareStatement(sqlSeq);
             ResultSet rs = psSeq.executeQuery()) {
            if (rs.next()) {
                nextId = rs.getLong(1);
                customer.setCustomerId(nextId);
            } else {
                throw new SQLException("Failed to retrieve next sequence ID for customer.");
            }
        }

        // 2. Perform the insertion
        String sqlInsert = "INSERT INTO CUSTOMERS (customer_id, first_name, last_name, email, phone, " +
                           "password_hash, security_question, security_answer_hash, status) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setLong(1, customer.getCustomerId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getPasswordHash());
            ps.setString(7, customer.getSecurityQuestion());
            ps.setString(8, customer.getSecurityAnswerHash());
            ps.setString(9, customer.getStatus().name());

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            // ORA-00001: Unique Constraint Violation in Oracle
            if (e.getErrorCode() == 1) {
                if (e.getMessage().contains("EMAIL")) {
                    throw new DuplicateCustomerException("Registration failed: A customer with this Email already exists.");
                } else if (e.getMessage().contains("PHONE")) {
                    throw new DuplicateCustomerException("Registration failed: A customer with this Phone number already exists.");
                } else {
                    throw new DuplicateCustomerException("Registration failed: Unique constraint violation in database.");
                }
            }
            throw e; // Rethrow other database exceptions
        }
    }

    @Override
    public Customer getCustomerById(long customerId) throws SQLException {
        String sql = "SELECT * FROM CUSTOMERS WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Customer getCustomerByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM CUSTOMERS WHERE email = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Customer getCustomerByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM CUSTOMERS WHERE phone = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE CUSTOMERS SET first_name = ?, last_name = ?, email = ?, phone = ?, " +
                     "password_hash = ?, security_question = ?, security_answer_hash = ?, status = ? " +
                     "WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getPasswordHash());
            ps.setString(6, customer.getSecurityQuestion());
            ps.setString(7, customer.getSecurityAnswerHash());
            ps.setString(8, customer.getStatus().name());
            ps.setLong(9, customer.getCustomerId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteCustomer(long customerId) throws SQLException {
        // Soft delete: update status to DELETED
        String sql = "UPDATE CUSTOMERS SET status = 'DELETED' WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM CUSTOMERS ORDER BY customer_id ASC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToCustomer(rs));
            }
        }
        return list;
    }

    @Override
    public List<Customer> searchCustomers(String keyword) throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM CUSTOMERS WHERE LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? " +
                     "OR email LIKE ? OR phone LIKE ? ORDER BY customer_id ASC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String wildcard = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, wildcard);
            ps.setString(2, wildcard);
            ps.setString(3, wildcard);
            ps.setString(4, wildcard);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToCustomer(rs));
                }
            }
        }
        return list;
    }

    // Helper method to map query rows to Customer POJO
    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getLong("customer_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setSecurityQuestion(rs.getString("security_question"));
        c.setSecurityAnswerHash(rs.getString("security_answer_hash"));
        c.setStatus(CustomerStatus.valueOf(rs.getString("status")));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            c.setCreatedAt(ts.toLocalDateTime());
        }
        return c;
    }
}
