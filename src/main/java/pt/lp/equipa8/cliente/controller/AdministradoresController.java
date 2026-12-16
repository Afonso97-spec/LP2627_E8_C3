package pt.lp.equipa8.cliente.controller;

<<<<<<< HEAD
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;

import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.layout.VBox;

import javafx.util.StringConverter;

import pt.lp.equipa8.cliente.dto.CategoriaDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.dto.SubCategoriaDTO;

import pt.lp.equipa8.cliente.service.ApiService;

=======
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import pt.lp.equipa8.cliente.dto.CategoriaDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.dto.SubCategoriaDTO;
import pt.lp.equipa8.cliente.service.ApiService;

/**
 * Painel do administrador:
 * - consulta todos os registos;
 * - cria e elimina categorias;
 * - cria e elimina subcategorias.
 */
>>>>>>> refs/remotes/origin/main
public class AdministradoresController {

<<<<<<< HEAD
    @FXML
    private VBox painel;

    // Registos

    @FXML
    private TableView<RegistoDTO> tabelaRegistos;

    @FXML
    private TableColumn<RegistoDTO, Long> colunaRegistoId;

    @FXML
    private TableColumn<RegistoDTO, String> colunaRegistoTitulo;

    @FXML
    private TableColumn<RegistoDTO, String> colunaRegistoEstado;

    @FXML
    private TableColumn<RegistoDTO, String> colunaRegistoLocal;

    @FXML
    private TableColumn<RegistoDTO, String> colunaRegistoData;

    // Categorias

    @FXML
    private TableView<CategoriaDTO> tabelaCategorias;

    @FXML
    private TableColumn<CategoriaDTO, Long> colunaCategoriaId;

    @FXML
    private TableColumn<CategoriaDTO, String> colunaCategoriaNome;

    @FXML
    private TextField nomeCategoriaField;

    @FXML
    private Button criarCategoriaButton;

    @FXML
    private Button eliminarCategoriaButton;

    // Subcategorias

    @FXML
    private ComboBox<CategoriaDTO> categoriaSubcategoriasCombo;

    @FXML
    private TableView<SubCategoriaDTO> tabelaSubcategorias;

    @FXML
    private TableColumn<SubCategoriaDTO, Long> colunaSubcategoriaId;

    @FXML
    private TableColumn<SubCategoriaDTO, String> colunaSubcategoriaNome;

    @FXML
    private TextField nomeSubcategoriaField;

    @FXML
    private Button criarSubcategoriaButton;

    @FXML
    private Button eliminarSubcategoriaButton;

    // Mensagens

    @FXML
    private Label avisoRegistos;

    @FXML
    private Label avisoCategorias;

    @FXML
    private Label avisoSubcategorias;

    // Utiliza a sessão autenticada

    private final ApiService api = ApiService.atual();

    /**
     * Inicializa o painel do administrador.
     */
    @FXML
    private void initialize() {

        if (!api.perfil().administrador()) {

            throw new IllegalStateException(
                    "Acesso reservado ao administrador."
            );
        }

        configurarColunas();

        configurarCategorias();

        recarregarRegistos();

        recarregarCategorias();
    }

    /**
     * Configura as colunas das tabelas de registos,
     * categorias e subcategorias.
     */
    private void configurarColunas() {

        // Tabela de registos

        colunaRegistoId.setCellValueFactory(

                c -> new SimpleObjectProperty<>(
                        c.getValue().id()
                )
        );

        colunaRegistoTitulo.setCellValueFactory(

                c -> new SimpleStringProperty(
                        c.getValue().titulo()
                )
        );

        colunaRegistoEstado.setCellValueFactory(

                c -> new SimpleStringProperty(

                        c.getValue().estado() == null

                        ? ""

                        : c.getValue().estado().name()
                )
        );

        colunaRegistoLocal.setCellValueFactory(

                c -> new SimpleStringProperty(
                        c.getValue().local()
                )
        );

        colunaRegistoData.setCellValueFactory(

                c -> new SimpleStringProperty(

                        c.getValue().data() == null

                        ? ""

                        : c.getValue().data().toString()
                )
        );

        // Tabela de categorias

        colunaCategoriaId.setCellValueFactory(

                c -> new SimpleObjectProperty<>(
                        c.getValue().id()
                )
        );

        colunaCategoriaNome.setCellValueFactory(

                c -> new SimpleStringProperty(
                        c.getValue().nome()
                )
        );

        // Tabela de subcategorias

        colunaSubcategoriaId.setCellValueFactory(

                c -> new SimpleObjectProperty<>(
                        c.getValue().id()
                )
        );

        colunaSubcategoriaNome.setCellValueFactory(

                c -> new SimpleStringProperty(
                        c.getValue().nome()
                )
        );
    }

