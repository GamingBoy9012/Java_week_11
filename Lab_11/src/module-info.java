module Lab_10 {
	requires javafx.controls;
	requires java.sql;
	requires jdk.jdi;
	requires java.desktop;
	
	opens application to javafx.graphics, javafx.fxml;
}
