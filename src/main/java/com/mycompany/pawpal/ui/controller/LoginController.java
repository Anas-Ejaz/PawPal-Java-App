package com.mycompany.pawpal.ui.controller;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.components.Ui;
import com.mycompany.pawpal.util.Navigator;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

public class LoginController {
    @FXML private StackPane root, art, logoTile;
    @FXML private ToggleGroup roleGroup;
    @FXML private ToggleButton adminBtn, doctorBtn, ownerBtn;
    @FXML private TextField emailField;
    @FXML private PasswordField passField;
    @FXML private Label errorLabel, hintLabel;

    @FXML
    private void initialize() {
        logoTile.getChildren().add(Ui.paw(20, "#FFFFFF"));
        art.getChildren().add(Ui.authArt(Species.DOG, "Every wag, scheduled.", "Your pets' care, all in one cozy place."));
        roleGroup.selectedToggleProperty().addListener((o, old, nw) -> {
            if (nw == null) { old.setSelected(true); return; }
            fillDemo();
        });
        ownerBtn.setSelected(true);
        root.widthProperty().addListener((o, a, w) -> {
            boolean show = w.doubleValue() >= 860;
            art.setVisible(show);
            art.setManaged(show);
        });
    }

    private Role role() {
        Toggle t = roleGroup.getSelectedToggle();
        return t == adminBtn ? Role.ADMIN : t == doctorBtn ? Role.DOCTOR : Role.OWNER;
    }

    private void fillDemo() {
        String email = switch (role()) {
            case ADMIN -> "admin@pawpal.local";
            case DOCTOR -> "doctor@pawpal.local";
            case OWNER -> "owner@pawpal.local";
        };
        emailField.setText(email);
        passField.setText("demo123");
        errorLabel.setText("");
        hintLabel.setText("Demo login filled in for you (password: demo123).");
    }

    @FXML
    private void onLogin() {
        if (!Validators.notBlank(emailField.getText()) || !Validators.notBlank(passField.getText())) {
            errorLabel.setText("Please enter your email and password.");
            return;
        }
        SampleData.User u = SampleData.authenticate(emailField.getText(), passField.getText(), role());
        if (u == null) {
            errorLabel.setText("Wrong email, password or role.");
            return;
        }
        Session.login(u.role, u.email, u.name, u.subtitle);
        Navigator.show("shell");
    }

    @FXML private void onSignup() { Navigator.show("signup"); }
    @FXML private void onBack() { Navigator.show("landing"); }
}
