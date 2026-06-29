package bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import bank.config.DBConnection;
import bank.model.Admin;
import bank.model.Customer;
import bank.model.CustomerStatus;

/**
 * Concrete JDBC implementation of AdminDAO.
 */
public class AdminDAOImpl implements AdminDAO {

    @Override
    public Admin getAdminByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM ADMINS WHERE username = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setAdminId(rs.getLong("admin_id"));
                    admin.setUsername(rs.getString("username"));
                    admin.setPasswordHash(rs.getString("password_hash"));
                    admin.setEmail(rs.getString("email"));
                    
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        admin.setCreatedAt(ts.toLocalDateTime());
                    }
                    return admin;
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertAdmin(Admin admin) throws SQLException {
        Connection conn = DBConnection.getConnection();
        
        // Fetch next sequence
        String sqlSeq = "SELECT admin_seq.NEXTVAL FROM DUAL";
        long nextId;
        try (PreparedStatement psSeq = conn.prepareStatement(sqlSeq);
             ResultSet rs = psSeq.executeQuery()) {
            if (rs.next()) {
                nextId = rs.getLong(1);
                admin.setAdminId(nextId);
            } else {
                throw new SQLException("Failed to retrieve next sequence ID for admin.");
            }
        }

        String sql = "INSERT INTO ADMINS (admin_id, username, password_hash, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, admin.getAdminId());
            ps.setString(2, admin.getUsername());
            ps.setString(3, admin.getPasswordHash());
            ps.setString(4, admin.getEmail());
            
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int getTotalCustomersCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CUSTOMERS WHERE status = 'ACTIVE'";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public double getTotalDepositsAmount() throws SQLException {
        // Balance sum in accounts of active customers
        String sql = "SELECT SUM(a.balance) FROM ACCOUNTS a " +
                     "JOIN CUSTOMERS c ON a.customer_id = c.customer_id " +
                     "WHERE c.status = 'ACTIVE'";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    @Override
    public double getTotalWithdrawalsAmount() throws SQLException {
        // Sum of all withdrawals
        String sql = "SELECT SUM(amount) FROM TRANSACTIONS WHERE transaction_type = 'WITHDRAWAL'";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    @Override
    public List<Customer> getTopCustomers(int limit) throws SQLException {
        List<Customer> list = new ArrayList<>();
        // Get customers with highest balances
        String sql = "SELECT * FROM (" +
                     "  SELECT c.* FROM CUSTOMERS c " +
                     "  JOIN ACCOUNTS a ON c.customer_id = a.customer_id " +
                     "  WHERE c.status = 'ACTIVE' " +
                     "  ORDER BY a.balance DESC" +
                     ") WHERE ROWNUM <= ?";
                     
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
                    list.add(c);
                }
            }
        }
        return list;
    }

    @Override
    public boolean insertAuditLog(String action, String performedBy, String details) throws SQLException {
        String sql = "INSERT INTO AUDIT_LOG (log_id, action, performed_by, details) VALUES (audit_seq.NEXTVAL, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setString(2, performedBy);
            ps.setString(3, details);
            
            return ps.executeUpdate() > 0;
        }
    }
}
