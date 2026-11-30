package edu.ifms.ordemservico.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class OrdemServico {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long veiculoId;

  private String descricao;

  private Integer quilometragem;

  private Double valorMaoDeObra;

  private Double valorTotal;

  private String status;

  private LocalDate dataAbertura;

  private LocalDate dataFinalizacao;

  @ElementCollection(fetch = FetchType.EAGER)
  private List<ItemOrdem> itens = new ArrayList<>();

}
