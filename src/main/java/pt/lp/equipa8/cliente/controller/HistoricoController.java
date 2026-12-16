package pt.lp.equipa8.cliente.controller;

import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.service.*;

/** Consulta de histórico de registos reservada ao administrador. */
public class HistoricoController {
    @FXML private VBox painel;
    @FXML private TableView<RegistoDTO> tabela;
    @FXML private TextField pesquisa;
    @FXML private Label aviso;
    private final javafx.collections.ObservableList<RegistoDTO> itens = FXCollections.observableArrayList();

    @FXML private void initialize() {
        if (!ApiService.atual().perfil().administrador()) {
            throw new IllegalStateException("Acesso reservado ao administrador.");
        }
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        coluna("ID", item -> item.id());
        coluna("Objeto", item -> item.titulo());
        coluna("Data", item -> item.data());
        coluna("Hora", item -> item.hora());
        coluna("Estado", item -> item.estado());
        var filtro = new FilteredList<>(itens);
        var ordenados = new SortedList<>(filtro);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);
        pesquisa.textProperty().addListener((obs, anterior, texto) -> {
            String termo = texto.strip().toLowerCase(Locale.ROOT);
            filtro.setPredicate(item -> tabela.getColumns().stream().anyMatch(col ->
                    String.valueOf(col.getCellData(item)).toLowerCase(Locale.ROOT).contains(termo)));
        });
        carregar();
    }

    private void coluna(String titulo, Function<RegistoDTO, Object> valor) {
        var coluna = new TableColumn<RegistoDTO, String>(titulo);
        coluna.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                java.util.Objects.toString(valor.apply(c.getValue()), "")));
        coluna.setPrefWidth(titulo.equals("Objeto") || titulo.equals("Nome") ? 290 : 115);
        tabela.getColumns().add(coluna);
    }

    /** Atualiza a lista sem bloquear a interface. */
    @FXML private void carregar() {
        Pedido.executar(painel, aviso, () -> new RegistoService().consultarHistorico().registos(),
                lista -> itens.setAll(lista));
    }
}
