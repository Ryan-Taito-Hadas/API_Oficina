package edu.ifms.veiculo.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import edu.ifms.veiculo.config.RabbitConfig;
import edu.ifms.veiculo.dto.OrdemFinalizadaDto;
import edu.ifms.veiculo.service.VeiculoService;

@Component
public class OrdemFinalizadaListener {

  private final VeiculoService veiculoService;

  public OrdemFinalizadaListener(VeiculoService veiculoService) {
    this.veiculoService = veiculoService;
  }

  @RabbitListener(queues = RabbitConfig.FILA)
  public void receber(OrdemFinalizadaDto ordem) {
    veiculoService.registrarRevisao(ordem.veiculoId(), ordem.quilometragem(), ordem.dataFinalizacao());
  }

}
