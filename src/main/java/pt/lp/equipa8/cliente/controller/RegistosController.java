package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.service.RegistoService;

/**
 * Controla a listagem e as operações dos registos.
 */
public class RegistosController {

    @FXML
    private VBox painel;

    @FXML
    private TextField pesquisa;

    @FXML
    private ComboBox<String> filtro;

    @FXML
    private TableView<RegistoDTO> tabela;

    @FXML
    private TableColumn<RegistoDTO, Long> id;

    @FXML
    private TableColumn<RegistoDTO, String> titulo;

    @FXML
    private TableColumn<RegistoDTO, String> local;

    @FXML
    private TableColumn<RegistoDTO, String> estado;

    @FXML
    private TableColumn<RegistoDTO, LocalDate> data;

    @FXML
    private Label aviso;

    @FXML
    private Label detalhe;

    @FXML
    private Label total;

    @FXML
    private Button editar;

    @FXML
    private Button eliminar;

    private final RegistoService service = new RegistoService();

    private final ObservableList<RegistoDTO> todos =
            FXCollections.observableArrayList();

    private final FilteredList<RegistoDTO> visiveis =
            new FilteredList<>(todos);

    /**
     * Inicializa os componentes gráficos e configura a tabela.
     */
    @FXML
    private void initialize() {

        id.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(
                        c.getValue().id()
                ));

