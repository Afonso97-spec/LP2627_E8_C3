package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;

import javafx.event.ActionEvent;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.service.ApiService;

public class MainController {

    @FXML
    private BorderPane raiz;

    @FXML
    private Button registos;

    @FXML
    private Button historico;

    @FXML
    private Button pessoas;

    @FXML
    private Label perfil;

    private Button ativo;

    /**
     * Inicializa o menu de acordo com o perfil autenticado.
     */
    @FXML
    private void initialize() {

        var conta = ApiService.atual().perfil();

        perfil.setText(

                (conta.administrador()
                        ? "Administrador "
                        : "Utilizador ")

                + conta.codigo()
        );

        for (Button botao : List.of(historico, pessoas)) {

            botao.setVisible(conta.administrador());

            botao.setManaged(conta.administrador());
        }

        abrir(registos);
    }

    /**
     * Identifica a opção selecionada no menu.
     * @param evento evento do botão
     */
    @FXML
    private void navegar(ActionEvent evento) {

        abrir((Button) evento.getSource());
    }

    /**
     * Abre a página correspondente ao botão.
     * @param botao botão selecionado
     */
    private void abrir(Button botao) {

        String caminho = "/" + botao.getUserData();

        URL recurso = getClass().getResource(caminho);

        Parent pagina;

        if ((botao == historico || botao == pessoas)

                && !ApiService.atual()
                        .perfil()
                        .administrador()) {

            return;
        }

        if (recurso == null) {

            pagina = mensagem(
                    botao.getText(),
                    "Este ecrã ainda não está disponível. Falta "
                    + caminho
            );

        } else {

            try {

                pagina = FXMLLoader.load(recurso);

            } catch (IOException | RuntimeException erro) {

                erro.printStackTrace();

                pagina = mensagem(

                        botao.getText(),

                        "Erro ao abrir " + caminho
                        + ". Consulta a consola do Eclipse."
                );
            }
        }

        raiz.setCenter(pagina);

        if (ativo != null) {

            ativo.getStyleClass().remove("ativa");
        }

        ativo = botao;

        ativo.getStyleClass().add("ativa");

        ativo.requestFocus();
    }

    /**
     * Termina a sessão e regressa ao login.
     */
    @FXML
    private void sair() {

        ApiService api = ApiService.atual();

        Stage janela =
                (Stage) raiz.getScene().getWindow();

        Pedido.executar(

                raiz,

                perfil,

                () -> {

                    try {

                        api.sair();

                        return "";

                    } catch (RuntimeException e) {

                        return "Sessão local fechada. "
                                + "Sem confirmação do servidor.";
                    }
                },

                aviso -> LoginController.abrir(
                        janela,
                        aviso
                )
        );
    }

    /**
     * Apresenta uma mensagem na área central.
     * @param nome nome da página
     * @param aviso informação apresentada
     * @return painel da mensagem
     */
    private VBox mensagem(
            String nome,
            String aviso) {

        Label titulo = new Label(nome);

        titulo.getStyleClass().add("titulo-menu");

        Label detalhe = new Label(aviso);

        detalhe.setWrapText(true);

        VBox caixa = new VBox(
                12,
                titulo,
                detalhe
        );

        caixa.getStyleClass().add("aviso-menu");

        return caixa;
    }
}