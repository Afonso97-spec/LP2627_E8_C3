package pt.lp.equipa8.cliente.dto;

public record OpcaoRegisto(long id, String nome) {

	@Override
	public String toString() {
		
		return nome;
		
	}
	
}