        titulo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().titulo()
                ));

        local.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().local()
                ));

        estado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().estado().name()
                ));

        // Configura as cores dos estados
        configurarEstados();

        data.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(
                        c.getValue().data()
                ));

        data.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(LocalDate dia,
                                      boolean vazio) {

                super.updateItem(dia, vazio);

                setText(vazio || dia == null

                        ? null

                        : dia.format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        ));

            }

        });

        SortedList<RegistoDTO> ordenados =
                new SortedList<>(visiveis);

        ordenados.comparatorProperty()
                .bind(tabela.comparatorProperty());

        tabela.setItems(ordenados);

        tabela.setPlaceholder(
                new Label("Sem registos para apresentar.")
        );

        var selecao = tabela.getSelectionModel()
                .selectedItemProperty();

        editar.disableProperty().bind(selecao.isNull());

        eliminar.disableProperty().bind(selecao.isNull());

        selecao.addListener((obs, antigo, r) -> {

            detalhe.setText(

                    r == null

                    ? ""

                    : (r.hora() == null
                            ? ""
                            : r.hora() + "   •   ")

                    + r.descricao()

            );

        });

        filtro.getItems().setAll(

                "Todos os estados",
                "PERDIDO",
                "ENCONTRADO"

        );

        filtro.getSelectionModel().selectFirst();

        pesquisa.textProperty()
                .addListener((o, a, b) -> filtrar());

        filtro.valueProperty()
                .addListener((o, a, b) -> filtrar());

        recarregar();

    }

    /**
     * Configura a apresentação gráfica dos estados.
     * Apresenta os objetos perdidos a laranja
     * e os encontrados a verde.
     */
    private void configurarEstados() {

        estado.setCellFactory(coluna ->
                new TableCell<RegistoDTO, String>() {

            private final Label etiqueta = new Label();

            @Override
            protected void updateItem(String valor,
                                      boolean vazio) {

                super.updateItem(valor, vazio);

                setText(null);

                if (vazio || valor == null) {

                    setGraphic(null);

                    return;

                }

                boolean perdido = "PERDIDO".equals(valor);

                etiqueta.setText(
                        perdido ? "Perdido" : "Encontrado"
                );

                etiqueta.getStyleClass().setAll(

                        "label",

                        "etiqueta",

                        perdido ? "perdido" : "encontrado"

                );

                setGraphic(etiqueta);

            }

        });

    }

    /**
     * Atualiza a tabela com os registos da API.
     */
    @FXML
    private void recarregar() {

        Pedido.executar(

                painel,

                aviso,

                service::listarRegistos,

                lista -> {

                    todos.setAll(lista);

                    filtrar();

                }

        );

    }

    /**
     * Normaliza o texto para facilitar a pesquisa.
     *
     * @param texto
     * @return texto normalizado
     */
    private String normalizar(String texto) {

        return Normalizer.normalize(
                texto,
                Normalizer.Form.NFD
        )
        .replaceAll("\\p{M}+", "")
        .toLowerCase(Locale.ROOT);

    }

    /**
     * US02 - Pesquisa objetos por ID, título,
     * descrição, local e estado.
     */
    @FXML
    private void filtrar() {

        String termo = normalizar(
                pesquisa.getText().strip()
        );

        visiveis.setPredicate(r ->

                (filtro.getSelectionModel()
                        .getSelectedIndex() <= 0

                || r.estado().name()
                        .equals(filtro.getValue()))

                &&

                (termo.equals(r.id().toString())

                || normalizar(

                        r.titulo() + " "
                        + r.descricao() + " "
                        + Objects.toString(r.local(), "")

                ).contains(termo))

        );

        total.setText(
                visiveis.size() + " de " + todos.size()
        );

    }

    /**
     * US01 e US05 - Abre o formulário
     * para criar um novo registo.
     */
    @FXML
    private void novo() {

        abrir(null);

    }

    /**
     * US08 - Abre o registo selecionado para edição.
     */
    @FXML
    private void editar() {

        RegistoDTO registo = tabela.getSelectionModel()
                .getSelectedItem();

        if (registo != null) {

            Pedido.executar(

                    painel,

                    aviso,

                    () -> service.obterRegisto(registo.id()),

                    this::abrir

            );

        }

    }

    /**
     * Abre o formulário de criação ou edição.
     *
     * @param original registo selecionado ou null
     */
    private void abrir(RegistoDTO original) {

        try {

            FXMLLoader loader = new FXMLLoader(

                    getClass().getResource(
                            "/formularioRegisto.fxml"
                    )

            );

            Stage janela = new Stage();

            janela.initOwner(
                    painel.getScene().getWindow()
            );

            janela.initModality(
                    Modality.WINDOW_MODAL
            );

            janela.setTitle(

                    original == null

                    ? "Novo registo"

                    : "Editar registo #" + original.id()

            );

            janela.setScene(
                    new Scene(loader.load())
            );

            FormularioRegistoController form =
                    loader.getController();

            form.preparar(

                    janela,

                    original,

                    service,

                    guardado -> {

                        todos.removeIf(r ->
                                r.id().equals(guardado.id()));

                        todos.addFirst(guardado);

                        pesquisa.clear();

                        filtro.getSelectionModel()
                                .selectFirst();

                        filtrar();

                        tabela.getSelectionModel()
                                .select(guardado);

                        tabela.scrollTo(guardado);

                        aviso.setText(

                                "Registo #"
                                + guardado.id()
                                + " guardado."

                        );

                        janela.close();

                    }

            );

            janela.show();

        } catch (IOException e) {

            aviso.setText(
                    "Falha ao abrir o formulário. "
                    + e.getMessage()
            );

        }

    }

    /**
     * US06 - Elimina o registo selecionado
     * após confirmação do administrador.
     */
    @FXML
    private void eliminar() {

        RegistoDTO registo = tabela.getSelectionModel()
                .getSelectedItem();

        if (registo == null) {

            return;

        }

        TextInputDialog dialogo = new TextInputDialog();

        dialogo.initOwner(
                painel.getScene().getWindow()
        );

        dialogo.setTitle("Confirmar eliminação");

        dialogo.setHeaderText(

                "Eliminar definitivamente #"
                + registo.id()
                + " — "
                + registo.titulo()
                + "?"

        );

        dialogo.setContentText(
                "Código de funcionário"
        );

        ((Button) dialogo.getDialogPane()
                .lookupButton(ButtonType.OK))
                .setText("Eliminar");

        dialogo.showAndWait().ifPresent(texto ->

                Pedido.executar(

                        painel,

                        aviso,

                        () -> {

                            service.eliminarRegisto(

                                    registo.id(),

                                    Pedido.codigo(
                                            texto,
                                            "O código de funcionário"
                                    )

                            );

                            return registo;

                        },

                        removido -> {

                            todos.remove(removido);

                            filtrar();

                            aviso.setText(

                                    "Registo #"
                                    + removido.id()
                                    + " eliminado."

                            );

                        }

                )

        );

    }

}