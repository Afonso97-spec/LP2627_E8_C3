package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.net.URL;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * Controla o menu principal e a navegação
 * entre os diferentes ecrãs da aplicação.
 */
public class MainController {

    @FXML
    private BorderPane raiz;

    @FXML
    private Button registos;

    private Button ativo;

    /**
     * Inicializa o menu principal e apresenta
     * a página dos registos.
     */
    @FXML
    private void initialize() {

        abrir(registos);

    }

    /**
     * Identifica o botão selecionado pelo utilizador.
     *
     * @param evento ação realizada pelo utilizador
     */
    @FXML
    private void navegar(ActionEvent evento) {

        abrir((Button) evento.getSource());

    }

    /**
     * Carrega o ficheiro FXML correspondente
     * ao botão selecionado.
     *
     * @param botao botão selecionado
     */
    private void abrir(Button botao) {

        String caminho = "/" + botao.getUserData();

        URL recurso = getClass().getResource(caminho);

        Parent pagina;

        // Verifica se o ficheiro FXML existe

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

                        "Erro ao abrir "
                        + caminho
                        + ". Consulta a consola do Eclipse."

                );

            }

        }

        // Altera apenas o conteúdo central da aplicação

        raiz.setCenter(pagina);

        // Remove o destaque do botão anterior

        if (ativo != null) {

            ativo.getStyleClass().remove("ativa");

        }

        // Destaca o botão selecionado

        ativo = botao;

        ativo.getStyleClass().add("ativa");

        ativo.requestFocus();

    }

    /**
     * Apresenta uma mensagem quando o ecrã
     * ainda não está disponível.
     *
     * @param nome nome da página
     * @param aviso mensagem apresentada
     * @return painel com a mensagem
     */
    private VBox mensagem(String nome, String aviso) {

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