package edu.ifms.ordemservico.dto;

import java.time.LocalDate;
import java.util.List;

public record OrdemFinalizadaDto(

    Long ordemId,
    Long veiculoId,
    Integer quilometragem,
    LocalDate dataFinalizacao,
    List<ItemDto> itens

) {}
