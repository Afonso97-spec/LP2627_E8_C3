package pt.lp.equipa8.cliente.controller;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.fxml.FXML;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import pt.lp.equipa8.cliente.dto.UtilizadorDTO;
import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.UtilizadorService;

public class UtilizadoresController {

    @FXML
    private VBox painel;

    @FXML
    private TableView<UtilizadorDTO> tabela;

    @FXML
    private TextField pesquisa;

    @FXML
    private Label aviso;

    private final ObservableList<UtilizadorDTO> itens =
            FXCollections.observableArrayList();

    /**
     * Inicializa a tabela de utilizadores.
     */
    @FXML
    private void initialize() {

        if (!ApiService.atual()
                .perfil()
                .administrador()) {

            throw new IllegalStateException(
                    "Acesso reservado ao administrador."
            );
        }

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        coluna("Código", item -> item.codigo());

        coluna("Nome", item -> item.nome());

        coluna("Email", item -> item.email());

        FilteredList<UtilizadorDTO> filtro =
                new FilteredList<>(itens);

        SortedList<UtilizadorDTO> ordenados =
                new SortedList<>(filtro);

        ordenados.comparatorProperty().bind(
                tabela.comparatorProperty()
        );

        tabela.setItems(ordenados);

        pesquisa.textProperty().addListener(

                (obs, anterior, texto) -> {

                    String termo = texto.strip()
                            .toLowerCase(Locale.ROOT);

                    filtro.setPredicate(

                            item -> tabela.getColumns()
                                    .stream()

                                    .anyMatch(col ->

                                            String.valueOf(
                                                    col.getCellData(item)
                                            )
                                            .toLowerCase(Locale.ROOT)

                                            .contains(termo)
                                    )
                    );
                }
        );

        carregar();
    }

    /**
     * Cria uma coluna na tabela.
     * @param titulo título da coluna
     * @param valor conteúdo apresentado
     */
    private void coluna(

            String titulo,

            Function<UtilizadorDTO, Object> valor) {

        TableColumn<UtilizadorDTO, String> coluna =
                new TableColumn<>(titulo);

        coluna.setCellValueFactory(

                celula -> new ReadOnlyStringWrapper(

                        Objects.toString(
                                valor.apply(celula.getValue()),
                                ""
                        )
                )
        );

        coluna.setPrefWidth(
                titulo.equals("Nome") ? 290 : 115
        );

        tabela.getColumns().add(coluna);
    }

    /**
     * Consulta os utilizadores existentes na API.
     */
    @FXML
    private void carregar() {

        Pedido.executar(

                painel,

                aviso,

                () -> new UtilizadorService()
                        .listarUtilizadores(),

                lista -> itens.setAll(lista)
        );
    }
}