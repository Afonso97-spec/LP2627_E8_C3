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
import javafx.stage.Screen;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.model.Estado;
import pt.lp.equipa8.cliente.service.ApiService;
import pt.lp.equipa8.cliente.service.RegistoService;

public class FormularioRegistoController {

    @FXML private VBox painel;

    @FXML private Label cabecalho;

    @FXML private Label aviso;

    @FXML private TextField utilizador;

    @FXML private TextField titulo;

    @FXML private TextField local;

    @FXML private TextField hora;

    @FXML private TextArea descricao;

    @FXML private DatePicker data;

    @FXML private ComboBox<OpcaoRegisto> categoria;

    @FXML private ComboBox<OpcaoRegisto> subcategoria;

    @FXML private ComboBox<OpcaoRegisto> marca;

    @FXML private ComboBox<Estado> estado;

    @FXML private Button guardar;

    private static final OpcaoRegisto SEM_MARCA =
            new OpcaoRegisto(0L, "Sem Marca");

    private RegistoService service;

    private RegistoDTO original;

    private Consumer<RegistoDTO> sucesso;

    private record Listas(
            List<OpcaoRegisto> categorias,
            List<OpcaoRegisto> marcas
    ) {
    }

    /**
     * Configura a apresentação das marcas na ComboBox.
     * Permite selecionar Sem Marca e deixar o campo em branco.
     */
    @FXML
    private void initialize() {

        // Configura as opções apresentadas na lista
        marca.setCellFactory(lista ->

                new ListCell<OpcaoRegisto>() {

                    @Override
                    protected void updateItem(
                            OpcaoRegisto item,
                            boolean vazio) {

                        super.updateItem(item, vazio);

                        setText(

                                vazio || item == null

                                ? null

                                : item.nome()
                        );
                    }
                }
        );

        // Deixa o campo em branco quando é selecionada Sem Marca
        marca.setButtonCell(

                new ListCell<OpcaoRegisto>() {

                    @Override
                    protected void updateItem(
                            OpcaoRegisto item,
                            boolean vazio) {

                        super.updateItem(item, vazio);

                        setText(

                                vazio
                                || item == null
                                || item == SEM_MARCA

                                ? null

                                : item.nome()
                        );
                    }
                }
        );
    }

    /**
     * Prepara o formulário de criação ou edição.
     * @param janela janela do formulário
     * @param r registo original
     * @param servico serviço de registos
     * @param aoGuardar ação realizada após guardar
     */
    void preparar(
            Stage janela,
            RegistoDTO r,
            RegistoService servico,
            Consumer<RegistoDTO> aoGuardar) {

        original = r;

        service = servico;

        sucesso = aoGuardar;

        // Obtém a janela principal
        var principal = janela.getOwner();

        // Identifica o monitor onde está a aplicação
        var ecra = Screen.getScreensForRectangle(

                principal.getX() + principal.getWidth() / 2,

                principal.getY() + principal.getHeight() / 2,

                1,

                1
        )
        .stream()
        .findFirst()
        .orElse(Screen.getPrimary());

        // Obtém a área disponível, excluindo a barra de tarefas
        var area = ecra.getVisualBounds();

        // Ajusta automaticamente o tamanho e centra a janela
        janela.setOnShown(evento -> {

            double largura = Math.min(
                    janela.getWidth(),
                    area.getWidth() - 24
            );

            double altura = Math.min(
                    janela.getHeight(),
                    area.getHeight() - 24
            );

            janela.setWidth(largura);

            janela.setHeight(altura);

            janela.setX(
                    area.getMinX()
                    + (area.getWidth() - largura) / 2
            );

            janela.setY(
                    area.getMinY()
                    + (area.getHeight() - altura) / 2
            );
        });

        janela.setOnCloseRequest(e -> {

            if (painel.isDisabled()) {

                e.consume();
            }
        });

        // Obtém a conta autenticada
        var conta = ApiService.atual().perfil();

        estado.getItems().setAll(Estado.values());

        estado.setValue(

                r != null
                ? r.estado()

                : conta.administrador()
                        ? Estado.ENCONTRADO
                        : Estado.PERDIDO
        );

        // Configura as permissões do utilizador
        if (!conta.administrador()) {

            estado.setDisable(true);

            utilizador.setText(
                    Long.toString(conta.codigo())
            );

            utilizador.setEditable(false);
        }

        data.setValue(
                r == null ? LocalDate.now() : r.data()
        );

        // Preenche os campos durante a edição
        if (r != null) {

            cabecalho.setText(
                    "Editar registo #" + r.id()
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

                    // Adiciona Sem Marca como primeira opção
                    marca.getItems().setAll(SEM_MARCA);

                    // Adiciona as marcas existentes na API
                    marca.getItems().addAll(listas.marcas());

                    // Deixa a marca em branco inicialmente
                    marca.setValue(SEM_MARCA);

                    if (listas.categorias().isEmpty()) {

                        aviso.setText(
                                "Ainda não existem categorias."
                        );
                    }

                    // Recupera os dados originais do registo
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
     * Seleciona uma opção através do seu identificador.
     * @param caixa ComboBox a preencher
     * @param id identificador da opção
     */
    private void selecionar(
            ComboBox<OpcaoRegisto> caixa,
            Long id) {

        caixa.getItems()

                .stream()

                .filter(op -> Objects.equals(op.id(), id))

                .findFirst()

                .ifPresent(caixa::setValue);
    }

    /**
     * Carrega as subcategorias da categoria selecionada.
     * @param cat categoria selecionada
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
     * Fecha o formulário sem guardar.
     */
    @FXML
    private void cancelar() {

        painel.getScene().getWindow().hide();
    }

    /**
     * Guarda um novo registo ou atualiza um existente.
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

                    // Envia null quando não existe marca associada
                    marca.getValue() == null
                            || marca.getValue() == SEM_MARCA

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

                            ? service.criarRegisto(dto)

                            : service.atualizarRegisto(
                                    original,
                                    dto
                            ),

                    sucesso
            );

        } catch (DateTimeException e) {

            aviso.setText(
                    "Hora inválida. Usa HH:mm ou HH:mm:ss."
            );

        } catch (IllegalArgumentException e) {

            aviso.setText(e.getMessage());
        }
    }
}