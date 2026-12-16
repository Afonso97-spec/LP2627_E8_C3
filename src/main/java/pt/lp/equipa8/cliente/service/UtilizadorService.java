package pt.lp.equipa8.cliente.service;

import java.nio.charset.StandardCharsets;
import java.util.List;

import pt.lp.equipa8.cliente.dto.CriarUtilizadorRequest;
import pt.lp.equipa8.cliente.dto.UtilizadorDTO;

public class UtilizadorService {

    /**
     * Cria uma conta de utilizador.
     * @param dto dados do utilizador
     */
    public void criarUtilizador(
            CriarUtilizadorRequest dto) {

        if (dto.nome().isBlank()

                || !dto.email().matches(
                        "[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

            throw new IllegalArgumentException(
                    "Indica o nome e um email válido."
            );
        }

        String senha = dto.password();

        if (senha.isBlank()

                || senha.length() < 12

                || senha.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Usa pelo menos 12 caracteres e até 72 bytes."
            );
        }

        ApiService.registar(
                dto.nome().strip(),
                dto.email().strip(),
                senha
        );
    }

    /**
     * Lista os utilizadores existentes.
     * @return lista de utilizadores
     */
    public List<UtilizadorDTO> listarUtilizadores() {

        return ApiService.atual().listar(
                "/utilizadores",
                UtilizadorDTO.class
        );
    }

    /**
     * Consulta um utilizador pelo código.
     * @param codigo código do utilizador
     * @return utilizador encontrado
     */
    public UtilizadorDTO obterUtilizador(long codigo) {

        return ApiService.atual().get(
                "/utilizadores/" + codigo,
                UtilizadorDTO.class
        );
    }
}