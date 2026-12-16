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
import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.RegistoService;

public class RegistosController {

    @FXML private VBox painel;

    @FXML private TextField pesquisa;

    @FXML private ComboBox<String> filtro;

    @FXML private TableView<RegistoDTO> tabela;

    @FXML private TableColumn<RegistoDTO, Long> id;

    @FXML private TableColumn<RegistoDTO, String> titulo;

    @FXML private TableColumn<RegistoDTO, String> local;

    @FXML private TableColumn<RegistoDTO, String> estado;

    @FXML private TableColumn<RegistoDTO, LocalDate> data;

    @FXML private Label aviso;

    @FXML private Label detalhe;

    @FXML private Label total;

    @FXML private Label tituloLista;

    @FXML private Button editar;

    @FXML private Button eliminar;

    private final RegistoService service =
            new RegistoService();

    private final ObservableList<RegistoDTO> todos =
            FXCollections.observableArrayList();

    private final FilteredList<RegistoDTO> visiveis =
            new FilteredList<>(todos);

    /**
     * Inicializa a tabela e configura as permissões.
     */
    @FXML
    private void initialize() {

        boolean admin =
                ApiService.atual().perfil().administrador();

        editar.setVisible(!admin);
        editar.setManaged(!admin);

        eliminar.setVisible(admin);
        eliminar.setManaged(admin);

        tituloLista.setText(
                admin ? "Todos os registos" : "Os meus registos"
        );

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

        configurarEstados();

        data.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(
                        c.getValue().data()
                ));

        data.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(
                    LocalDate dia,
                    boolean vazio) {

                super.updateItem(dia, vazio);

                setText(vazio || dia == null

                        ? null

                        : dia.format(
                                DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy"
                                )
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
     * Configura a apresentação visual dos estados.
     */
    private void configurarEstados() {

        estado.setCellFactory(coluna ->

                new TableCell<RegistoDTO, String>() {

                    private final Label etiqueta =
                            new Label();

                    @Override
                    protected void updateItem(
                            String valor,
                            boolean vazio) {

                        super.updateItem(valor, vazio);

                        setText(null);

                        if (vazio || valor == null) {

                            setGraphic(null);

                            return;
                        }

                        boolean perdido =
                                "PERDIDO".equals(valor);

                        etiqueta.setText(
                                perdido
                                ? "Perdido"
                                : "Encontrado"
                        );

                        etiqueta.getStyleClass().setAll(
                                "label",
                                "etiqueta",
                                perdido
                                ? "perdido"
                                : "encontrado"
                        );

                        setGraphic(etiqueta);
                    }
                }
        );
    }

    /**
     * US02 - Carrega os registos disponíveis para a conta.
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
     * Remove acentos e converte o texto para minúsculas.
     * @param texto texto introduzido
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
     * Filtra os registos pela pesquisa e pelo estado.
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
     * US01 e US05 - Abre o formulário de criação.
     */
    @FXML
    private void novo() {

        abrir(null);
    }

    /**
     * Abre o formulário de edição do registo selecionado.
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
     * Abre a janela de criação ou edição.
     * @param original registo original ou null para criação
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
     * Elimina um registo após confirmação do administrador.
     */
    @FXML
    private void eliminar() {

        RegistoDTO item = tabela.getSelectionModel()
                .getSelectedItem();

        if (item == null) {

            return;
        }

        Alert dialogo = new Alert(

                Alert.AlertType.CONFIRMATION,

                "Eliminar o registo #" + item.id() + "?",

                ButtonType.OK,

                ButtonType.CANCEL
        );

        dialogo.initOwner(
                painel.getScene().getWindow()
        );

        if (dialogo.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK) {

            Pedido.executar(

                    painel,

                    aviso,

                    () -> {

                        service.eliminarRegisto(item.id());

                        return item;
                    },

                    removido -> {

                        todos.remove(removido);

                        filtrar();
                    }
            );
        }
    }
}