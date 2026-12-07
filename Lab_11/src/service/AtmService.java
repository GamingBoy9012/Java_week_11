
package service;

import dao.AccountDao;
import dao.TransactionDao;
import model.Account;
import model.BankTransaction;

import java.math.BigDecimal;
import java.util.List;

public class AtmService {

	private AccountDao accountDao = new AccountDao();
	private TransactionDao transactionDao = new TransactionDao();

	public Account login(String number, String pin) throws Exception {
		return accountDao.findByCredentials(number, pin);
	}

	public Account getAccount(int accountId) throws Exception {
		return accountDao.findById(accountId);
	}

	public void deposit(int accountId, BigDecimal amount) throws Exception {
		transactionDao.processTransaction(accountId, "DEPOSIT", amount);
	}

	public void withdraw(int accountId, BigDecimal amount) throws Exception {
		transactionDao.processTransaction(accountId, "WITHDRAW", amount);
	}

	public List<BankTransaction> getHistory(int accountId) throws Exception {
		return transactionDao.findByAccountId(accountId);
	}
}
