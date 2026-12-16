package pt.lp.equipa8.cliente;

import javafx.application.Application;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.controller.LoginController;

public class App extends Application {

    /**
     * Inicia a aplicação e apresenta o login.
     * @param janela janela principal
     */
    @Override
    public void start(Stage janela) {

        LoginController.abrir(janela, "");
    }

    /**
     * Executa a aplicação JavaFX.
     * @param args argumentos da aplicação
     */
    public static void main(String[] args) {

        launch(args);
    }
}