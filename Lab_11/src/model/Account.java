package model;

import java.math.BigDecimal;

public class Account {
	private int accountId;
	private String accountNumber, customerName;
	private BigDecimal balance;
	public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
		super();
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.customerName = customerName;
		this.balance = balance;
	}
	public int getAccountId() {
		return accountId;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public String getCustomerName() {
		return customerName;
	}
	public BigDecimal getBalance() {
		return balance;
	}

	
}
