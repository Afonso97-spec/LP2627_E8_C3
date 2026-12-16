package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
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

import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.stage.Modality;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.model.Estado;

import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.RegistoService;
import pt.lp.equipa8.cliente.service.RegistoService.SubFiltro;

public class RegistosController {

    @FXML private VBox painel;

    @FXML private HBox indicadores;

    @FXML private Label numTotal;

    @FXML private Label numPerdidos;

    @FXML private Label numRecuperados;

    @FXML private Button recuperar;

    @FXML private GridPane barra;

    @FXML private Button atualizar;

    @FXML private Button criar;

    @FXML private ComboBox<OpcaoRegisto> categoria;

    @FXML private ComboBox<OpcaoRegisto> subcategoria;

    @FXML private ComboBox<OpcaoRegisto> marca;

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

    private final boolean encontrados;

    private final boolean admin =
            ApiService.atual().perfil().administrador();

    private List<SubFiltro> subcategorias = List.of();

    private boolean aAtualizar;

    private boolean abrirPendente;

    private final RegistoService service =
            new RegistoService();

    private final ObservableList<RegistoDTO> todos =
            FXCollections.observableArrayList();

    private final FilteredList<RegistoDTO> visiveis =
            new FilteredList<>(todos);

    public RegistosController() {

        this(false);
    }

    public RegistosController(boolean encontrados) {

        this.encontrados = encontrados;
    }

    private record Dados(
            List<RegistoDTO> registos,
            List<OpcaoRegisto> categorias,
            List<SubFiltro> subcategorias,
            List<OpcaoRegisto> marcas
    ) {}

    /**
     * Organiza os filtros consoante
     * a largura disponível.
     */
    private void disporBarra(boolean larga) {

        barra.getColumnConstraints().clear();

        var campos = List.of(
                categoria,
                subcategoria,
                marca,
                filtro
        );

        int[] larguras = admin

                ? new int[]{0, 185, 116}

                : larga

                ? new int[]{0, 145, 169, 125, 190, 116}

                : new int[]{23, 26, 22, 29};

        for (int valor : larguras) {

            var coluna = new ColumnConstraints();

            if (!admin && !larga) {

                coluna.setPercentWidth(valor);

            } else if (valor == 0) {

                coluna.setHgrow(Priority.ALWAYS);

            } else {

                coluna.setMinWidth(valor);
                coluna.setMaxWidth(valor);
            }

            barra.getColumnConstraints().add(coluna);
        }

        GridPane.setConstraints(
                pesquisa,
                0,
                0,
                admin || larga ? 1 : 3,
                1
        );

        GridPane.setConstraints(
                atualizar,
                larguras.length - 1,
                0
        );

        if (admin) {

            GridPane.setConstraints(filtro, 1, 0);

        } else {

            for (int i = 0; i < campos.size(); i++) {

                GridPane.setConstraints(
                        campos.get(i),
                        larga ? i + 1 : i,
                        larga ? 0 : 1
                );
            }
        }
    }

    /**
     * Inicializa a interface.
     */
    @FXML
    private void initialize() {

        boolean pessoal = !admin && !encontrados;

        indicadores.setVisible(pessoal);
        indicadores.setManaged(pessoal);

        recuperar.setVisible(pessoal);
        recuperar.setManaged(pessoal);

        editar.setVisible(pessoal);
        editar.setManaged(pessoal);

        criar.setVisible(!encontrados);
        criar.setManaged(!encontrados);

        eliminar.setVisible(admin);
        eliminar.setManaged(admin);

        for (var campo : List.of(
                categoria,
                subcategoria,
                marca)) {

            campo.setVisible(!admin);
            campo.setManaged(!admin);
        }

        painel.disabledProperty().addListener(
                (o, antes, agora) -> {

                    if (!agora && abrirPendente) {

                        abrirPendente = false;

                        Platform.runLater(() -> {

                            if (painel.getScene() != null) {

                                abrir(null);
                            }
                        });
                    }
                }
        );

        disporBarra(false);

        if (!admin) {

            barra.widthProperty().addListener(
                    (o, antes, agora) -> {

                        if ((antes.doubleValue() >= 970)
                                != (agora.doubleValue() >= 970)) {

                            disporBarra(
                                    agora.doubleValue() >= 970
                            );
                        }
                    }
            );

            pesquisa.setPromptText(

                    encontrados

                    ? "Pesquisar por ID, objeto ou local"

                    : "Pesquisar nos meus registos"
            );
        }

        tituloLista.setText(

                admin

                ? "Todos os registos"

                : encontrados

                ? "Objetos encontrados"

                : "O meu histórico"
        );

        // Colunas da tabela

        id.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(
                        c.getValue().id()
                )
        );

