package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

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

import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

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

    // Indicadores estatísticos
    @FXML private HBox indicadores;

    @FXML private Label numTotal;
    @FXML private Label numPerdidos;
    @FXML private Label numEncontrados;
    @FXML private Label numRecuperados;

    // Cartões clicáveis
    @FXML private HBox cardTotal;
    @FXML private HBox cardPerdidos;
    @FXML private HBox cardEncontrados;
    @FXML private HBox cardRecuperados;

    // Botões
    @FXML private Button recuperar;
    @FXML private Button atualizar;
    @FXML private Button criar;
    @FXML private Button editar;
    @FXML private Button eliminar;

    // Filtros
    @FXML private GridPane barra;

    @FXML private ComboBox<OpcaoRegisto> categoria;
    @FXML private ComboBox<OpcaoRegisto> subcategoria;
    @FXML private ComboBox<OpcaoRegisto> marca;

    @FXML private TextField pesquisa;

    @FXML private ComboBox<String> filtro;

    // Tabela
    @FXML private TableView<RegistoDTO> tabela;

    @FXML private TableColumn<RegistoDTO, Long> id;

    @FXML private TableColumn<RegistoDTO, String> titulo;

    @FXML private TableColumn<RegistoDTO, String> local;

    @FXML private TableColumn<RegistoDTO, String> estado;

    @FXML private TableColumn<RegistoDTO, LocalDate> data;

    // Mensagens
    @FXML private Label aviso;
    @FXML private Label detalhe;
    @FXML private Label total;
    @FXML private Label tituloLista;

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
            List<OpcaoRegisto> marcas) {
    }

    /**
     * Organiza os filtros consoante a largura da janela.
     */
    private void disporBarra(boolean larga) {

        indicadores.getStyleClass().remove("compacto");

        if (!larga) {
            indicadores.getStyleClass().add("compacto");
        }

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
     * Inicializa a interface e configura as permissões.
     */
    @FXML
    private void initialize() {

        boolean pessoal = !admin && !encontrados;

        // Configuração dos cartões clicáveis.
        if (pessoal) {

            configurarCartao(cardTotal, null);

            configurarCartao(
                    cardPerdidos,
                    Estado.PERDIDO
            );

            configurarCartao(
                    cardEncontrados,
                    Estado.ENCONTRADO
            );

            configurarCartao(
                    cardRecuperados,
                    Estado.RECUPERADO
            );
        }

        // Indicadores do histórico pessoal.
        indicadores.setVisible(pessoal);
        indicadores.setManaged(pessoal);

        // Botão de recuperação.
        recuperar.setVisible(pessoal);
        recuperar.setManaged(pessoal);

        // Botão de edição.
        editar.setVisible(!admin && !encontrados);
        editar.setManaged(editar.isVisible());

        // Botão de criação.
        criar.setVisible(!encontrados);
        criar.setManaged(!encontrados);

        // Filtros.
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

                        javafx.application.Platform.runLater(
                                () -> {

                                    if (painel.getScene() != null) {
                                        abrir(null);
                                    }
                                }
                        );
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

        // Apenas o administrador pode eliminar.
        eliminar.setVisible(admin);
        eliminar.setManaged(admin);

        tituloLista.setText(
                admin
                        ? "Todos os registos"
                        : encontrados
                        ? "Objetos encontrados"
                        : "O meu histórico"
        );

        // Configuração das colunas.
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

        ordenados.comparatorProperty()
                .bind(tabela.comparatorProperty());

        tabela.setItems(ordenados);

        tabela.setPlaceholder(
                new Label("Sem registos para apresentar.")
        );

        var selecao = tabela.getSelectionModel()
                .selectedItemProperty();

        // Ativação do botão de recuperação.
        recuperar.disableProperty().bind(

                Bindings.createBooleanBinding(

                        () -> !podeRecuperar(selecao.get()),

                        selecao
                )
        );

        // Texto dinâmico do botão.
        recuperar.textProperty().bind(

                Bindings.createStringBinding(

                        () -> selecao.get() != null
                                && selecao.get().estado()
                                == Estado.ENCONTRADO

                                ? "Marcar como devolvido"

                                : "Marcar como recuperado",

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

                    ? java.util.stream.Stream.of(

                            nome(categoria, r.categoriaId()),

                            nome(subcategoria, r.subcategoriaId()),

                            r.marcaId() == null
                                    ? "Sem marca"
                                    : nome(marca, r.marcaId())
                    )

                    .filter(t -> !t.isBlank())

                    .collect(
                            java.util.stream.Collectors.joining(" · ")
                    )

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

        // Estados disponíveis.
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
     * Configura os cartões estatísticos para permitir
     * a filtragem através do rato ou teclado.
     */
    private void configurarCartao(
            HBox cartao,
            Estado estado) {

        Runnable aplicar = () -> {

            // O cartão Total limpa todos os filtros.
            if (estado == null) {

                pesquisa.clear();

                categoria.getSelectionModel()
                        .selectFirst();

                subcategoria.getSelectionModel()
                        .selectFirst();

                marca.getSelectionModel()
                        .selectFirst();

                filtro.getSelectionModel()
                        .selectFirst();

            } else {

                // Os restantes cartões aplicam o estado.
                filtro.setValue(estado.name());
            }
        };

        cartao.setFocusTraversable(true);

        // Clique do rato.
        cartao.setOnMouseClicked(e -> {

            if (e.getButton() == MouseButton.PRIMARY) {

                aplicar.run();
            }
        });

        // Acesso através do teclado.
        cartao.setOnKeyPressed(e -> {

            if (e.getCode() == KeyCode.ENTER
                    || e.getCode() == KeyCode.SPACE) {

                aplicar.run();

                e.consume();
            }
        });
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
     * US02 - Carrega os registos disponíveis para a conta.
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

                        subcategorias = dados.subcategorias();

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
                                ).reversed()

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
     * Preenche as opções dos filtros.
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

                        .orElse(campo.getItems().getFirst())
        );
    }

    /**
     * Obtém o nome de uma opção.
     */
    private String nome(
            ComboBox<OpcaoRegisto> campo,
            Long id) {

        return campo.getItems()
                .stream()

                .filter(o -> Objects.equals(o.id(), id))

                .map(OpcaoRegisto::nome)

                .findFirst()

                .orElse("");
    }

    /**
     * Obtém a opção selecionada.
     */
    private long escolha(
            ComboBox<OpcaoRegisto> campo) {

        return campo.getValue() == null
                ? 0
                : campo.getValue().id();
    }

    /**
     * Atualiza as subcategorias conforme
     * a categoria selecionada.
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

                        .map(s -> new OpcaoRegisto(
                                s.id(),
                                s.nome()
                        ))

                        .toList()
        );
    }

    /**
     * Verifica se o registo corresponde ao filtro.
     */
    private boolean corresponde(
            long escolhido,
            Long id) {

        return escolhido == 0

                || (escolhido == -1

                ? id == null

                : Objects.equals(escolhido, id));
    }

    /**
     * Remove acentos e converte o texto para minúsculas.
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
     * Aplica os filtros e atualiza os quatro indicadores.
     */
    @FXML
    private void filtrar() {

        String termo = normalizar(
                pesquisa.getText().strip()
        );

        if (aAtualizar) {
            return;
        }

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
                        ) + " "

                        + Objects.toString(
                                r.local(),
                                ""
                        )

                ).contains(termo))
        );

        // Estatísticas do histórico pessoal.
        if (!admin && !encontrados) {

            // Total de registos.
            numTotal.setText(
                    Integer.toString(todos.size())
            );

            // Objetos perdidos.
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

            // Objetos encontrados.
            numEncontrados.setText(

                    Long.toString(

                            todos.stream()

                                    .filter(r ->
                                            r.estado()
                                            == Estado.ENCONTRADO
                                    )

                                    .count()
                    )
            );

            // Objetos recuperados ou devolvidos.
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
     * Verifica se o utilizador pode recuperar
     * ou confirmar a devolução do objeto.
     */
    private boolean podeRecuperar(RegistoDTO item) {

        return !admin
                && !encontrados
                && item != null

                && (item.estado() == Estado.PERDIDO
                || item.estado() == Estado.ENCONTRADO);
    }

    /**
     * Confirma a recuperação ou devolução do objeto.
     */
    @FXML
    private void recuperar() {

        var item = tabela.getSelectionModel()
                .getSelectedItem();

        if (!podeRecuperar(item)) {
            return;
        }

        boolean devolucao =
                item.estado() == Estado.ENCONTRADO;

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

        dialogo.setTitle(

                devolucao

                        ? "Confirmar devolução"

                        : "Confirmar recuperação"
        );

        dialogo.setHeaderText(

                devolucao

                        ? "Já entregaste o objeto «"
                        + item.titulo()
                        + "» ao proprietário?"

                        : "Já recuperaste o objeto «"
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

                    // Atualiza automaticamente os indicadores.
                    filtrar();

                    if (visiveis.contains(atualizado)) {

                        tabela.getSelectionModel()
                                .select(atualizado);
                    }

                    aviso.setText(

                            devolucao

                                    ? "Devolução confirmada. "
                                    + "O registo passou a Recuperado."

                                    : "Registo #"
                                    + atualizado.id()
                                    + " marcado como recuperado."
                    );
                }
        );
    }

    /**
     * US01 e US05 - Abre o formulário de criação.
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
     * Abre o formulário de edição.
     */
    @FXML
    private void editar() {

        if (admin || encontrados) {
            return;
        }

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