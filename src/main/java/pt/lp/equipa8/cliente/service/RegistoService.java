package pt.lp.equipa8.cliente.service;

import java.util.List;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.dto.HistoricoRegistosDTO;

public class RegistoService {

    private final ApiService api = ApiService.atual();

    /**
     * US02 - Lista os registos disponíveis para a conta.
     * @return lista de registos
     */
    public List<RegistoDTO> listarRegistos() {

        return api.listar(
                "/registos",
                RegistoDTO.class
        );
    }

    /**
     * US02 - Consulta um registo pelo ID.
     * @param id identificador do registo
     * @return registo encontrado
     */
    public RegistoDTO obterRegisto(long id) {

        return api.get(
                "/registos/" + id,
                RegistoDTO.class
        );
    }

    /**
     * US01 e US05 - Regista um objeto perdido ou encontrado.
     * @param dto dados do registo
     * @return registo criado
     */
    public RegistoDTO criarRegisto(RegistoDTO dto) {

        return api.post(
                "/registos",
                dto,
                RegistoDTO.class
        );
    }

    /**
     * Atualiza um registo existente.
     * @param original registo original
     * @param dto novos dados
     * @return registo atualizado
     */
    public RegistoDTO atualizarRegisto(
            RegistoDTO original,
            RegistoDTO dto) {

        return api.put(
                "/registos/" + original.id(),
                dto,
                RegistoDTO.class
        );
    }

    /**
     * Elimina um registo.
     * @param id identificador do registo
     */
    public void eliminarRegisto(long id) {

        api.delete("/registos/" + id);
    }

    /**
     * US03 - Consulta o histórico de registos.
     * @return histórico de registos
     */
    public HistoricoRegistosDTO consultarHistorico() {

        return api.get(
                "/registos/historico",
                HistoricoRegistosDTO.class
        );
    }

    /**
     * Consulta as categorias disponíveis.
     * @return lista de categorias
     */
    public List<OpcaoRegisto> categorias() {

        return api.listar(
                "/categorias",
                OpcaoRegisto.class
        );
    }

    /**
     * Consulta as subcategorias de uma categoria.
     * @param id identificador da categoria
     * @return lista de subcategorias
     */
    public List<OpcaoRegisto> subcategorias(long id) {

        return api.listar(
                "/subcategorias/categoria/" + id,
                OpcaoRegisto.class
        );
    }

    /**
     * Consulta as marcas disponíveis.
     * @return lista de marcas
     */
    public List<OpcaoRegisto> marcas() {

        return api.listar(
                "/marcas",
                OpcaoRegisto.class
        );
    }
}