package pt.lp.equipa8.cliente.service;

import java.util.List;

import pt.lp.equipa8.cliente.dto.MarcaDTO;
import pt.lp.equipa8.cliente.dto.NomeRequest;
import pt.lp.equipa8.cliente.dto.RegistoDTO;

/**
 * Faz os pedidos das marcas à API.
 *
 * @author João Lima (53779)
 */
public class MarcaService {

    /** Ligação à API. */
    private final ApiService api = ApiService.atual();

    /**
     * Lista as marcas existentes (GET).
     * @return lista de marcas
     */
    
    public List<MarcaDTO> listarMarcas() {

        return api.listar("/marcas", MarcaDTO.class);
        
    }

    /**
     * Cria uma marca (POST).
     * @param nome nome da marca
     * @return marca criada
     */
    
    public MarcaDTO criarMarca(String nome) {

        return api.post("/marcas",new NomeRequest(nome),MarcaDTO.class);
        
    }

    /**
     * Atualiza uma marca (PUT).
     * @param id identificador da marca
     * @param nome novo nome
     * @return marca atualizada
     */
    
    public MarcaDTO atualizarMarca(long id, String nome) {

        return api.put("/marcas/" + id,new NomeRequest(nome),MarcaDTO.class);
        
    }

    /**
     * Elimina uma marca (DELETE).
     * @param id identificador da marca
     */
    
    public void eliminarMarca(long id) {

        api.delete("/marcas/" + id);
        
    }

    /**
     * Consulta os registos disponíveis.
     * @return lista de registos
     */
    
    public List<RegistoDTO> listarRegistos() {

        return api.listar("/registos",RegistoDTO.class);
    
    }
}