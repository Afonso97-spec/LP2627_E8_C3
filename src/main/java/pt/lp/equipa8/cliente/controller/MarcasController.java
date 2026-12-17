package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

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

import pt.lp.equipa8.cliente.dto.MarcaDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.service.MarcaService;
import pt.lp.equipa8.cliente.service.ApiService;
/**
 * Controla a listagem e as operações das marcas (US15, US16 e US17)
 * e mostra os registos de cada marca (relação 1:N Marca - Registo).
 *
 * @author João Lima (53779)
 */
public class MarcasController {

    /** Painel principal. */
    @FXML
    private VBox painel;

    /** Campo de pesquisa. */
    @FXML
    private TextField pesquisa;

    /** Tabela das marcas. */
    @FXML
    private TableView<MarcaDTO> tabela;

    /** Coluna do ID. */
    @FXML
    private TableColumn<MarcaDTO, Long> id;

    /** Coluna do nome. */
    @FXML
    private TableColumn<MarcaDTO, String> nome;

    /** Coluna do número de registos. */
    @FXML
    private TableColumn<MarcaDTO, Integer> registos;

    /** Marca selecionada no painel lateral. */
    @FXML
    private Label marcaEscolhida;

    /** Tabela dos registos da marca. */
    @FXML
    private TableView<RegistoDTO> tabelaRegistos;

    /** Coluna do ID do registo. */
    @FXML
    private TableColumn<RegistoDTO, Long> registoId;

    /** Coluna do objeto. */
    @FXML
    private TableColumn<RegistoDTO, String> registoObjeto;

    /** Coluna do estado. */
    @FXML
    private TableColumn<RegistoDTO, String> registoEstado;

    /** Detalhe da marca selecionada. */
    @FXML
    private Label detalhe;

    /** Mensagens para o utilizador. */
    @FXML
    private Label aviso;

    /** Contador de marcas. */
    @FXML
    private Label total;

    /** Botão Editar. */
    @FXML
    private Button editar;

    /** Botão Eliminar. */
    @FXML
    private Button eliminar;
    
    /** Botão Nova marca. */
    @FXML
    private Button novaMarca;

    /** Serviço das marcas. */
    private final MarcaService service = new MarcaService();

    /** Todas as marcas. */
    private final ObservableList<MarcaDTO> todas =
            FXCollections.observableArrayList();

    /** Marcas visíveis depois da pesquisa. */
    private final FilteredList<MarcaDTO> visiveis =
            new FilteredList<>(todas);

    /** Todos os registos, para filtrar os da marca selecionada. */
    private List<RegistoDTO> todosRegistos = List.of();

    /** Resultado do carregamento: marcas e registos. */
    private record Dados(List<MarcaDTO> marcas, List<RegistoDTO> registos) {}

    /**
     * Inicializa a página das marcas e configura as permissões.
     */
    @FXML
    private void initialize() {

        if (!ApiService.atual().perfil().administrador()) {

            for (Button botao :
                    List.of(novaMarca, editar, eliminar)) {

                botao.setVisible(false);

                botao.setManaged(false);
            }
        }

        id.setCellValueFactory(c ->

                new ReadOnlyObjectWrapper<>(
                        c.getValue().id()
                ));

        nome.setCellValueFactory(c ->

                new ReadOnlyStringWrapper(
                        c.getValue().nome()
                ));

        registos.setCellValueFactory(c ->

                new ReadOnlyObjectWrapper<>(
                        c.getValue().totalRegistos()
                ));

        SortedList<MarcaDTO> ordenadas =
                new SortedList<>(visiveis);

        ordenadas.comparatorProperty().bind(
                tabela.comparatorProperty()
        );

        tabela.setItems(ordenadas);

        tabela.setPlaceholder(
                new Label("Sem marcas para apresentar.")
        );

        registoId.setCellValueFactory(c ->

                new ReadOnlyObjectWrapper<>(
                        c.getValue().id()
                ));

        registoObjeto.setCellValueFactory(c ->

                new ReadOnlyStringWrapper(
                        c.getValue().titulo()
                ));

        registoEstado.setCellValueFactory(c ->

                new ReadOnlyStringWrapper(
                        c.getValue().estado().name()
                ));

        configurarEstados();

        tabelaRegistos.setPlaceholder(
                new Label("Sem registos.")
        );

        var selecao = tabela.getSelectionModel()
                .selectedItemProperty();

        editar.disableProperty().bind(
                selecao.isNull()
        );

        eliminar.disableProperty().bind(
                selecao.isNull()
        );

        selecao.addListener(

                (obs, antiga, marca) ->
                        mostrarRegistos(marca)
        );

        pesquisa.textProperty().addListener(

                (o, a, b) -> filtrar()
        );

        recarregar();
    }

    /**
     * Mostra os estados com as mesmas etiquetas dos registos:
     * Perdido a laranja e Encontrado a verde.
     */
    private void configurarEstados() {

        registoEstado.setCellFactory(coluna -> new TableCell<RegistoDTO, String>() {

            private final Label etiqueta = new Label();

            @Override
            protected void updateItem(String valor, boolean vazio) {

                super.updateItem(valor, vazio);

                setText(null);

                if (vazio || valor == null) {

                    setGraphic(null);

                    return;

                }

                boolean perdido = "PERDIDO".equals(valor);

                etiqueta.setText(perdido ? "Perdido" : "Encontrado");

                etiqueta.getStyleClass().setAll(
                        "label", "etiqueta", perdido ? "perdido" : "encontrado");

                setGraphic(etiqueta);

            }

        });

    }

    /**
     * Carrega as marcas e os registos da API (GET /marcas e GET /registos),
     * mantendo a marca que estava selecionada.
     */
    @FXML
    private void recarregar() {

        carregar(idSelecionado(), "");

    }