    /**
     * Configura a seleção de categorias para apresentar
     * as respetivas subcategorias.
     */
    private void configurarCategorias() {

        categoriaSubcategoriasCombo.setConverter(

                new StringConverter<>() {

                    @Override
                    public String toString(
                            CategoriaDTO categoria) {

                        return categoria == null

                                ? ""

                                : categoria.nome();
                    }

                    @Override
                    public CategoriaDTO fromString(
                            String texto) {

                        return null;
                    }
                }
        );

        categoriaSubcategoriasCombo.getSelectionModel()

                .selectedItemProperty()

                .addListener(

                        (observable, anterior, selecionada) -> {

                            if (selecionada != null) {

                                recarregarSubcategorias(
                                        selecionada
                                );

                            } else {

                                tabelaSubcategorias
                                        .getItems()
                                        .clear();
                            }
                        }
                );
    }

    /**
     * Consulta todos os registos existentes na API.
     */
    @FXML
    private void recarregarRegistos() {

        executar(

                "A carregar os registos...",

                avisoRegistos,

                () -> api.listar(
                        "/registos",
                        RegistoDTO.class
                ),

                registos -> {

                    tabelaRegistos.setItems(

                            FXCollections.observableArrayList(
                                    registos
                            )
                    );

                    avisoRegistos.setText(

                            registos.size()
                            + " registos encontrados."
                    );
                }
        );
    }

    /**
     * Consulta as categorias existentes na API.
     */
    @FXML
    private void recarregarCategorias() {

        executar(

                "A carregar as categorias...",

                avisoCategorias,

                () -> api.listar(
                        "/categorias",
                        CategoriaDTO.class
                ),

                categorias -> {

                    CategoriaDTO selecionada =
                            categoriaSubcategoriasCombo
                                    .getValue();

                    tabelaCategorias.setItems(

                            FXCollections.observableArrayList(
                                    categorias
                            )
                    );

                    categoriaSubcategoriasCombo.setItems(

                            FXCollections.observableArrayList(
                                    categorias
                            )
                    );

                    avisoCategorias.setText(

                            categorias.size()
                            + " categorias encontradas."
                    );

                    if (selecionada != null) {

                        categorias.stream()

                                .filter(c ->

                                        c.id().equals(
                                                selecionada.id()
                                        )
                                )

                                .findFirst()

                                .ifPresentOrElse(

                                        categoriaSubcategoriasCombo
                                                .getSelectionModel()
                                                ::select,

                                        () -> {

                                            if (!categorias.isEmpty()) {

                                                categoriaSubcategoriasCombo
                                                        .getSelectionModel()
                                                        .selectFirst();

                                            } else {

                                                tabelaSubcategorias
                                                        .getItems()
                                                        .clear();
                                            }
                                        }
                                );

                    } else if (!categorias.isEmpty()) {

                        categoriaSubcategoriasCombo
                                .getSelectionModel()
                                .selectFirst();

                    } else {

                        tabelaSubcategorias
                                .getItems()
                                .clear();
                    }
                }
        );
    }

    /**
     * Consulta as subcategorias associadas a uma categoria.
     * @param categoria categoria selecionada
     */
    private void recarregarSubcategorias(
            CategoriaDTO categoria) {

        executar(

                "A carregar as subcategorias...",

                avisoSubcategorias,

                () -> api.listar(

                        "/subcategorias/categoria/"
                        + categoria.id(),

                        SubCategoriaDTO.class
                ),

                subcategorias -> {

                    tabelaSubcategorias.setItems(

                            FXCollections.observableArrayList(
                                    subcategorias
                            )
                    );

                    avisoSubcategorias.setText(

                            subcategorias.size()
                            + " subcategorias encontradas."
                    );
                }
        );
    }

