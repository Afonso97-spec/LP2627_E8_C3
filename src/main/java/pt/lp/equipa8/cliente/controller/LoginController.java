package pt.lp.equipa8.cliente.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import pt.lp.equipa8.cliente.dto.CriarUtilizadorRequest;
import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.UtilizadorService;

public class LoginController {

    @FXML
    private VBox painel;

    @FXML
    private TextField nome;

    @FXML
    private TextField login;

    @FXML
    private PasswordField senha;

    @FXML
    private Button entrar;

    @FXML
    private CheckBox criar;

    @FXML
    private Label aviso;

    @FXML
    private Label instrucao;

    /**
     * Abre a janela de autenticação.
     * @param janela janela principal
     * @param mensagem mensagem apresentada
     */
    public static void abrir(
            Stage janela,
            String mensagem) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    LoginController.class.getResource("/login.fxml")
            );

            Scene cena = new Scene(loader.load());

            LoginController controller =
                    loader.getController();

            controller.aviso.setText(mensagem);

            janela.setTitle("Perdidos e Achados - Equipa 8");

            janela.setMaximized(false);

            janela.setMinWidth(420);

            janela.setMinHeight(490);

            janela.setScene(cena);

            janela.sizeToScene();

            janela.centerOnScreen();

            janela.show();

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Erro ao abrir login.fxml",
                    e
            );
        }
    }

    /**
     * Inicializa os campos do login.
     */
    @FXML
    private void initialize() {

        nome.visibleProperty().bind(
                criar.selectedProperty()
        );

        nome.managedProperty().bind(
                nome.visibleProperty()
        );
    }

    /**
     * Alterna entre login e criação de conta.
     */
    @FXML
    private void alternar() {

        boolean novo = criar.isSelected();

        entrar.setText(
                novo ? "Criar conta e entrar" : "Entrar"
        );

        login.setPromptText(
                novo ? "Email" : "Email ou código de funcionário"
        );

        instrucao.setText(

                novo
                ? "Nome, email e palavra-passe com pelo menos "
                        + "12 caracteres e até 72 bytes."

                : "Email de utilizador ou código de funcionário"
        );

        aviso.setText("");

        senha.clear();
    }

    /**
     * Autentica o utilizador ou administrador.
     */
    @FXML
    private void autenticar() {

        Stage janela =
                (Stage) painel.getScene().getWindow();

        String id = login.getText().strip();

        String pass = senha.getText();

        String pessoa = nome.getText().strip();

        boolean novo = criar.isSelected();

        if (id.isEmpty() || pass.isBlank()) {

            aviso.setText(
                    "Preenche a identificação e a palavra-passe."
            );

            return;
        }

        senha.clear();

        Pedido.executar(

                painel,

                aviso,

                () -> {

                    if (novo) {

                        UtilizadorService service =
                                new UtilizadorService();

                        service.criarUtilizador(

                                new CriarUtilizadorRequest(
                                        pessoa,
                                        id,
                                        pass
                                )
                        );
                    }

                    try {

                        return ApiService.entrar(id, pass);

                    } catch (RuntimeException e) {

                        if (novo) {

                            throw new IllegalStateException(
                                    "Conta criada. Desmarca a opção "
                                    + "de criação e inicia sessão.",
                                    e
                            );
                        }

                        throw e;
                    }
                },

                conta -> {

                    try {

                        Scene cena = new Scene(

                                FXMLLoader.load(
                                        getClass().getResource(
                                                "/menu.fxml"
                                        )
                                )
                        );

                        janela.setScene(cena);

                        janela.setMinWidth(1000);

                        janela.setMinHeight(650);

                        janela.sizeToScene();

                        janela.centerOnScreen();

                    } catch (IOException e) {

                        aviso.setText(
                                "Erro ao abrir o menu."
                        );

                        e.printStackTrace();
                    }
                }
        );
    }
}