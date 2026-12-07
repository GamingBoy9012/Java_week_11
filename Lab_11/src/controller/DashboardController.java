
package controller;

import application.MainApp;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.beans.property.ReadOnlyStringWrapper;
import model.Account;
import model.BankTransaction;
import service.AtmService;
import java.math.BigDecimal;
import java.util.List;

public class DashboardController {

	public DashboardController(MainApp app, AtmService service, Account account) {

		Label name = new Label("Welcome " + account.getCustomerName());
		Label balance = new Label("Balance: $" + account.getBalance());
		Label message = new Label();

		TextField amount = new TextField();
		amount.setPromptText("Amount");

		Button deposit = new Button("Deposit");
		Button withdraw = new Button("Withdraw");
		Button refresh = new Button("Refresh Balance");
		Button historyButton = new Button("Transaction History");
		Button logout = new Button("Logout");

		TableView<BankTransaction> history = new TableView<>();

		TableColumn<BankTransaction, String> id = new TableColumn<>("ID");
		id.setCellValueFactory(data -> new ReadOnlyStringWrapper(String.valueOf(data.getValue().getTransactionId())));

		TableColumn<BankTransaction, String> date = new TableColumn<>("Date");
		date.setCellValueFactory(
				data -> new ReadOnlyStringWrapper(String.valueOf(data.getValue().getTransactionTime())));

		TableColumn<BankTransaction, String> type = new TableColumn<>("Type");
		type.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getTrasactionType()));

		TableColumn<BankTransaction, String> value = new TableColumn<>("Amount");
		value.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getAmount().toString()));

		TableColumn<BankTransaction, String> after = new TableColumn<>("Balance");
		after.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getBalanceAfter().toString()));

		history.getColumns().addAll(id, date, type, value, after);

		deposit.setOnAction(
				e -> transaction(service, account, amount, balance, message, deposit, withdraw, "DEPOSIT", history));

		withdraw.setOnAction(
				e -> transaction(service, account, amount, balance, message, deposit, withdraw, "WITHDRAW", history));

		refresh.setOnAction(e -> {
			Task<Account> task = new Task<>() {
				protected Account call() throws Exception {
					return service.getAccount(account.getAccountId());
				}
			};

			refresh.setDisable(true);

			task.setOnSucceeded(event -> {
				balance.setText("Balance: $" + task.getValue().getBalance());
				message.setText("Balance refreshed");
				refresh.setDisable(false);
			});

			task.setOnFailed(event -> {
				message.setText("Refresh failed");
				refresh.setDisable(false);
			});

			new Thread(task).start();
		});

		historyButton.setOnAction(e -> {
			Task<List<BankTransaction>> task = new Task<>() {
				protected List<BankTransaction> call() throws Exception {
					return service.getHistory(account.getAccountId());
				}
			};

			message.setText("Loading history...");
			historyButton.setDisable(true);

			task.setOnSucceeded(event -> {
				history.getItems().setAll(task.getValue());
				message.setText("History loaded");
				historyButton.setDisable(false);
			});

			task.setOnFailed(event -> {
				message.setText("History loading failed");
				historyButton.setDisable(false);
			});

			new Thread(task).start();
		});

		logout.setOnAction(e -> app.showLogin());

		VBox root = new VBox(10, name, balance, amount, deposit, withdraw, refresh, historyButton, history, message,
				logout);

		app.getStage().setScene(new Scene(root, 800, 600));
	}

	private void transaction(AtmService service, Account account, TextField amount, Label balance, Label message,
			Button deposit, Button withdraw, String type, TableView<BankTransaction> history) {

		try {
			BigDecimal value = new BigDecimal(amount.getText());

			if (value.compareTo(BigDecimal.ZERO) <= 0 || value.scale() > 2) {
				message.setText("Invalid amount");
				return;
			}

			// Prevent multiple transactions at once
			deposit.setDisable(true);
			withdraw.setDisable(true);

			// Run the transaction in the background
			Task<Account> task = new Task<>() {
				protected Account call() throws Exception {
					if (type.equals("DEPOSIT")) {
						service.deposit(account.getAccountId(), value);
					} else {
						service.withdraw(account.getAccountId(), value);
					}

					return service.getAccount(account.getAccountId());
				}
			};

			task.setOnSucceeded(e -> {
				balance.setText("Balance: $" + task.getValue().getBalance());
				message.setText("Transaction successful");
				amount.clear();

				deposit.setDisable(false);
				withdraw.setDisable(false);

				Task<List<BankTransaction>> historyTask = new Task<>() {
					protected List<BankTransaction> call() throws Exception {
						return service.getHistory(account.getAccountId());
					}
				};

				historyTask.setOnSucceeded(event -> history.getItems().setAll(historyTask.getValue()));

				new Thread(historyTask).start();
			});

			task.setOnFailed(e -> {
				message.setText("Transaction failed");
				deposit.setDisable(false);
				withdraw.setDisable(false);
			});

			new Thread(task).start();

		} catch (NumberFormatException e) {
			message.setText("Enter a valid amount");
		}
	}
}
