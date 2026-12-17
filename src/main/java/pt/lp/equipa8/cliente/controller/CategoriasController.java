package pt.lp.equipa8.cliente.controller;

import java.io.IOException;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.lp.equipa8.cliente.dto.CategoriaDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.service.ApiService;

public class CategoriasController {
	
    @FXML private VBox painel;
    @FXML private TextField pesquisa;
    @FXML private Button nova;
    @FXML private TableView<CategoriaDTO> tabela;
    @FXML private TableColumn<CategoriaDTO, Long> id;
    @FXML private TableColumn<CategoriaDTO, String> nome;
    @FXML private Label selecionada;
    @FXML private TableView<RegistoDTO> tabelaRegistos;
    @FXML private TableColumn<RegistoDTO, Long> registoId;
    @FXML private TableColumn<RegistoDTO, String> registoObjeto;
    @FXML private TableColumn<RegistoDTO, String> registoEstado;
    @FXML private Label detalhe;
    @FXML private Label aviso;
    @FXML private Label total;
    @FXML private Button editar;
    @FXML private Button eliminar;

    private final ApiService api = ApiService.atual();
    private final ObservableList<CategoriaDTO> todas = FXCollections.observableArrayList();
    private final FilteredList<CategoriaDTO> visiveis = new FilteredList<>(todas);
    private List<RegistoDTO> todosRegistos = List.of();

    /**
     * Inicializa as funções e dados relacionados a categoria
     */
    @FXML private void initialize() {
    	
        id.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        nome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().nome()));
        registoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        registoObjeto.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().titulo()));
        registoEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().estado() == null ? "" : c.getValue().estado().name()));
        SortedList<CategoriaDTO> ordenadas = new SortedList<>(visiveis);
        ordenadas.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenadas);
        tabela.setPlaceholder(new Label("Sem categorias para apresentar."));
        tabelaRegistos.setPlaceholder(new Label("Sem registos."));
        editar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        eliminar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarRegistos(b));
        pesquisa.textProperty().addListener((o, a, b) -> filtrar());
        
        if (!api.perfil().administrador()) {
            nova.setVisible(false); nova.setManaged(false);
            editar.setVisible(false); editar.setManaged(false);
            eliminar.setVisible(false); eliminar.setManaged(false);
        }
        
        recarregar();
    }

    /**
     * Consulta a api e obtem as categorias e registos relacionados a cada uma
     */
    @FXML private void recarregar() {
    	
        Pedido.executar(painel, aviso,
        		() -> new Dados(api.listar("/categorias", CategoriaDTO.class),
                        api.listar("/registos", RegistoDTO.class)),
                dados -> { todas.setAll(dados.categorias()); todosRegistos = dados.registos(); filtrar(); });
    }

    /**
     * Cria uma nova categoria
     */
    @FXML private void nova() {
	    abrirFormulario(null);
    }

    /**
     * Editar uma categoria existente
     */
    @FXML private void editar() {
        CategoriaDTO atual = tabela.getSelectionModel().getSelectedItem();
        if (atual != null) abrirFormulario(atual);
    }

    /**
     * Elimina uma categoria
     */
    @FXML private void eliminar() {
        CategoriaDTO atual = tabela.getSelectionModel().getSelectedItem();
        if (atual == null) return;

        long quantidade = todosRegistos.stream()
                .filter(r -> atual.id().equals(r.categoriaId()))
                .count();

        if (quantidade > 0) {
            detalhe.setText("");
            aviso.setText("Não é possível eliminar " + atual.nome() + ": está associada a "
                    + quantidade + (quantidade == 1 ? " registo." : " registos."));
            return;
        }

        if (!confirmar("Eliminar categoria", "Queres eliminar a categoria " + atual.nome() + "?")) return;

        Pedido.executar(painel, aviso, () -> { api.delete("/categorias/" + atual.id()); return true; },
                resultado -> { aviso.setText("Categoria eliminada."); recarregar(); });
    }

    /**
     * Filtra a tabela conforme o texto escrito
     */
    private void filtrar() {
    	
        String termo = pesquisa.getText() == null ? "" : pesquisa.getText().strip().toLowerCase();
        
        visiveis.setPredicate(c -> termo.isEmpty() || String.valueOf(c.id()).equals(termo)
                || c.nome().toLowerCase().contains(termo));
        total.setText(visiveis.size() + " de " + todas.size());
    }

    /**
     * Mostra os registos relacionados a uma determinada categoria
     * @param categoria selecionada
     */
    private void mostrarRegistos(CategoriaDTO categoria) {
    	
        if (categoria == null) { selecionada.setText("Seleciona uma categoria na tabela."); detalhe.setText(""); tabelaRegistos.getItems().clear(); return; }
        
        tabelaRegistos.getItems().setAll(todosRegistos.stream().filter(r -> categoria.id().equals(r.categoriaId())).toList());
        selecionada.setText(categoria.nome());
        detalhe.setText("#" + categoria.id() + " · " + categoria.nome());
    }

    /**
     * Abre a janela personalizada para criar ou editar uma categoria.
     * @param original categoria selecionada; null quando é uma nova categoria
     */
    private void abrirFormulario(CategoriaDTO original) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/formularioCategoria.fxml"));
            Stage janela = new Stage();
            janela.initOwner(painel.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.setTitle(original == null
                    ? "Nova categoria"
                    : "Editar categoria #" + original.id());
            janela.setScene(new Scene(loader.load()));

            FormularioCategoriaController form = loader.getController();
            form.preparar(janela, original, todas, guardada -> {
                janela.close();
                recarregar();
            });
            janela.show();
        } catch (IOException e) {
            aviso.setText("Falha ao abrir o formulário. " + e.getMessage());
        }
    }

    /**
     * Mostra uma janela de confirmação antes de uma exclussão
     * @param titulo
     * @param mensagem
     * @return
     */
    private boolean confirmar(String titulo, String mensagem) {
    	
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.setTitle(titulo);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private record Dados(List<CategoriaDTO> categorias, List<RegistoDTO> registos) {}
}
