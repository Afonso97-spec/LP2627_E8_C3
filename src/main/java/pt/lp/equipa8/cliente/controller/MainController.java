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
import javafx.scene.control.Tooltip;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import javafx.scene.shape.SVGPath;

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

    @FXML
    private VBox dadosConta;

    @FXML
    private Label emailPerfil;

    @FXML
    private Button novoRegisto;

    @FXML
    private Button encontrados;

    @FXML
    private Button categorias;

    @FXML
    private Button subcategorias;

    @FXML
    private Button marcas;

    @FXML
    private Label classificacao;

    @FXML
    private Label conta;

    private RegistosController lista;

    private Button ativo;

    /**
     * Abre a janela de novo registo.
     */
    @FXML
    private void novo() {

        if (ApiService.atual()
                .perfil()
                .administrador()) {

            return;
        }

        if (ativo != registos) {

            abrir(registos);
        }

        if (lista != null) {

            lista.novo();
        }
    }

    /**
     * Inicializa o menu de acordo com
     * o perfil autenticado.
     */
    @FXML
    private void initialize() {

        var conta = ApiService.atual().perfil();

        boolean admin = conta.administrador();

        // Dados do administrador

        if (admin) {

            perfil.setText(
                    "Administrador " + conta.codigo()
            );

        } else {

            // Dados reais do utilizador

            String nome = conta.nome();

            String email = conta.email();

            if (nome == null || nome.isBlank()) {

                nome = "Utilizador " + conta.codigo();
            }

            perfil.setText(nome);

            perfil.setTooltip(
                    new Tooltip(nome)
            );

            perfil.setStyle(
                    "-fx-text-fill: white;"
                    + "-fx-font-size: 15px;"
                    + "-fx-font-weight: bold;"
            );

            boolean temEmail =
                    email != null && !email.isBlank();

            emailPerfil.setVisible(temEmail);

            emailPerfil.setManaged(temEmail);

            if (temEmail) {

                emailPerfil.setText(email);

                emailPerfil.setTooltip(
                        new Tooltip(email)
                );
            }

            dadosConta.setVisible(true);

            dadosConta.setManaged(true);
        }

        // Opções exclusivas do administrador

        for (var item : List.of(

                historico,
                pessoas,
                classificacao,
                categorias,
                subcategorias,
                marcas,
                this.conta)) {

            item.setVisible(admin);

            item.setManaged(admin);
        }

        // Opções exclusivas do utilizador

        for (var item : List.of(
                novoRegisto,
                encontrados)) {

            item.setVisible(!admin);

            item.setManaged(!admin);
        }

        if (!admin) {

            registos.setText("O meu histórico");

            ((SVGPath) registos.getGraphic())
                    .setContent(

                            ((SVGPath) historico.getGraphic())
                                    .getContent()
                    );
        }

        abrir(registos);
    }

    /**
     * Identifica a opção selecionada no menu.
     */
    @FXML
    private void navegar(ActionEvent evento) {

        abrir((Button) evento.getSource());
    }

    /**
     * Abre a página correspondente ao botão.
     */
    private void abrir(Button botao) {

        String caminho = "/" + botao.getUserData();

        URL recurso = getClass().getResource(caminho);

        Parent pagina;

        if (!botao.isVisible()) {

            return;
        }

        lista = null;

        if ((botao == historico || botao == pessoas)

                && !ApiService.atual()
                        .perfil()
                        .administrador()) {

            return;
        }

        if (recurso == null) {

            pagina = mensagem(

                    botao.getText(),

                    "Este ecrã ainda não está disponível. "
                    + "Falta " + caminho
            );

        } else {

            try {

                FXMLLoader loader =
                        new FXMLLoader(recurso);

                if (botao == registos
                        || botao == encontrados) {

                    var controller =
                            new RegistosController(
                                    botao == encontrados
                            );

                    loader.setControllerFactory(
                            tipo -> controller
                    );

                    pagina = loader.load();

                    lista = controller;

                } else {

                    pagina = loader.load();
                }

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