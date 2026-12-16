package pt.lp.equipa8.cliente.dto;

public record SubCategoriaDTO(
        Long id,
        String nome,
        Long categoriaId
) {

    @Override
    public String toString() {

        return nome;
    }
}
//teste