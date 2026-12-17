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
import pt.lp.equipa8.cliente.service.ApiService;

public class FormularioCategoriaController {

    @FXML private VBox painel;
    @FXML private Label cabecalho;
    @FXML private TextField nome;
    @FXML private Label aviso;
    @FXML private Button guardar;

    private Stage janela;
    private CategoriaDTO original;
    private List<CategoriaDTO> existentes;
    private Consumer<CategoriaDTO> sucesso;
    private final ApiService api = ApiService.atual();

    void preparar(Stage janela, CategoriaDTO original, List<CategoriaDTO> existentes,
                  Consumer<CategoriaDTO> sucesso) {
    	
        this.janela = janela;
        this.original = original;
        this.existentes = existentes;
        this.sucesso = sucesso;
        
        janela.setOnCloseRequest(e -> { if (painel.isDisabled()) e.consume(); });
        
        if (original != null) {
            cabecalho.setText("Editar categoria #" + original.id());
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
                        ? api.post("/categorias", new CategoriaDTO(null, texto), CategoriaDTO.class)
                        : api.put("/categorias/" + original.id(), new CategoriaDTO(original.id(), texto), CategoriaDTO.class),
                sucesso);
    }

    @FXML private void cancelar() { if (!painel.isDisabled()) janela.close(); }

    private String validar(String texto) {
    	
        if (texto.isEmpty()) return "O nome da categoria é obrigatório.";
        
        if (!texto.matches("\\p{L}+")) return "O nome só pode conter letras (sem espaços, números ou símbolos).";
        
        for (CategoriaDTO c : existentes) {
            boolean outra = original == null || !c.id().equals(original.id());
            if (outra && c.nome().equalsIgnoreCase(texto)) return "Já existe a categoria " + c.nome() + ".";
        }
        
        return null;
    }
}
