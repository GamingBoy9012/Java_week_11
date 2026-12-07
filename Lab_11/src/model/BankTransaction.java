
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class BankTransaction {

    private int transactionId;
    private Timestamp transactionTime;
    private String trasactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;

    public BankTransaction(int transactionId, Timestamp transactionTime,
                           String trasactionType, BigDecimal amount,
                           BigDecimal balanceAfter) {
        this.transactionId = transactionId;
        this.transactionTime = transactionTime;
        this.trasactionType = trasactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getTrasactionType() {
        return trasactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public Timestamp getTransactionTime() {
        return transactionTime;
    }
}
