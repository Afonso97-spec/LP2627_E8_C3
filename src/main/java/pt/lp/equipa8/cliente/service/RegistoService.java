package pt.lp.equipa8.cliente.service;

import java.util.List;
import java.util.Map;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.dto.HistoricoRegistosDTO;

public class RegistoService {

    private final ApiService api = ApiService.atual();

    /**
     * Lista os registos da conta autenticada.
     */
    public List<RegistoDTO> listarRegistos() {

        return api.listar(
                "/registos",
                RegistoDTO.class
        );
    }

    /**
     * Consulta um registo pelo ID.
     */
    public RegistoDTO obterRegisto(long id) {

        return api.get(
                "/registos/" + id,
                RegistoDTO.class
        );
    }

    /**
     * Cria um novo registo.
     */
    public RegistoDTO criarRegisto(RegistoDTO dto) {

        return api.post(
                "/registos",
                dto,
                RegistoDTO.class
        );
    }

    /**
     * Atualiza um registo.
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
     */
    public void eliminarRegisto(long id) {

        api.delete("/registos/" + id);
    }

    /**
     * Consulta o histórico do administrador.
     */
    public HistoricoRegistosDTO consultarHistorico() {

        return api.get(
                "/registos/historico",
                HistoricoRegistosDTO.class
        );
    }

    /**
     * Consulta as categorias.
     */
    public List<OpcaoRegisto> categorias() {

        return api.listar(
                "/categorias",
                OpcaoRegisto.class
        );
    }

    /**
     * Consulta as subcategorias de uma categoria.
     */
    public List<OpcaoRegisto> subcategorias(long id) {

        return api.listar(
                "/subcategorias/categoria/" + id,
                OpcaoRegisto.class
        );
    }

    /**
     * Consulta as marcas.
     */
    public List<OpcaoRegisto> marcas() {

        return api.listar(
                "/marcas",
                OpcaoRegisto.class
        );
    }

    /**
     * Marca um objeto como recuperado.
     */
    public RegistoDTO recuperar(long id) {

        return api.put(
                "/registos/" + id + "/recuperado",
                Map.of(),
                RegistoDTO.class
        );
    }

    /**
     * Consulta os objetos encontrados.
     */
    public List<RegistoDTO> encontrados() {

        return api.listar(
                "/registos/encontrados",
                RegistoDTO.class
        );
    }

    /**
     * Dados utilizados no filtro de subcategorias.
     */
    public record SubFiltro(
            long id,
            String nome,
            long categoriaId
    ) {}

    /**
     * Consulta todas as subcategorias.
     */
    public List<SubFiltro> todasSubcategorias() {

        return api.listar(
                "/subcategorias",
                SubFiltro.class
        );
    }
}