    /**
     * Cria uma nova categoria de objetos.
     */
    @FXML
    private void criarCategoria() {

        String nome = nomeCategoriaField
                .getText()
                .strip();

        if (nome.isBlank()) {

            avisoCategorias.setText(
                    "Indica o nome da categoria."
            );

            nomeCategoriaField.requestFocus();

            return;
        }

        CategoriaDTO pedido = new CategoriaDTO(
                null,
                nome
        );

        executar(

                "A criar a categoria...",

                avisoCategorias,

                () -> api.post(

                        "/categorias",

                        pedido,

                        CategoriaDTO.class
                ),

                criada -> {

                    nomeCategoriaField.clear();

                    avisoCategorias.setText(

                            "Categoria "
                            + criada.nome()
                            + " criada."
                    );

                    recarregarCategorias();
                }
        );
    }

    /**
     * Elimina a categoria selecionada.
     */
    @FXML
    private void eliminarCategoria() {

        CategoriaDTO selecionada = tabelaCategorias

                .getSelectionModel()

                .getSelectedItem();

        if (selecionada == null) {

            avisoCategorias.setText(
                    "Seleciona uma categoria para eliminar."
            );

            return;
        }

        if (!confirmar(

                "Eliminar categoria",

                "Queres eliminar a categoria "
                + selecionada.nome() + "?"

        )) {

            return;
        }

        executar(

                "A eliminar a categoria...",

                avisoCategorias,

                () -> {

                    api.delete(

                            "/categorias/"
                            + selecionada.id()
                    );

                    return true;
                },

                resultado -> {

                    avisoCategorias.setText(
                            "Categoria eliminada."
                    );

                    recarregarCategorias();
                }
        );
    }

    /**
     * Cria uma subcategoria associada à categoria selecionada.
     */
    @FXML
    private void criarSubcategoria() {

        CategoriaDTO categoria =
                categoriaSubcategoriasCombo.getValue();

        String nome = nomeSubcategoriaField
                .getText()
                .strip();

        if (categoria == null) {

            avisoSubcategorias.setText(
                    "Cria ou seleciona primeiro uma categoria."
            );

            return;
        }

        if (nome.isBlank()) {

            avisoSubcategorias.setText(
                    "Indica o nome da subcategoria."
            );

            nomeSubcategoriaField.requestFocus();

            return;
        }

        SubCategoriaDTO pedido =
                new SubCategoriaDTO(

                        null,

                        nome,

                        categoria.id()
                );

        executar(

                "A criar a subcategoria...",

                avisoSubcategorias,

                () -> api.post(

                        "/subcategorias/categoria/"
                        + categoria.id(),

                        pedido,

                        SubCategoriaDTO.class
                ),

                criada -> {

                    nomeSubcategoriaField.clear();

                    avisoSubcategorias.setText(

                            "Subcategoria "
                            + criada.nome()
                            + " criada."
                    );

                    recarregarSubcategorias(categoria);
                }
        );
    }

    /**
     * Elimina a subcategoria selecionada.
     */
    @FXML
    private void eliminarSubcategoria() {

        CategoriaDTO categoria =
                categoriaSubcategoriasCombo.getValue();

        SubCategoriaDTO selecionada =
                tabelaSubcategorias

                        .getSelectionModel()

                        .getSelectedItem();

        if (categoria == null || selecionada == null) {

            avisoSubcategorias.setText(
                    "Seleciona uma subcategoria para eliminar."
            );

            return;
        }

        if (!confirmar(

                "Eliminar subcategoria",

                "Queres eliminar a subcategoria "
                + selecionada.nome() + "?"

        )) {

            return;
        }

        executar(

                "A eliminar a subcategoria...",

                avisoSubcategorias,

                () -> {

                    api.delete(

                            "/subcategorias/"

                            + selecionada.id()

                            + "/categoria/"

                            + categoria.id()
                    );

                    return true;
                },

                resultado -> {

                    avisoSubcategorias.setText(
                            "Subcategoria eliminada."
                    );

                    recarregarSubcategorias(categoria);
                }
        );
    }

