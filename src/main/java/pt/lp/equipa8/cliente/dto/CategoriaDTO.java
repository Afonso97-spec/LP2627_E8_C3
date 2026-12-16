package pt.lp.equipa8.cliente.dto;

public record CategoriaDTO(
        Long id,
        String nome
) {

    @Override
    public String toString() {

        return nome;
    }
}