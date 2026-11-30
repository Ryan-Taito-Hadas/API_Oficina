package edu.ifms.veiculo.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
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
public class Veiculo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String placa;

  private String modelo;

  private Integer ano;

  private String nomeCliente;

  private String telefoneCliente;

  private Integer quilometragem;

  private LocalDate dataUltimaRevisao;

}