    /**
     * Executa pedidos à API em segundo plano.
     * @param mensagemDurantePedido mensagem apresentada
     * @param aviso campo de informação
     * @param operacao operação a executar
     * @param aoConcluir ação realizada após o sucesso
     */
    private <T> void executar(

            String mensagemDurantePedido,

            Label aviso,

            Callable<T> operacao,

            Consumer<T> aoConcluir) {

        aviso.setText(mensagemDurantePedido);

        painel.setDisable(true);

        Task<T> tarefa = new Task<>() {

            @Override
            protected T call() throws Exception {

                return operacao.call();
            }
        };

        tarefa.setOnSucceeded(evento -> {

            painel.setDisable(false);

            aviso.setText("");

            aoConcluir.accept(tarefa.getValue());
        });

        tarefa.setOnFailed(evento -> {

            painel.setDisable(false);

            Throwable erro = tarefa.getException();

            String mensagem = erro == null

                    ? "O pedido falhou."

                    : erro.getMessage();

            aviso.setText(
                    "Não foi possível concluir o pedido."
            );

            mostrarErro(mensagem);
        });

        Thread.startVirtualThread(tarefa);
    }

    /**
     * Apresenta uma janela de confirmação.
     * @param titulo título da janela
     * @param mensagem mensagem apresentada
     * @return true caso o administrador confirme
     */
    private boolean confirmar(
            String titulo,
            String mensagem) {

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alerta.initOwner(
                painel.getScene().getWindow()
        );

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensagem);

        aplicarEstilos(alerta);

        return alerta.showAndWait()

                .filter(resposta ->
                        resposta == ButtonType.OK)

