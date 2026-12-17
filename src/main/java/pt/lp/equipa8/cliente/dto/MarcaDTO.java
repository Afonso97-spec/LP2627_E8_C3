package pt.lp.equipa8.cliente.dto;

import java.util.List;

/**
 * Marca devolvida pela API.
 *
 * Exemplo: { "id": 1, "nome": "Nike", "registoIds": [3, 5] }
 *
 * @author João Lima (53779)
 * @param id identificador da marca
 * @param nome nome da marca
 * @param registoIds identificadores dos registos que usam a marca (relação 1:N)
 */
public record MarcaDTO(Long id, String nome, List<Long> registoIds) {

	/**
	 * Número de registos associados à marca.
	 *
	 * @return quantidade de registos
	 */
	public int totalRegistos() {

		return registoIds == null ? 0 : registoIds.size();

	}

}