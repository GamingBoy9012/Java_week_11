
package controller;

import application.MainApp;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import service.AtmService;
import model.Account;

public class LoginController {

	public LoginController(MainApp app, AtmService service) {

		TextField accountNumber = new TextField();
		accountNumber.setPromptText("Account Number");

		PasswordField pin = new PasswordField();
		pin.setPromptText("PIN");

		Button login = new Button("Login");
		Label message = new Label();

		login.setOnAction(e -> {

			// Run login in the background
			Task<Account> task = new Task<>() {
				protected Account call() throws Exception {
					return service.login(accountNumber.getText(), pin.getText());
				}
			};

			login.setDisable(true);

			task.setOnSucceeded(event -> {
				login.setDisable(false);

				if (task.getValue() != null) {
					app.showDashboard(task.getValue());
				} else {
					message.setText("Invalid account number or PIN");
				}
			});

			task.setOnFailed(event -> {
				login.setDisable(false);
				message.setText("Login failed");
			});

			new Thread(task).start();
		});

		VBox root = new VBox(10, new Label("ATM Banking Simulator"), accountNumber, pin, login, message);

		app.getStage().setScene(new Scene(root, 350, 250));
	}
}
