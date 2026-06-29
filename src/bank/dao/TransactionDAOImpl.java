package bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import bank.config.DBConnection;
import bank.model.Transaction;
import bank.model.TransactionType;

/**
 * Concrete JDBC implementation of TransactionDAO.
 */
public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public boolean insertTransaction(Transaction transaction) throws SQLException {
        Connection conn = DBConnection.getConnection();

        // 1. Fetch next sequence ID for the transaction record
        String sqlSeq = "SELECT transaction_seq.NEXTVAL FROM DUAL";
        long nextId;
        try (PreparedStatement psSeq = conn.prepareStatement(sqlSeq);
             ResultSet rs = psSeq.executeQuery()) {
            if (rs.next()) {
                nextId = rs.getLong(1);
                transaction.setTransactionId(nextId);
            } else {
                throw new SQLException("Failed to retrieve next sequence ID for transaction.");
            }
        }

        // 2. Perform insertion
        String sqlInsert = "INSERT INTO TRANSACTIONS (transaction_id, account_number, transaction_type, " +
                           "amount, reference_account, description) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setLong(1, transaction.getTransactionId());
            ps.setLong(2, transaction.getAccountNumber());
            ps.setString(3, transaction.getTransactionType().name());
            ps.setDouble(4, transaction.getAmount());
            
            if (transaction.getReferenceAccount() != null) {
                ps.setLong(5, transaction.getReferenceAccount());
            } else {
                ps.setNull(5, Types.NUMERIC);
            }
            
            ps.setString(6, transaction.getDescription());
            
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Transaction> getTransactionsByAccountNumber(long accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACTIONS WHERE account_number = ? ORDER BY transaction_date DESC, transaction_id DESC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Transaction> getMiniStatement(long accountNumber, int limit) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        // Oracle-specific pagination query using ROWNUM
        String sql = "SELECT * FROM (" +
                     "  SELECT * FROM TRANSACTIONS WHERE account_number = ? " +
                     "  ORDER BY transaction_date DESC, transaction_id DESC" +
                     ") WHERE ROWNUM <= ?";
                     
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACTIONS ORDER BY transaction_date DESC, transaction_id DESC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToTransaction(rs));
            }
        }
        return list;
    }

    @Override
    public List<Transaction> getMonthlyTransactions(int month, int year) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        // Extract month and year in Oracle SQL
        String sql = "SELECT * FROM TRANSACTIONS " +
                     "WHERE EXTRACT(MONTH FROM transaction_date) = ? " +
                     "AND EXTRACT(YEAR FROM transaction_date) = ? " +
                     "ORDER BY transaction_date DESC, transaction_id DESC";
                     
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToTransaction(rs));
                }
            }
        }
        return list;
    }

    private Transaction mapRowToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getLong("transaction_id"));
        t.setAccountNumber(rs.getLong("account_number"));
        t.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type")));
        t.setAmount(rs.getDouble("amount"));
        
        long refAcc = rs.getLong("reference_account");
        if (!rs.wasNull()) {
            t.setReferenceAccount(refAcc);
        } else {
            t.setReferenceAccount(null);
        }
        
        t.setDescription(rs.getString("description"));
        
        Timestamp ts = rs.getTimestamp("transaction_date");
        if (ts != null) {
            t.setTransactionDate(ts.toLocalDateTime());
        }
        return t;
    }
}
