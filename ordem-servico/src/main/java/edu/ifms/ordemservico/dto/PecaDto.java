package edu.ifms.ordemservico.dto;

public record PecaDto(

    Long id,
    String nome,
    Double preco,
    Integer quantidadeEstoque

) {}