                .isPresent();
    }

    /**
     * Apresenta uma mensagem de erro.
     * @param mensagem descrição do erro
     */
    private void mostrarErro(String mensagem) {

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        if (painel.getScene() != null) {

            alerta.initOwner(
                    painel.getScene().getWindow()
            );
        }

        alerta.setTitle("Erro na operação");

        alerta.setHeaderText(
                "A API não concluiu o pedido."
        );

        alerta.setContentText(

                mensagem == null || mensagem.isBlank()

                ? "Verifica a ligação à API e tenta novamente."

                : mensagem
        );

        aplicarEstilos(alerta);

        alerta.showAndWait();
    }

    /**
     * Aplica os estilos CSS às janelas de aviso.
     * @param alerta janela de aviso
     */
    private void aplicarEstilos(Alert alerta) {

        URL css = getClass().getResource("/styles.css");

        if (css != null) {

            alerta.getDialogPane()

                    .getStylesheets()

=======
    @FXML private VBox painel;

    @FXML private TableView<RegistoDTO> tabelaRegistos;
    @FXML private TableColumn<RegistoDTO, Long> colunaRegistoId;
    @FXML private TableColumn<RegistoDTO, String> colunaRegistoTitulo;
    @FXML private TableColumn<RegistoDTO, String> colunaRegistoEstado;
    @FXML private TableColumn<RegistoDTO, String> colunaRegistoLocal;
    @FXML private TableColumn<RegistoDTO, String> colunaRegistoData;

    @FXML private TableView<CategoriaDTO> tabelaCategorias;
    @FXML private TableColumn<CategoriaDTO, Long> colunaCategoriaId;
    @FXML private TableColumn<CategoriaDTO, String> colunaCategoriaNome;
    @FXML private TextField nomeCategoriaField;
    @FXML private Button criarCategoriaButton;
    @FXML private Button eliminarCategoriaButton;

    @FXML private ComboBox<CategoriaDTO> categoriaSubcategoriasCombo;
    @FXML private TableView<SubCategoriaDTO> tabelaSubcategorias;
    @FXML private TableColumn<SubCategoriaDTO, Long> colunaSubcategoriaId;
    @FXML private TableColumn<SubCategoriaDTO, String> colunaSubcategoriaNome;
    @FXML private TextField nomeSubcategoriaField;
    @FXML private Button criarSubcategoriaButton;
    @FXML private Button eliminarSubcategoriaButton;

    @FXML private Label avisoRegistos;
    @FXML private Label avisoCategorias;
    @FXML private Label avisoSubcategorias;

    private final ApiService api = new ApiService();

    @FXML
    private void initialize() {
        configurarColunas();
        configurarCategorias();

        recarregarRegistos();
        recarregarCategorias();
    }

    private void configurarColunas() {
        colunaRegistoId.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        colunaRegistoTitulo.setCellValueFactory(
                new PropertyValueFactory<>("titulo"));
        colunaRegistoEstado.setCellValueFactory(
                celula -> javafx.beans.binding.Bindings.createStringBinding(
                        () -> celula.getValue().estado() == null
                                ? ""
                                : celula.getValue().estado().name()));
        colunaRegistoLocal.setCellValueFactory(
                new PropertyValueFactory<>("local"));
        colunaRegistoData.setCellValueFactory(
                celula -> javafx.beans.binding.Bindings.createStringBinding(
                        () -> celula.getValue().data() == null
                                ? ""
                                : celula.getValue().data().toString()));

        colunaCategoriaId.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        colunaCategoriaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome"));

        colunaSubcategoriaId.setCellValueFactory(
                new PropertyValueFactory<>("id"));
        colunaSubcategoriaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome"));
    }

    private void configurarCategorias() {
        categoriaSubcategoriasCombo.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(CategoriaDTO categoria) {
                        return categoria == null ? "" : categoria.nome();
                    }

                    @Override
                    public CategoriaDTO fromString(String texto) {
                        return null;
                    }
                });

        categoriaSubcategoriasCombo.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, selecionada) -> {
                    if (selecionada != null) {
                        recarregarSubcategorias(selecionada);
                    } else {
                        tabelaSubcategorias.getItems().clear();
                    }
                });
    }

    @FXML
    private void recarregarRegistos() {
        executar(
                "A carregar os registos…",
                avisoRegistos,
                () -> api.listar("/registos", RegistoDTO.class),
                registos -> tabelaRegistos.setItems(
                        FXCollections.observableArrayList(registos)));
    }

    @FXML
    private void recarregarCategorias() {
        executar(
                "A carregar as categorias…",
                avisoCategorias,
                () -> api.listar("/categorias", CategoriaDTO.class),
                categorias -> {
                    CategoriaDTO selecionada =
                            categoriaSubcategoriasCombo.getValue();

                    tabelaCategorias.setItems(
                            FXCollections.observableArrayList(categorias));

                    categoriaSubcategoriasCombo.setItems(
                            FXCollections.observableArrayList(categorias));

                    if (selecionada != null) {
                        categorias.stream()
                                .filter(c -> c.id().equals(selecionada.id()))
                                .findFirst()
                                .ifPresentOrElse(
                                        categoriaSubcategoriasCombo
                                                .getSelectionModel()::select,
                                        () -> {
                                            if (!categorias.isEmpty()) {
                                                categoriaSubcategoriasCombo
                                                        .getSelectionModel()
                                                        .selectFirst();
                                            } else {
                                                tabelaSubcategorias
                                                        .getItems().clear();
                                            }
                                        });
                    } else if (!categorias.isEmpty()) {
                        categoriaSubcategoriasCombo
                                .getSelectionModel().selectFirst();
                    } else {
                        tabelaSubcategorias.getItems().clear();
                    }
                });
    }

    private void recarregarSubcategorias(CategoriaDTO categoria) {
        executar(
                "A carregar as subcategorias…",
                avisoSubcategorias,
                () -> api.listar(
                        "/subcategorias/categoria/" + categoria.id(),
                        SubCategoriaDTO.class),
                subcategorias -> tabelaSubcategorias.setItems(
                        FXCollections.observableArrayList(subcategorias)));
    }

    @FXML
    private void criarCategoria() {
        String nome = nomeCategoriaField.getText().strip();

        if (nome.isBlank()) {
            avisoCategorias.setText("Indica o nome da categoria.");
            nomeCategoriaField.requestFocus();
            return;
        }

        CategoriaDTO pedido = new CategoriaDTO(null, nome);

        executar(
                "A criar a categoria…",
                avisoCategorias,
                () -> api.post("/categorias", pedido, CategoriaDTO.class),
                criada -> {
                    nomeCategoriaField.clear();
                    avisoCategorias.setText(
                            "Categoria \"" + criada.nome() + "\" criada.");
                    recarregarCategorias();
                });
    }

    @FXML
    private void eliminarCategoria() {
        CategoriaDTO selecionada =
                tabelaCategorias.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            avisoCategorias.setText("Seleciona uma categoria para eliminar.");
            return;
        }

        if (!confirmar(
                "Eliminar categoria",
                "Queres eliminar a categoria \"" + selecionada.nome() + "\"?")) {
            return;
        }

        executar(
                "A eliminar a categoria…",
                avisoCategorias,
                () -> {
                    api.delete("/categorias/" + selecionada.id());
                    return null;
                },
                resultado -> {
                    avisoCategorias.setText("Categoria eliminada.");
                    recarregarCategorias();
                });
    }

    @FXML
    private void criarSubcategoria() {
        CategoriaDTO categoria =
                categoriaSubcategoriasCombo.getValue();
        String nome = nomeSubcategoriaField.getText().strip();

        if (categoria == null) {
            avisoSubcategorias.setText(
                    "Cria ou seleciona primeiro uma categoria.");
            return;
        }

        if (nome.isBlank()) {
            avisoSubcategorias.setText("Indica o nome da subcategoria.");
            nomeSubcategoriaField.requestFocus();
            return;
        }

        SubCategoriaDTO pedido =
                new SubCategoriaDTO(null, nome, categoria.id());

        executar(
                "A criar a subcategoria…",
                avisoSubcategorias,
                () -> api.post(
                        "/subcategorias/categoria/" + categoria.id(),
                        pedido,
                        SubCategoriaDTO.class),
                criada -> {
                    nomeSubcategoriaField.clear();
                    avisoSubcategorias.setText(
                            "Subcategoria \"" + criada.nome() + "\" criada.");
                    recarregarSubcategorias(categoria);
                });
    }

    @FXML
    private void eliminarSubcategoria() {
        CategoriaDTO categoria =
                categoriaSubcategoriasCombo.getValue();
        SubCategoriaDTO selecionada =
                tabelaSubcategorias.getSelectionModel().getSelectedItem();

        if (categoria == null || selecionada == null) {
            avisoSubcategorias.setText(
                    "Seleciona uma subcategoria para eliminar.");
            return;
        }

        if (!confirmar(
                "Eliminar subcategoria",
                "Queres eliminar a subcategoria \""
                        + selecionada.nome() + "\"?")) {
            return;
        }

        executar(
                "A eliminar a subcategoria…",
                avisoSubcategorias,
                () -> {
                    api.delete("/subcategorias/"
                            + selecionada.id()
                            + "/categoria/"
                            + categoria.id());
                    return null;
                },
                resultado -> {
                    avisoSubcategorias.setText("Subcategoria eliminada.");
                    recarregarSubcategorias(categoria);
                });
    }

    private <T> void executar(
            String mensagemDurantePedido,
            Label aviso,
            Callable<T> operacao,
            Consumer<T> aoConcluir) {

        aviso.setText(mensagemDurantePedido);
        painel.setDisable(true);

        Task<T> tarefa = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operacao.call();
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            aoConcluir.accept(tarefa.getValue());
        });

        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);

            Throwable erro = tarefa.getException();
            String mensagem = erro == null
                    ? "O pedido falhou."
                    : erro.getMessage();

            aviso.setText("Não foi possível concluir o pedido.");
            mostrarErro(mensagem);
        });

        Thread.startVirtualThread(tarefa);
    }

    private boolean confirmar(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.initOwner(painel.getScene().getWindow());
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        aplicarEstilos(alerta);

        return alerta.showAndWait()
                .filter(resposta ->
                        resposta == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.initOwner(painel.getScene().getWindow());
        alerta.setTitle("Erro na operação");
        alerta.setHeaderText("A API não concluiu o pedido.");
        alerta.setContentText(
                mensagem == null || mensagem.isBlank()
                        ? "Verifica a ligação à API e tenta novamente."
                        : mensagem);
        aplicarEstilos(alerta);
        alerta.showAndWait();
    }

    private void aplicarEstilos(Alert alerta) {
        URL css = getClass().getResource("/styles.css");

        if (css != null) {
            alerta.getDialogPane()
                    .getStylesheets()
>>>>>>> refs/remotes/origin/main
                    .add(css.toExternalForm());
        }
    }
}