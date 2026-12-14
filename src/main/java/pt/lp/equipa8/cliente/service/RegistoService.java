package pt.lp.equipa8.cliente.service;

import java.util.List;

import pt.lp.equipa8.cliente.dto.OpcaoRegisto;
import pt.lp.equipa8.cliente.dto.RegistoDTO;
import pt.lp.equipa8.cliente.model.Estado;


public class RegistoService {

	private final ApiService api = new ApiService();
	
	/**
     * US02 - Lista todos os registos.
     *
     * @return lista de registos
     */
	
	 public List<RegistoDTO> listarRegistos() {

	        return api.listar("/registos",RegistoDTO.class);

	    }
	 
	 /**
	     * US02 - Consulta um registo pelo seu ID.
	     *
	     * @param id
	     * @return registo encontrado
	     */
	 
	 public RegistoDTO obterRegisto(long id) {

	        return api.get("/registos/" + id,RegistoDTO.class);

	    }
	
	 /**
	     * US01 e US05 - Regista um objeto perdido ou encontrado.
	     *
	     * @param dto
	     * @param codigoFuncionario
	     * @return registo criado
	     */
	 
	 public RegistoDTO criarRegisto(RegistoDTO dto, Long codigoFuncionario) {

		 if (dto.estado() == Estado.ENCONTRADO) {

			 verificarAdministrador(codigoFuncionario);

		 }

		 return api.post("/registos",dto,RegistoDTO.class);

	 	}
	
	 /**
	     * US08 - Atualiza os dados de um registo.
	     *
	     * @param original
	     * @param dto
	     * @param codigoFuncionario
	     * @return registo atualizado
	     */
	 
	 public RegistoDTO atualizarRegisto(RegistoDTO original,RegistoDTO dto,Long codigoFuncionario) {

		 if (!original.utilizadorId().equals(dto.utilizadorId())) {

			 throw new IllegalArgumentException("Só podes alterar os teus registos.");

		 }

		 if (original.estado() != dto.estado()&& dto.estado() == Estado.ENCONTRADO) {

			 verificarAdministrador(codigoFuncionario);

		 }

		 return api.put("/registos/" + original.id(),dto,RegistoDTO.class);
		 
	 	}
	 
	 /**
	     * US06 - Elimina um registo.
	     *
	     * @param id
	     * @param codigoFuncionario
	     */
	 
	 public void eliminarRegisto(long id, long codigoFuncionario) {

		 api.delete("/registos/" + id+ "?codigoFuncionario="+ codigoFuncionario);

	 	}
	 
	 /**
	     * Verifica a existência de um administrador.
	     *
	     * @param codigoFuncionario
	     */
	 
	 private void verificarAdministrador(Long codigoFuncionario) {

	        if (codigoFuncionario == null || codigoFuncionario <= 0) {

	            throw new IllegalArgumentException("Código de funcionário inválido.");

	        }

	        api.get("/administradores/" + codigoFuncionario, Object.class);

	    }
	 
	 /**
	     * Consulta as categorias disponíveis para o formulário.
	     *
	     * @return lista de categorias
	     */
	 
	 public List<OpcaoRegisto> categorias() {

	        return api.listar("/categorias",OpcaoRegisto.class);

	    }
	 
	 /**
	     * Consulta as subcategorias de uma categoria.
	     *
	     * @param id
	     * @return lista de subcategorias
	     */
	 
	 public List<OpcaoRegisto> subcategorias(long id) {

	        return api.listar("/subcategorias/categoria/" + id,OpcaoRegisto.class);

	    }
	 
	 /**
	     * Consulta as marcas disponíveis para o formulário.
	     *
	     * @return lista de marcas
	     */
	 
	    public List<OpcaoRegisto> marcas() {

	        return api.listar("/marcas",OpcaoRegisto.class);

	    }
	 
	}