
package application;

import controller.LoginController;
import controller.DashboardController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Account;
import service.AtmService;

public class MainApp extends Application {

	private Stage stage;
	private AtmService service = new AtmService();

	@Override
	public void start(Stage stage) {
		this.stage = stage;
		showLogin();
		stage.setTitle("ATM Banking Simulator");
		stage.show();
	}

	public void showLogin() {
		new LoginController(this, service);
	}

	public void showDashboard(Account account) {
		new DashboardController(this, service, account);
	}

	public Stage getStage() {
		return stage;
	}

	public static void main(String[] args) {
		launch(args);
	}
}
