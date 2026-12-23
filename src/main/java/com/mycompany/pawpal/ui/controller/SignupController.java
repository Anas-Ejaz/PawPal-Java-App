package com.mycompany.pawpal.ui.controller;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.components.Toast;
import com.mycompany.pawpal.ui.components.Ui;
import com.mycompany.pawpal.util.Navigator;
import com.mycompany.pawpal.util.Validators;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SignupController {
    @FXML private StackPane root, art, logoTile;
    @FXML private ToggleGroup roleGroup;
    @FXML private ToggleButton ownerBtn, doctorBtn;
    @FXML private TextField nameField, emailField, specialtyField;
    @FXML private PasswordField passField, confirmField;
    @FXML private VBox specialtyBox;
    @FXML private CheckBox termsBox;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        logoTile.getChildren().add(Ui.paw(20, "#FFFFFF"));
        art.getChildren().add(Ui.authArt(Species.CAT, "Join the PawPal family.", "Book, track and care. Together."));
        roleGroup.selectedToggleProperty().addListener((o, old, nw) -> {
            if (nw == null) { old.setSelected(true); return; }
            boolean doc = nw == doctorBtn;
            specialtyBox.setVisible(doc);
            specialtyBox.setManaged(doc);
        });
        ownerBtn.setSelected(true);
        root.widthProperty().addListener((o, a, w) -> {
            boolean show = w.doubleValue() >= 860;
            art.setVisible(show);
            art.setManaged(show);
        });
    }

    @FXML
    private void onCreate() {
        boolean doctor = roleGroup.getSelectedToggle() == doctorBtn;
        if (!Validators.notBlank(nameField.getText())) { err("Please enter your full name."); return; }
        if (!Validators.email(emailField.getText())) { err("Please enter a valid email address."); return; }
        if (doctor && !Validators.notBlank(specialtyField.getText())) { err("Please enter your specialty."); return; }
        if (!Validators.password(passField.getText())) { err("Password must be at least 6 characters."); return; }
        if (!passField.getText().equals(confirmField.getText())) { err("Passwords do not match."); return; }
        if (!termsBox.isSelected()) { err("Please accept the terms to continue."); return; }

        String e = SampleData.register(doctor ? Role.DOCTOR : Role.OWNER, nameField.getText(), emailField.getText(),
                passField.getText(), doctor ? specialtyField.getText() : "");
        if (e != null) { err(e); return; }
        Navigator.show("login");
        Toast.show("Account created. You can log in now.");
    }

    private void err(String m) { errorLabel.setText(m); }

    @FXML private void onLogin() { Navigator.show("login"); }
    @FXML private void onBack() { Navigator.show("landing"); }
}
