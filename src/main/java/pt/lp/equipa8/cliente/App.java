package pt.lp.equipa8.cliente;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principal da aplicação JavaFX.
 */
public class App extends Application {

    /**
     * Inicia a aplicação e apresenta o menu principal.
     *
     * @param janela janela principal da aplicação
     */
    @Override
    public void start(Stage janela) throws IOException {

        Scene cena = new Scene(

                FXMLLoader.load(
                        App.class.getResource("/menu.fxml")
                )

        );

        janela.setTitle("Perdidos e Achados - Equipa 8");

        janela.setScene(cena);

        janela.setMinWidth(1050);

        janela.setMinHeight(620);

        janela.show();

    }

    /**
     * Executa a aplicação JavaFX.
     *
     * @param args argumentos da aplicação
     */
    public static void main(String[] args) {

        launch(args);

    }

}