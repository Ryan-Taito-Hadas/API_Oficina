package edu.ifms.peca.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import edu.ifms.peca.config.RabbitConfig;
import edu.ifms.peca.dto.ItemDto;
import edu.ifms.peca.dto.OrdemFinalizadaDto;
import edu.ifms.peca.service.PecaService;

@Component
public class OrdemFinalizadaListener {

  private final PecaService pecaService;

  public OrdemFinalizadaListener(PecaService pecaService) {
    this.pecaService = pecaService;
  }

  @RabbitListener(queues = RabbitConfig.FILA)
  public void receber(OrdemFinalizadaDto ordem) {
    for (ItemDto item : ordem.itens()) {
      pecaService.baixarEstoque(item.pecaId(), item.quantidade());
    }
  }

}
