package pt.lp.equipa8.cliente.controller;

import java.util.List;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.lp.equipa8.cliente.dto.CategoriaDTO;
import pt.lp.equipa8.cliente.dto.SubCategoriaDTO;
import pt.lp.equipa8.cliente.service.ApiService;

public class FormularioSubcategoriaController {

    @FXML private VBox painel;
    @FXML private Label cabecalho;
    @FXML private TextField nome;
    @FXML private Label aviso;
    @FXML private Button guardar;

    private Stage janela;
    private SubCategoriaDTO original;
    private CategoriaDTO categoria;
    private List<SubCategoriaDTO> existentes;
    private Consumer<SubCategoriaDTO> sucesso;
    private final ApiService api = ApiService.atual();

    void preparar(Stage janela, SubCategoriaDTO original, CategoriaDTO categoria,
                  List<SubCategoriaDTO> existentes, Consumer<SubCategoriaDTO> sucesso) {
    	
        this.janela = janela;
        this.original = original;
        this.categoria = categoria;
        this.existentes = existentes;
        this.sucesso = sucesso;
        
        janela.setOnCloseRequest(e -> { if (painel.isDisabled()) e.consume(); });
        
        if (original != null) {
            cabecalho.setText("Editar subcategoria #" + original.id());
            nome.setText(original.nome());
        }
        
        nome.textProperty().addListener((o, a, b) -> aviso.setText(""));
    }

    @FXML private void guardar() {
    	
        String texto = nome.getText() == null ? "" : nome.getText().strip();
        String erro = validar(texto);
        
        if (erro != null) { aviso.setText(erro); nome.requestFocus(); return; }
        
        Pedido.executar(painel, aviso,
                () -> original == null
                        ? api.post("/subcategorias/categoria/" + categoria.id(),
                                new SubCategoriaDTO(null, texto, categoria.id()), SubCategoriaDTO.class)
                        : api.put("/subcategorias/" + original.id() + "/categoria/" + categoria.id(),
                                new SubCategoriaDTO(original.id(), texto, categoria.id()), SubCategoriaDTO.class),
                sucesso);
    }

    @FXML private void cancelar() { if (!painel.isDisabled()) janela.close(); }

    private String validar(String texto) {
    	
        if (texto.isEmpty()) return "O nome da subcategoria é obrigatório.";
        
        if (!texto.matches("\\p{L}+")) return "O nome só pode conter letras (sem espaços, números ou símbolos).";
        
        for (SubCategoriaDTO s : existentes) {
        	
            boolean outra = original == null || !s.id().equals(original.id());
            
            if (outra && s.nome().equalsIgnoreCase(texto)) return "Já existe a subcategoria " + s.nome() + ".";
        }
        
        return null;
    }
}
