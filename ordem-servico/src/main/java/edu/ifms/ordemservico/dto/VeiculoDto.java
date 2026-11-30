package edu.ifms.ordemservico.dto;

import java.time.LocalDate;

public record VeiculoDto(

    Long id,
    String placa,
    String modelo,
    Integer ano,
    String nomeCliente,
    String telefoneCliente,
    Integer quilometragem,
    LocalDate dataUltimaRevisao

) {}
