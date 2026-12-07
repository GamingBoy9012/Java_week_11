
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import model.BankTransaction;

public class TransactionDao {

	public void processTransaction(int accountId, String type, BigDecimal amount) throws SQLException {

		String selectSql = "SELECT balance FROM accounts WHERE account_id=? FOR UPDATE";
		String updateSql = "UPDATE accounts SET balance=? WHERE account_id=?";
		String insertSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";

		try (Connection c = DatabaseConnection.getConnection()) {
			c.setAutoCommit(false);

			try {
				BigDecimal currentBalance;

				// Lock the account while updating its balance
				try (PreparedStatement p = c.prepareStatement(selectSql)) {
					p.setInt(1, accountId);

					try (ResultSet r = p.executeQuery()) {
						if (!r.next()) {
							throw new SQLException("Account not found.");
						}

						currentBalance = r.getBigDecimal("balance");
					}
				}

				BigDecimal newBalance;

				if (type.equals("DEPOSIT")) {
					newBalance = currentBalance.add(amount);
				} else {
					if (currentBalance.compareTo(amount) < 0) {
						throw new SQLException("Insufficient balance.");
					}

					newBalance = currentBalance.subtract(amount);
				}

				try (PreparedStatement p = c.prepareStatement(updateSql)) {
					p.setBigDecimal(1, newBalance);
					p.setInt(2, accountId);
					p.executeUpdate();
				}

				try (PreparedStatement p = c.prepareStatement(insertSql)) {
					p.setInt(1, accountId);
					p.setString(2, type);
					p.setBigDecimal(3, amount);
					p.setBigDecimal(4, newBalance);
					p.executeUpdate();
				}

				c.commit();

			} catch (Exception e) {
				// Undo changes if the transaction fails
				c.rollback();
				throw e;
			}
		}
	}

	public List<BankTransaction> findByAccountId(int accountId) throws Exception {

		List<BankTransaction> transactions = new ArrayList<>();

		String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC";

		try (Connection con = DatabaseConnection.getConnection(); PreparedStatement p = con.prepareStatement(sql)) {

			p.setInt(1, accountId);
			ResultSet r = p.executeQuery();

			while (r.next()) {
				transactions.add(new BankTransaction(r.getInt("transaction_id"), r.getTimestamp("transaction_time"),
						r.getString("transaction_type"), r.getBigDecimal("amount"), r.getBigDecimal("balance_after")));
			}
		}

		return transactions;
	}
}
