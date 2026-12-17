package pt.lp.equipa8.cliente.controller;

import java.util.List;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import pt.lp.equipa8.cliente.dto.MarcaDTO;
import pt.lp.equipa8.cliente.service.MarcaService;

/**
 * Controla o formulário de criação (US17) e edição (US16) de uma marca.
 *
 * @author João Lima (53779)
 */
public class FormularioMarcaController {

    /** Painel do formulário. */
    @FXML
    private VBox painel;

    /** Título do formulário. */
    @FXML
    private Label cabecalho;

    /** Campo do nome. */
    @FXML
    private TextField nome;

    /** Mensagem de erro. */
    @FXML
    private Label aviso;

    /** Botão Guardar. */
    @FXML
    private Button guardar;

    /** Janela do formulário. */
    private Stage janela;

    /** Marca a editar, ou null para criar. */
    private MarcaDTO original;

    /** Marcas já existentes. */
    private List<MarcaDTO> existentes;

    /** Serviço das marcas. */
    private MarcaService service;

    /** Ação depois de guardar. */
    private Consumer<MarcaDTO> sucesso;

    /**
     * Prepara o formulário para criar ou editar uma marca.
     *
     * @param janela janela do formulário
     * @param m marca a editar, ou null para criar
     * @param marcas marcas já carregadas, para detetar nomes repetidos
     * @param servico serviço que comunica com a API
     * @param aoGuardar ação executada depois de a API guardar a marca
     */
    void preparar(Stage janela,
                  MarcaDTO m,
                  List<MarcaDTO> marcas,
                  MarcaService servico,
                  Consumer<MarcaDTO> aoGuardar) {

        this.janela = janela;

        original = m;

        existentes = marcas;

        service = servico;

        sucesso = aoGuardar;

        // Não deixa fechar a janela a meio de um pedido

        janela.setOnCloseRequest(e -> {

            if (painel.isDisabled()) {

                e.consume();

            }

        });

        if (m != null) {

            cabecalho.setText("Editar marca #" + m.id());

            nome.setText(m.nome());

        }

        // Limpa o erro quando o utilizador volta a escrever

        nome.textProperty().addListener((o, a, b) -> aviso.setText(""));

    }

    /**
     * Valida o nome e envia o pedido POST (criar) ou PUT (editar).
     */
    @FXML
    private void guardar() {

        String texto = nome.getText() == null ? "" : nome.getText().strip();

        String erro = validar(texto);

        if (erro != null) {

            aviso.setText(erro);

            nome.requestFocus();

            return;

        }

        Pedido.executar(

                painel,

                aviso,

                () -> original == null

                        ? service.criarMarca(texto)

                        : service.atualizarMarca(original.id(), texto),

                sucesso

        );

    }

    /**
     * Fecha o formulário sem guardar.
     */
    @FXML
    private void cancelar() {

        if (!painel.isDisabled()) {

            janela.close();

        }

    }

    /**
     * Aplica no cliente as mesmas regras da API, para dar
     * uma mensagem clara antes de enviar o pedido.
     *
     * @param texto nome introduzido, sem espaços nas pontas
     * @return mensagem de erro, ou null se o nome for válido
     */
    private String validar(String texto) {

        if (texto.isEmpty()) {

            return "O nome da marca é obrigatório.";

        }

        if (!texto.matches("\\p{L}+")) {

            return "O nome só pode conter letras (sem espaços, números ou símbolos).";

        }

        for (MarcaDTO m : existentes) {

            boolean outra = original == null || !m.id().equals(original.id());

            if (outra && m.nome().equalsIgnoreCase(texto)) {

                return "Já existe a marca " + m.nome() + ".";

            }

        }

        return null;

    }

}