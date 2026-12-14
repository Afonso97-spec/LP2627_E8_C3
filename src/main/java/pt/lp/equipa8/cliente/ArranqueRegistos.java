package pt.lp.equipa8.cliente;

import java.io.IOException;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ArranqueRegistos {

    public static void main(String[] args) {

        Platform.startup(() -> {

            try {

                Stage janela = new Stage();

                janela.setTitle("Perdidos - Registos");

                janela.setScene(new Scene(FXMLLoader.load(ArranqueRegistos.class.getResource("/registos.fxml"))));

                janela.setMinWidth(820);

                janela.setMinHeight(500);

                janela.show();

            } catch (IOException e) {

                Platform.exit();

                throw new IllegalStateException(e);

            }

        });

    }

}