        titulo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().titulo()
                )
        );

        local.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().local()
                )
        );

        estado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().estado().name()
                )
        );

        configurarEstados();

        data.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(
                        c.getValue().data()
                )
        );

        data.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(
                    LocalDate dia,
                    boolean vazio) {

                super.updateItem(dia, vazio);

                setText(

                        vazio || dia == null

                        ? null

                        : dia.format(
                                DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy"
                                )
                        )
                );
            }
        });

        SortedList<RegistoDTO> ordenados =
                new SortedList<>(visiveis);

        ordenados.comparatorProperty().bind(
                tabela.comparatorProperty()
        );

        tabela.setItems(ordenados);

        tabela.setPlaceholder(
                new Label("Sem registos para apresentar.")
        );

        var selecao = tabela.getSelectionModel()
                .selectedItemProperty();

        // Apenas registos perdidos podem ser recuperados

        recuperar.disableProperty().bind(

                Bindings.createBooleanBinding(

                        () -> !pessoal

                        || selecao.get() == null

                        || selecao.get().estado()
                                != Estado.PERDIDO,

                        selecao
                )
        );

        editar.disableProperty().bind(
                selecao.isNull()
        );

        eliminar.disableProperty().bind(
                selecao.isNull()
        );

        selecao.addListener((obs, antigo, r) -> {

            if (r == null) {

                detalhe.setText("");

                return;
            }

            String hora = Objects.toString(
                    r.hora(),
                    ""
            );

            String info = encontrados

                    ? Stream.of(

                            nome(
                                    categoria,
                                    r.categoriaId()
                            ),

                            nome(
                                    subcategoria,
                                    r.subcategoriaId()
                            ),

                            r.marcaId() == null

                                    ? "Sem marca"

                                    : nome(
                                            marca,
                                            r.marcaId()
                                    )
                    )
                    .filter(t -> !t.isBlank())
                    .collect(Collectors.joining(" · "))

                    : Objects.toString(
                            r.descricao(),
                            ""
                    );

            detalhe.setText(

                    hora

                    + (hora.isEmpty() || info.isEmpty()

                            ? ""

                            : "   •   ")

                    + info
            );
        });

        // Filtro dos estados

        filtro.getItems().setAll(
                "Todos os estados",
                "PERDIDO",
                "ENCONTRADO",
                "RECUPERADO"
        );

        filtro.getSelectionModel().selectFirst();

        if (encontrados) {

            filtro.getItems().setAll("ENCONTRADO");

            filtro.getSelectionModel().selectFirst();

            filtro.setDisable(true);

            filtro.setStyle("-fx-opacity: 1;");
        }

        categoria.setOnAction(e -> {

            if (!aAtualizar) {

                atualizarSubcategorias();

                filtrar();
            }
        });

        subcategoria.setOnAction(e -> filtrar());

        marca.setOnAction(e -> filtrar());

        pesquisa.textProperty()
                .addListener((o, a, b) -> filtrar());

        filtro.valueProperty()
                .addListener((o, a, b) -> filtrar());

        recarregar();
    }

    /**
     * Configura as etiquetas dos três estados.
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

                        etiqueta.setText(

                                switch (Estado.valueOf(valor)) {

                                    case PERDIDO ->
                                            "Perdido";

                                    case ENCONTRADO ->
                                            "Encontrado";

                                    case RECUPERADO ->
                                            "Recuperado";
                                }
                        );

                        etiqueta.getStyleClass().setAll(

                                "label",

                                "etiqueta",

                                valor.toLowerCase(Locale.ROOT)
                        );

                        setGraphic(etiqueta);
                    }
                }
        );
    }

    /**
     * Carrega os registos e os filtros.
     */
    @FXML
    private void recarregar() {

        Pedido.executar(

                painel,

                aviso,

                () -> {

                    var lista = encontrados

                            ? service.encontrados()

                            : service.listarRegistos();

                    if (admin) {

                        return new Dados(
                                lista,
                                List.of(),
                                List.of(),
                                List.of()
                        );
                    }

                    return new Dados(
                            lista,
                            service.categorias(),
                            service.todasSubcategorias(),
                            service.marcas()
                    );
                },

                dados -> {

                    if (!admin) {

                        aAtualizar = true;

                        subcategorias =
                                dados.subcategorias();

                        opcoes(
                                categoria,
                                "Categoria",
                                dados.categorias()
                        );

                        atualizarSubcategorias();

                        opcoes(
                                marca,
                                "Marca",
                                dados.marcas()
                        );

                        aAtualizar = false;
                    }

                    todos.setAll(dados.registos());

                    if (!admin) {

                        todos.sort(

                                Comparator.comparing(
                                        RegistoDTO::data
                                )
                                .reversed()

                                .thenComparing(
                                        RegistoDTO::hora,
                                        Comparator.nullsLast(
                                                Comparator.reverseOrder()
                                        )
                                )

                                .thenComparing(
                                        RegistoDTO::id,
                                        Comparator.reverseOrder()
                                )
                        );
                    }

                    filtrar();
                }
        );
    }

    /**
     * Preenche as opções de cada filtro.
     */
    private void opcoes(
            ComboBox<OpcaoRegisto> campo,
            String nome,
            List<OpcaoRegisto> lista) {

        long anterior = escolha(campo);

        campo.getItems().setAll(
                new OpcaoRegisto(0, nome)
        );

        if (campo == marca) {

            campo.getItems().add(
                    new OpcaoRegisto(-1, "Sem marca")
            );
        }

        campo.getItems().addAll(lista);

        campo.setValue(

                campo.getItems()
                        .stream()
                        .filter(o -> o.id() == anterior)
                        .findFirst()
                        .orElse(
                                campo.getItems().getFirst()
                        )
        );
    }

    private String nome(
            ComboBox<OpcaoRegisto> campo,
            Long id) {

        return campo.getItems()
                .stream()
                .filter(o ->
                        Objects.equals(o.id(), id)
                )
                .map(OpcaoRegisto::nome)
                .findFirst()
                .orElse("");
    }

    private long escolha(
            ComboBox<OpcaoRegisto> campo) {

        return campo.getValue() == null

                ? 0

                : campo.getValue().id();
    }

    /**
     * Atualiza as subcategorias disponíveis.
     */
    private void atualizarSubcategorias() {

        long cat = escolha(categoria);

        opcoes(

                subcategoria,

                "Subcategoria",

                subcategorias.stream()

                        .filter(s ->
                                cat == 0
                                || s.categoriaId() == cat
                        )

                        .map(s ->
                                new OpcaoRegisto(
                                        s.id(),
                                        s.nome()
                                )
                        )

                        .toList()
        );
    }

    private boolean corresponde(
            long escolhido,
            Long id) {

        return escolhido == 0

                || (escolhido == -1

                        ? id == null

                        : Objects.equals(escolhido, id));
    }

    /**
     * Remove acentos da pesquisa.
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
     * Aplica os filtros e atualiza os indicadores.
     */
    @FXML
    private void filtrar() {

        if (aAtualizar) {

            return;
        }

        String termo = normalizar(
                pesquisa.getText().strip()
        );

        long cat = escolha(categoria);

        long sub = escolha(subcategoria);

        long mar = escolha(marca);

        visiveis.setPredicate(r ->

                corresponde(cat, r.categoriaId())

                && corresponde(sub, r.subcategoriaId())

                && corresponde(mar, r.marcaId())

                && (!encontrados
                        || r.estado() == Estado.ENCONTRADO)

                && (filtro.getSelectionModel()
                        .getSelectedIndex() <= 0

                        || r.estado().name()
                                .equals(filtro.getValue()))

                && (termo.equals(r.id().toString())

                        || normalizar(

                                r.titulo() + " "

                                + Objects.toString(
                                        r.descricao(),
                                        ""
                                )

                                + " "

                                + Objects.toString(
                                        r.local(),
                                        ""
                                )

                        ).contains(termo))
        );

        // Indicadores do histórico pessoal

        if (!admin && !encontrados) {

            numTotal.setText(
                    Integer.toString(todos.size())
            );

            numPerdidos.setText(

                    Long.toString(

                            todos.stream()

                                    .filter(r ->
                                            r.estado()
                                            == Estado.PERDIDO
                                    )

                                    .count()
                    )
            );

            numRecuperados.setText(

                    Long.toString(

                            todos.stream()

                                    .filter(r ->
                                            r.estado()
                                            == Estado.RECUPERADO
                                    )

                                    .count()
                    )
            );
        }

        total.setText(
                visiveis.size() + " de " + todos.size()
        );
    }

    /**
     * Marca o objeto selecionado como recuperado.
     */
    @FXML
    private void recuperar() {

        var item = tabela.getSelectionModel()
                .getSelectedItem();

        if (admin
                || encontrados
                || item == null
                || item.estado() != Estado.PERDIDO) {

            return;
        }

        var confirmar = new ButtonType(
                "Confirmar",
                ButtonBar.ButtonData.OK_DONE
        );

        var cancelar = new ButtonType(
                "Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        var dialogo = new Alert(

                Alert.AlertType.CONFIRMATION,

                "O registo ficará no teu histórico. "
                + "Esta alteração não pode ser desfeita.",

                cancelar,

                confirmar
        );

        dialogo.initOwner(
                painel.getScene().getWindow()
        );

        dialogo.setTitle("Confirmar recuperação");

        dialogo.setHeaderText(
                "Já recuperaste o objeto «"
                + item.titulo()
                + "»?"
        );

        if (dialogo.showAndWait()
                .orElse(cancelar) != confirmar) {

            return;
        }

        Pedido.executar(

                painel,

                aviso,

                () -> service.recuperar(item.id()),

                atualizado -> {

                    int posicao = todos.indexOf(item);

                    if (posicao < 0) {

                        recarregar();

                        return;
                    }

                    tabela.getSelectionModel()
                            .clearSelection();

                    todos.set(posicao, atualizado);

                    filtrar();

                    if (visiveis.contains(atualizado)) {

                        tabela.getSelectionModel()
                                .select(atualizado);
                    }

                    aviso.setText(

                            "Registo #"

                            + atualizado.id()

                            + " marcado como recuperado."
                    );
                }
        );
    }

    /**
     * Abre a janela de novo registo.
     */
    @FXML
    void novo() {

        if (encontrados) {

            return;
        }

        if (painel.isDisabled()) {

            abrirPendente = true;

            return;
        }

        abrir(null);
    }

    /**
     * Edita o registo selecionado.
     */
    @FXML
    private void editar() {

        if (admin || encontrados) {

            return;
        }

        RegistoDTO registo =
                tabela.getSelectionModel()
                        .getSelectedItem();

        if (registo != null) {

            Pedido.executar(

                    painel,

                    aviso,

                    () -> service.obterRegisto(
                            registo.id()
                    ),

                    this::abrir
            );
        }
    }

    /**
     * Abre o formulário.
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
                                r.id().equals(guardado.id())
                        );

                        todos.addFirst(guardado);

                        pesquisa.clear();

                        for (var campo : List.of(
                                categoria,
                                subcategoria,
                                marca)) {

                            campo.getSelectionModel()
                                    .selectFirst();
                        }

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
     * Elimina um registo.
     */
    @FXML
    private void eliminar() {

        RegistoDTO item =
                tabela.getSelectionModel()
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
                .orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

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