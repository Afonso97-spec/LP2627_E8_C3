package pt.lp.equipa8.cliente.dto;

public record SubCategoriaDTO(
        Long id,
        String nome,
        Long categoriaId
) {
<<<<<<< HEAD

    @Override
    public String toString() {

=======
    @Override
    public String toString() {
>>>>>>> refs/remotes/origin/main
        return nome;
    }
}