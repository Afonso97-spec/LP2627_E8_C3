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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.lp.equipa8.cliente.dto.CategoriaDTO;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.dto.SubCategoriaDTO;
import pt.lp.equipa8.cliente.service.ApiService;

public class SubcategoriasController {
	
    @FXML private VBox painel;
    @FXML private ComboBox<CategoriaDTO> categoria;
    @FXML private TextField pesquisa;
    @FXML private Button nova;
    @FXML private TableView<SubCategoriaDTO> tabela;
    @FXML private TableColumn<SubCategoriaDTO, Long> id;
    @FXML private TableColumn<SubCategoriaDTO, String> nome;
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
    private final ObservableList<SubCategoriaDTO> todas = FXCollections.observableArrayList();
    private final FilteredList<SubCategoriaDTO> visiveis = new FilteredList<>(todas);
    private List<RegistoDTO> todosRegistos = List.of();

    /**
     * Inicializa as funções e dados relacionados a subcategoria
     */
    @FXML private void initialize() {
    	
        id.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        nome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().nome()));
        registoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        registoObjeto.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().titulo()));
        registoEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().estado() == null ? "" : c.getValue().estado().name()));
        SortedList<SubCategoriaDTO> ordenadas = new SortedList<>(visiveis);
        ordenadas.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenadas);
        tabela.setPlaceholder(new Label("Seleciona uma categoria."));
        tabelaRegistos.setPlaceholder(new Label("Sem registos."));
        editar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        eliminar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarRegistos(b));
        pesquisa.textProperty().addListener((o, a, b) -> filtrar());
        categoria.valueProperty().addListener((o, a, b) -> recarregar());
        if (!api.perfil().administrador()) {
            nova.setVisible(false); nova.setManaged(false);
            editar.setVisible(false); editar.setManaged(false);
            eliminar.setVisible(false); eliminar.setManaged(false);
        }
        
        recarregarCategorias();
    }

    /**
     * Consulta a api e obtem as categorias
     */
    @FXML private void recarregarCategorias() {
    	
        Pedido.executar(painel, aviso, () -> api.listar("/categorias", CategoriaDTO.class), categorias -> {
            categoria.setItems(FXCollections.observableArrayList(categorias));
            
            if (!categorias.isEmpty()) categoria.getSelectionModel().selectFirst(); else limpar();
        });
    }

    /**
     * Consulta a api e obtem as subcategorias  de uma categoria e registos relacionados a cada uma
     */
    @FXML private void recarregar() {
    	
        CategoriaDTO cat = categoria.getValue();
        
        if (cat == null) { limpar(); return; }
        
        Pedido.executar(painel, aviso,
                () -> new Dados(api.listar("/subcategorias/categoria/" + cat.id(), SubCategoriaDTO.class),
                        api.listar("/registos", RegistoDTO.class)),
                dados -> { todas.setAll(dados.subcategorias()); todosRegistos = dados.registos(); filtrar(); });
    }

    /**
     * Cria uma nova subcategoria
     */
    @FXML private void nova() {
    	
        CategoriaDTO cat = categoria.getValue();
        
        if (cat == null) { aviso.setText("Seleciona uma categoria primeiro."); return; }
        
        abrirFormulario(null);
    }

    /**
     * Edita uma subcategoria
     */
    @FXML private void editar() {
    	
        CategoriaDTO cat = categoria.getValue(); SubCategoriaDTO atual = tabela.getSelectionModel().getSelectedItem();
        
        if (cat == null || atual == null) return;
        
        abrirFormulario(atual);
    }

    /**
     * Elimina uma subcategoria existente
     */
    @FXML private void eliminar() {
    	
        CategoriaDTO cat = categoria.getValue(); SubCategoriaDTO atual = tabela.getSelectionModel().getSelectedItem();
        
        if (cat == null || atual == null) return;
        
        long quantidade = todosRegistos.stream().filter(r -> atual.id().equals(r.subcategoriaId())).count();
        
        if (quantidade > 0) {
            detalhe.setText("");
            aviso.setText("Não é possível eliminar " + atual.nome() + ": está associada a "
                    + quantidade + (quantidade == 1 ? " registo." : " registos."));
            return;
        }
        
        if (!confirmar("Eliminar subcategoria", "Queres eliminar a subcategoria " + atual.nome() + "?")) return;
        
        Pedido.executar(painel, aviso, () -> { api.delete("/subcategorias/" + atual.id() + "/categoria/" + cat.id()); return true; },
                resultado -> { aviso.setText("Subcategoria eliminada."); recarregar(); });
    }

    /**
     * Filtra a tabela conforme o texto escrito
     */
    private void filtrar() {
    	
        String termo = pesquisa.getText() == null ? "" : pesquisa.getText().strip().toLowerCase();
        
        visiveis.setPredicate(s -> termo.isEmpty() || String.valueOf(s.id()).equals(termo) || s.nome().toLowerCase().contains(termo));
        total.setText(visiveis.size() + " de " + todas.size());
    }

    /**
     * Mostra os registos relacionados a uma subcategoria
     * @param subcategoria selecionada
     */
    private void mostrarRegistos(SubCategoriaDTO sub) {
    	
        if (sub == null) { selecionada.setText("Seleciona uma subcategoria na tabela."); detalhe.setText(""); tabelaRegistos.getItems().clear(); return; }
        
        tabelaRegistos.getItems().setAll(todosRegistos.stream().filter(r -> sub.id().equals(r.subcategoriaId())).toList());
        selecionada.setText(sub.nome()); detalhe.setText("#" + sub.id() + " · " + sub.nome());
    }

    /**
     * Limpa a tela quando não ha nenhum dado a ser apresntado
     */
    private void limpar() {
    	
        todas.clear(); todosRegistos = List.of(); tabelaRegistos.getItems().clear();
        selecionada.setText("Seleciona uma subcategoria na tabela."); detalhe.setText(""); total.setText("0 de 0");
    }

    /**
     * Abre a janela para criar ou editar uma subcategoria
     * @param original
     */
    private void abrirFormulario(SubCategoriaDTO original) {
    	
        try {
        	
            CategoriaDTO cat = categoria.getValue();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/formularioSubcategoria.fxml"));
            Stage janela = new Stage();
            janela.initOwner(painel.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.setTitle(original == null ? "Nova subcategoria" : "Editar subcategoria #" + original.id());
            janela.setScene(new Scene(loader.load()));
            FormularioSubcategoriaController form = loader.getController();
            form.preparar(janela, original, cat, todas, guardada -> {
                janela.close();
                recarregar();
            });
            janela.show();
            
        } catch (IOException e) {
        	
            aviso.setText("Falha ao abrir o formulário. " + e.getMessage());
        }
    }

    /**
     * Mostra uma janela de confirmação antes de uma exclusão
     * @param titulo
     * @param mensagem
     * @return
     */
    private boolean confirmar(String titulo, String mensagem) {
    	
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.setTitle(titulo); return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private record Dados(List<SubCategoriaDTO> subcategorias, List<RegistoDTO> registos) {}
}