    /**
     * Carrega as marcas e os registos da API.
     *
     * @param selecionada id da marca a selecionar no fim, ou null
     * @param mensagem mensagem a mostrar quando o carregamento terminar
     */
    private void carregar(Long selecionada, String mensagem) {

        Pedido.executar(

                painel,

                aviso,

                () -> new Dados(service.listarMarcas(), service.listarRegistos()),

                dados -> {

                    todosRegistos = dados.registos();

                    todas.setAll(dados.marcas());

                    filtrar();

                    selecionar(selecionada);

                    aviso.setText(mensagem);

                }

        );

    }

    /**
     * Pesquisa as marcas por ID ou nome.
     */
    private void filtrar() {

        String termo = normalizar(pesquisa.getText().strip());

        visiveis.setPredicate(m ->

                termo.isEmpty()

                || termo.equals(m.id().toString())

                || normalizar(m.nome()).contains(termo)

        );

        total.setText(visiveis.size() + " de " + todas.size());

    }

    /**
     * Mostra os registos que usam a marca selecionada (1:N).
     *
     * @param marca marca selecionada ou null
     */
    private void mostrarRegistos(MarcaDTO marca) {

        if (marca == null) {

            detalhe.setText("");

            marcaEscolhida.setText("Seleciona uma marca na tabela.");

            tabelaRegistos.getItems().clear();

            return;

        }

        List<RegistoDTO> daMarca = todosRegistos.stream()
                .filter(r -> marca.id().equals(r.marcaId()))
                .toList();

        tabelaRegistos.getItems().setAll(daMarca);

        marcaEscolhida.setText(marca.nome() + " · " + plural(daMarca.size()));

        detalhe.setText("#" + marca.id() + " · " + marca.nome());

    }

    /**
     * US17 - Abre o formulário para criar uma marca.
     */
    @FXML
    private void nova() {

        abrir(null);

    }

    /**
     * US16 - Abre a marca selecionada para edição.
     */
    @FXML
    private void editar() {

        MarcaDTO marca = tabela.getSelectionModel().getSelectedItem();

        if (marca != null) {

            abrir(marca);

        }

    }

    /**
     * Abre o formulário de criação ou edição numa janela modal.
     *
     * @param original marca selecionada ou null para criar
     */
    private void abrir(MarcaDTO original) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/formularioMarca.fxml"));

            Stage janela = new Stage();

            janela.initOwner(painel.getScene().getWindow());

            janela.initModality(Modality.WINDOW_MODAL);

            janela.setTitle(original == null
                    ? "Nova marca"
                    : "Editar marca #" + original.id());

            janela.setScene(new Scene(loader.load()));

            FormularioMarcaController form = loader.getController();

            form.preparar(

                    janela,

                    original,

                    todas,

                    service,

                    guardada -> {

                        janela.close();

                        pesquisa.clear();

                        // Volta a carregar para atualizar a lista e as contagens

                        carregar(guardada.id(), "Marca #" + guardada.id() + " guardada.");

                    }

            );

            janela.show();

        } catch (IOException e) {

            aviso.setText("Falha ao abrir o formulário. " + e.getMessage());

        }

    }

    /**
     * US15 - Elimina a marca selecionada, depois de confirmação.
     * Uma marca com registos não pode ser eliminada.
     */
    @FXML
    private void eliminar() {

        MarcaDTO marca = tabela.getSelectionModel().getSelectedItem();

        if (marca == null) {

            return;

        }

        // Validação no cliente: a API também recusa (409)

        if (marca.totalRegistos() > 0) {

            aviso.setText("Não é possível eliminar " + marca.nome()
                    + ": está associada a " + plural(marca.totalRegistos()) + ".");

            return;

        }

        ButtonType botaoEliminar =
                new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);

        ButtonType botaoCancelar =
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Esta operação não pode ser desfeita.",
                botaoEliminar, botaoCancelar);

        confirmacao.initOwner(painel.getScene().getWindow());

        confirmacao.setTitle("Confirmar eliminação");

        confirmacao.setHeaderText("Eliminar a marca #" + marca.id()
                + " — " + marca.nome() + "?");

        // Só envia o pedido se o utilizador escolher Eliminar

        if (confirmacao.showAndWait().orElse(botaoCancelar) != botaoEliminar) {

            return;

        }

        Pedido.executar(

                painel,

                aviso,

                () -> {

                    service.eliminarMarca(marca.id());

                    return marca;

                },

                removida -> {

                    todas.remove(removida);

                    filtrar();

                    aviso.setText("Marca #" + removida.id() + " eliminada.");

                }

        );

    }

    /**
     * Seleciona na tabela a marca com o id indicado.
     *
     * @param idMarca id da marca ou null
     */
    private void selecionar(Long idMarca) {

        if (idMarca == null) {

            return;

        }

        for (MarcaDTO m : tabela.getItems()) {

            if (m.id().equals(idMarca)) {

                tabela.getSelectionModel().select(m);

                tabela.scrollTo(m);

                return;

            }

        }

    }

    /**
     * Id da marca selecionada.
     *
     * @return id ou null se não houver seleção
     */
    private Long idSelecionado() {

        MarcaDTO m = tabela.getSelectionModel().getSelectedItem();

        return m == null ? null : m.id();

    }

    /**
     * Texto "1 registo" ou "N registos".
     *
     * @param n quantidade
     * @return texto no singular ou no plural
     */
    private String plural(int n) {

        return n + (n == 1 ? " registo" : " registos");

    }

    /**
     * Normaliza o texto (sem acentos e em minúsculas) para a pesquisa.
     *
     * @param texto texto original
     * @return texto normalizado
     */
    private String normalizar(String texto) {

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);

    }

}