package pt.lp.equipa8.cliente;

import java.io.IOException;
import java.net.URL;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ArranqueRegistos {

    /**
     * Inicia a interface gráfica dos registos.
     *
     * @param args
     */
    public static void main(String[] args) {

        Platform.startup(() -> {

            try {

                Stage janela = new Stage();

                FXMLLoader loader = new FXMLLoader(
                        ArranqueRegistos.class.getResource("/registos.fxml")
                );

                Parent root = loader.load();

                Scene scene = new Scene(root);

                // Carregar o ficheiro CSS

                URL css = ArranqueRegistos.class.getResource("/registos.css");

                if (css != null) {

                    scene.getStylesheets().add(css.toExternalForm());

                    System.out.println("CSS carregado: " + css);

                } else {

                    System.out.println("ERRO: Ficheiro CSS não encontrado!");

                }

                janela.setTitle("Perdidos - Registos");

                janela.setScene(scene);

                janela.setMinWidth(820);

                janela.setMinHeight(500);

                janela.show();

            } catch (IOException e) {

                e.printStackTrace();

            }

        });

    }

}