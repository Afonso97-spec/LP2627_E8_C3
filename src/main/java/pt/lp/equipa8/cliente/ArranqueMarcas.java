package pt.lp.equipa8.cliente;

import java.io.IOException;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Abre a janela das marcas, para testar esta parte sozinha.
 * Os estilos (registos.css e marcas.css) são indicados no próprio marcas.fxml.
 */
public class ArranqueMarcas {

    /**
     * Inicia a interface gráfica das marcas.
     *
     * @param args
     */
    public static void main(String[] args) {

        Platform.startup(() -> {

            try {

                Stage janela = new Stage();

                FXMLLoader loader = new FXMLLoader(
                        ArranqueMarcas.class.getResource("/marcas.fxml")
                );

                Parent root = loader.load();

                janela.setTitle("Perdidos - Marcas");

                janela.setScene(new Scene(root));

                janela.setMinWidth(820);

                janela.setMinHeight(500);

                janela.show();

            } catch (IOException e) {

                e.printStackTrace();

            }

        });

    }

}