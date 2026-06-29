package bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import bank.config.DBConnection;
import bank.model.Account;
import bank.model.AccountStatus;

/**
 * Concrete JDBC implementation of AccountDAO.
 */
public class AccountDAOImpl implements AccountDAO {

    @Override
    public boolean createAccount(Account account) throws SQLException {
        Connection conn = DBConnection.getConnection();
        
        // 1. Fetch next sequence value first to populate the Account object
        String sqlSeq = "SELECT account_seq.NEXTVAL FROM DUAL";
        long nextId;
        try (PreparedStatement psSeq = conn.prepareStatement(sqlSeq);
             ResultSet rs = psSeq.executeQuery()) {
            if (rs.next()) {
                nextId = rs.getLong(1);
                account.setAccountNumber(nextId);
            } else {
                throw new SQLException("Failed to retrieve next sequence ID for account.");
            }
        }

        // 2. Perform insertion
        String sqlInsert = "INSERT INTO ACCOUNTS (account_number, customer_id, balance, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setLong(1, account.getAccountNumber());
            ps.setLong(2, account.getCustomerId());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getStatus().name());
            
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Account getAccountByNumber(long accountNumber) throws SQLException {
        String sql = "SELECT * FROM ACCOUNTS WHERE account_number = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Account getAccountByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT * FROM ACCOUNTS WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAccount(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateBalance(long accountNumber, double balance) throws SQLException {
        String sql = "UPDATE ACCOUNTS SET balance = ? WHERE account_number = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setLong(2, accountNumber);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatus(long accountNumber, AccountStatus status) throws SQLException {
        String sql = "UPDATE ACCOUNTS SET status = ? WHERE account_number = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, accountNumber);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Account> getAllAccounts() throws SQLException {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM ACCOUNTS ORDER BY account_number ASC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToAccount(rs));
            }
        }
        return list;
    }

    private Account mapRowToAccount(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setAccountNumber(rs.getLong("account_number"));
        a.setCustomerId(rs.getLong("customer_id"));
        a.setBalance(rs.getDouble("balance"));
        a.setStatus(AccountStatus.valueOf(rs.getString("status")));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            a.setCreatedAt(ts.toLocalDateTime());
        }
        return a;
    }
}
