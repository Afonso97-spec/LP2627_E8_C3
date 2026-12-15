package pt.lp.equipa8.cliente.service;

import java.util.List;

import pt.lp.equipa8.cliente.dto.MarcaDTO;
import pt.lp.equipa8.cliente.dto.NomeRequest;
import pt.lp.equipa8.cliente.dto.RegistoDTO;

/**
 * Comunicação com a API para as marcas (US15, US16 e US17).
 */
public class MarcaService {

	private final ApiService api = new ApiService();

	/**
	 * Lista todas as marcas.
	 *
	 * GET /api/marcas
	 *
	 * @return lista de marcas
	 */
	public List<MarcaDTO> listarMarcas() {

		return api.listar("/marcas", MarcaDTO.class);

	}

	/**
	 * US17 - Regista uma marca.
	 *
	 * POST /api/marcas
	 *
	 * @param nome nome da marca
	 * @return marca criada, com o id gerado pela API
	 */
	public MarcaDTO criarMarca(String nome) {

		return api.post("/marcas", new NomeRequest(nome), MarcaDTO.class);

	}

	/**
	 * US16 - Edita o nome de uma marca.
	 *
	 * PUT /api/marcas/{id}
	 *
	 * @param id identificador da marca
	 * @param nome novo nome
	 * @return marca atualizada
	 */
	public MarcaDTO atualizarMarca(long id, String nome) {

		return api.put("/marcas/" + id, new NomeRequest(nome), MarcaDTO.class);

	}

	/**
	 * US15 - Elimina uma marca.
	 *
	 * DELETE /api/marcas/{id}
	 *
	 * @param id identificador da marca
	 */
	public void eliminarMarca(long id) {

		api.delete("/marcas/" + id);

	}

	/**
	 * Lista todos os registos, para mostrar os registos de cada marca.
	 *
	 * GET /api/registos
	 *
	 * @return lista de registos
	 */
	public List<RegistoDTO> listarRegistos() {

		return api.listar("/registos", RegistoDTO.class);

	}

}