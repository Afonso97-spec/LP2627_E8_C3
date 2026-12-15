package pt.lp.equipa8.cliente.dto;

/**
 * Corpo dos pedidos POST e PUT que só enviam um nome.
 *
 * Exemplo: { "nome": "Nike" }
 *
 * @param nome nome a guardar
 */
public record NomeRequest(String nome) {

}