package edu.ifms.ordemservico.entity;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class ItemOrdem {

  private Long pecaId;

  private Integer quantidade;

  private Double precoUnitario;

}
