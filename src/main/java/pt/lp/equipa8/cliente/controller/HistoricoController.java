package pt.lp.equipa8.cliente.controller;

import java.util.List;
import java.util.Objects;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;

import pt.lp.equipa8.cliente.dto.HistoricoRegistosDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.RegistoService;

/**
 * Apresenta o histórico de registos ao administrador.
 */
public class HistoricoController {

    @FXML private VBox painel;

    @FXML private TableView<RegistoDTO> tabela;
    @FXML private TableColumn<RegistoDTO, Long> colunaId;
    @FXML private TableColumn<RegistoDTO, String> colunaTitulo;
    @FXML private TableColumn<RegistoDTO, String> colunaEstado;
    @FXML private TableColumn<RegistoDTO, String> colunaLocal;
    @FXML private TableColumn<RegistoDTO, String> colunaData;
    @FXML private TableColumn<RegistoDTO, String> colunaHora;

    @FXML private Label mensagem;
    @FXML private Label total;
    @FXML private Label aviso;

    @FXML
    private void initialize() {
        if (!ApiService.atual().perfil().administrador()) {
            throw new IllegalStateException(
                    "A consulta do histórico está reservada ao administrador.");
        }

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        configurarColunas();
        recarregar();
    }

    private void configurarColunas() {
        colunaId.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().id()));

        colunaTitulo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        Objects.toString(c.getValue().titulo(), "")));

        colunaEstado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().estado() == null
                                ? ""
                                : c.getValue().estado().name()));

        colunaLocal.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        Objects.toString(c.getValue().local(), "")));

        colunaData.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        Objects.toString(c.getValue().data(), "")));

        colunaHora.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        Objects.toString(c.getValue().hora(), "")));
    }

    @FXML
    private void recarregar() {
        Pedido.executar(
                painel,
                aviso,
                () -> new RegistoService().consultarHistorico(),
                this::mostrarHistorico);
    }

    private void mostrarHistorico(HistoricoRegistosDTO historico) {
        List<RegistoDTO> registos = historico.registos() == null
                ? List.of()
                : historico.registos();

        tabela.setItems(FXCollections.observableArrayList(registos));

        String mensagemApi = historico.mensagem();
        mensagem.setText(
                mensagemApi == null || mensagemApi.isBlank()
                        ? ""
                        : mensagemApi);

        int quantidade = registos.size();
        total.setText(quantidade == 1
                ? "1 registo"
                : quantidade + " registos");
    }
}