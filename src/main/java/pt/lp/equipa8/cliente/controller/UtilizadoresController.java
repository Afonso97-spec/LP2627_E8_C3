package pt.lp.equipa8.cliente.controller;

import java.util.regex.Pattern;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class UtilizadoresController {

    private static final Pattern FORMATO_EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @FXML
    private TextField nomeField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label aviso;

    @FXML
    private void criarConta() {
        String nome = nomeField.getText().strip();
        String email = emailField.getText().strip();
        String password = passwordField.getText();

        if (nome.isEmpty() || email.isEmpty() || password.isEmpty()) {
            aviso.setText("Preenche o nome, o email e a palavra-passe.");
            return;
        }

        if (!FORMATO_EMAIL.matcher(email).matches()) {
            aviso.setText("Introduz um endereço de email válido.");
            return;
        }

        aviso.setText("Dados válidos. Pronto para enviar à API.");
    }
}