package pt.lp.equipa8.cliente.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import pt.lp.equipa8.cliente.model.Estado;

public record RegistoDTO( Long id, Long utilizadorId, String titulo,
        					String descricao, Long categoriaId,
        					Long subcategoriaId, Long marcaId,
        					String local, LocalDate data,
        					LocalTime hora, Estado estado)
{}
