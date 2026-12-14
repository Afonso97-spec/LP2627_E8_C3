package pt.lp.equipa8.cliente.dto;

public record OpcaoRegisto(long id, String nome) {

	public String ToString() {
		
		return nome;
		
	}
	
}


