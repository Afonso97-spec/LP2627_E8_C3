package pt.lp.equipa8.cliente.dto;

import java.util.List;

public record HistoricoRegistosDTO(
        String mensagem,
        List<RegistoDTO> registos
) {
}