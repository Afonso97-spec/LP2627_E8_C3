package pt.lp.equipa8.cliente.controller;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.model.Estado;
import pt.lp.equipa8.cliente.service.RegistoService;

/**
 * Controla o formulário de criação e edição dos registos.
 */
public class FormularioRegistoController {

    @FXML
    private VBox painel;

    @FXML
    private VBox blocoAdmin;

    @FXML
    private Label cabecalho;

    @FXML
    private Label aviso;

    @FXML
    private TextField utilizador;

    @FXML
    private TextField titulo;

    @FXML
    private TextField local;

    @FXML
    private TextField hora;

    @FXML
    private TextField funcionario;

    @FXML
    private TextArea descricao;

    @FXML
    private DatePicker data;

    @FXML
    private ComboBox<OpcaoRegisto> categoria;

    @FXML
    private ComboBox<OpcaoRegisto> subcategoria;

    @FXML
    private ComboBox<OpcaoRegisto> marca;

    @FXML
    private ComboBox<Estado> estado;

    @FXML
    private Button guardar;

    private RegistoService service;

    private RegistoDTO original;

    private Consumer<RegistoDTO> sucesso;

    /** Primeira opção da lista das marcas: o registo fica sem marca. */
    private static final OpcaoRegisto SEM_MARCA = new OpcaoRegisto(0, "Sem marca");

    private record Listas(

            List<OpcaoRegisto> categorias,

            List<OpcaoRegisto> marcas

    ) {}

    /**
     * Prepara o formulário para criação ou edição.
     *
     * @param janela
     * @param r
     * @param servico
     * @param aoGuardar
     */
    void preparar(Stage janela,
                  RegistoDTO r,
                  RegistoService servico,
                  Consumer<RegistoDTO> aoGuardar) {

        original = r;

        service = servico;

        sucesso = aoGuardar;

        janela.setOnCloseRequest(e -> {

            if (painel.isDisabled()) {

                e.consume();

            }

        });

        estado.getItems().setAll(
                Estado.values()
        );

        estado.valueProperty().addListener((o, a, b) -> {

            boolean pedir = b == Estado.ENCONTRADO

                    && (original == null
                    || original.estado() != b);

            blocoAdmin.setVisible(pedir);

            funcionario.setDisable(!pedir);

        });

        estado.setValue(
                r == null ? Estado.PERDIDO : r.estado()
        );

        data.setValue(
                r == null ? LocalDate.now() : r.data()
        );

        if (r != null) {

            cabecalho.setText(
                    "Editar registo #" + r.id()
            );

            utilizador.setPromptText(
                    "Confirma o teu ID"
            );

            titulo.setText(r.titulo());

            descricao.setText(r.descricao());

            local.setText(r.local());

            hora.setText(

                    r.hora() == null

                    ? ""

                    : r.hora().toString()

            );

        }

        guardar.setDisable(true);

        categoria.valueProperty().addListener(

                (o, a, b) -> carregarSubcategorias(b)

        );

        Pedido.executar(

                painel,

                aviso,

                () -> new Listas(

                        service.categorias(),

                        service.marcas()

                ),

                listas -> {

                    categoria.getItems()
                            .setAll(listas.categorias());

                    // "Sem marca" fica em primeiro lugar e é a opção por defeito

                    marca.getItems().setAll(SEM_MARCA);

                    marca.getItems().addAll(listas.marcas());

                    marca.setValue(SEM_MARCA);

                    if (listas.categorias().isEmpty()) {

                        aviso.setText(
                                "Cria uma categoria antes de registar o objeto."
                        );

                    }

                    if (r != null) {

                        selecionar(marca, r.marcaId());

                        selecionar(
                                categoria,
                                r.categoriaId()
                        );

                    }

                }

        );

    }

    /**
     * Seleciona uma opção através do seu ID.
     *
     * @param caixa
     * @param id
     */
    private void selecionar(ComboBox<OpcaoRegisto> caixa,
                            Long id) {

        caixa.getItems()

                .stream()

                .filter(op -> Objects.equals(op.id(), id))

                .findFirst()

                .ifPresent(caixa::setValue);

    }

    /**
     * Carrega as subcategorias da categoria selecionada.
     *
     * @param cat
     */
    private void carregarSubcategorias(OpcaoRegisto cat) {

        subcategoria.setValue(null);

        subcategoria.getItems().clear();

        guardar.setDisable(true);

        if (cat == null) {

            return;

        }

        Pedido.executar(

                painel,

                aviso,

                () -> service.subcategorias(cat.id()),

                lista -> {

                    subcategoria.getItems().setAll(lista);

                    if (original != null

                            && Objects.equals(
                                    cat.id(),
                                    original.categoriaId()
                            )) {

                        selecionar(

                                subcategoria,

                                original.subcategoriaId()

                        );

                    }

                    guardar.setDisable(lista.isEmpty());

                    if (lista.isEmpty()) {

                        aviso.setText(
                                "Esta categoria ainda não tem subcategorias."
                        );

                    }

                }

        );

    }

    /**
     * Fecha o formulário sem guardar alterações.
     */
    @FXML
    private void cancelar() {

        painel.getScene().getWindow().hide();

    }

    /**
     * US01, US05 e US08 - Valida e guarda
     * os dados de um registo.
     */
    @FXML
    private void guardar() {

        try {

            long autor = Pedido.codigo(

                    utilizador.getText(),

                    "O ID de utilizador"

            );

            if (titulo.getText().isBlank()

                    || descricao.getText().isBlank()

                    || data.getValue() == null

                    || categoria.getValue() == null

                    || subcategoria.getValue() == null

                    || estado.getValue() == null) {

                throw new IllegalArgumentException(
                        "Preenche todos os campos assinalados com *."
                );

            }

            Long admin = blocoAdmin.isVisible()

                    ? Pedido.codigo(

                            funcionario.getText(),

                            "O código de funcionário"

                    )

                    : null;

            LocalTime tempo = hora.getText().isBlank()

                    ? null

                    : LocalTime.parse(
                            hora.getText().strip()
                    );

            RegistoDTO dto = new RegistoDTO(

                    original == null
                            ? null
                            : original.id(),

                    autor,

                    titulo.getText().strip(),

                    descricao.getText().strip(),

                    categoria.getValue().id(),

                    subcategoria.getValue().id(),

                    marca.getValue() == null || marca.getValue() == SEM_MARCA
                            ? null
                            : marca.getValue().id(),

                    local.getText() == null
                            ? ""
                            : local.getText().strip(),

                    data.getValue(),

                    tempo,

                    estado.getValue()

            );

            Pedido.executar(

                    painel,

                    aviso,

                    () -> original == null

                            ? service.criarRegisto(dto, admin)

                            : service.atualizarRegisto(
                                    original,
                                    dto,
                                    admin
                            ),

                    sucesso

            );

        } catch (DateTimeException e) {

            aviso.setText(
                    "Hora inválida. Usa HH:mm ou HH:mm:ss, por exemplo 09:30."
            );

        } catch (IllegalArgumentException e) {

            aviso.setText(e.getMessage());

        }

    }

}