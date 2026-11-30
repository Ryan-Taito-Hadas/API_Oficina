package edu.ifms.ordemservico.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import edu.ifms.ordemservico.client.PecaClient;
import edu.ifms.ordemservico.client.VeiculoClient;
import edu.ifms.ordemservico.config.RabbitConfig;
import edu.ifms.ordemservico.dto.ItemDto;
import edu.ifms.ordemservico.dto.OrdemFinalizadaDto;
import edu.ifms.ordemservico.dto.PecaDto;
import edu.ifms.ordemservico.dto.VeiculoDto;
import edu.ifms.ordemservico.entity.ItemOrdem;
import edu.ifms.ordemservico.entity.OrdemServico;
import edu.ifms.ordemservico.repository.OrdemServicoRepository;

@Service
public class OrdemServicoService {

  private final OrdemServicoRepository ordemServicoRepository;
  private final VeiculoClient veiculoClient;
  private final PecaClient pecaClient;
  private final RabbitTemplate rabbitTemplate;

  public OrdemServicoService(OrdemServicoRepository ordemServicoRepository, VeiculoClient veiculoClient,
      PecaClient pecaClient, RabbitTemplate rabbitTemplate
  ) {
    this.ordemServicoRepository = ordemServicoRepository;
    this.veiculoClient = veiculoClient;
    this.pecaClient = pecaClient;
    this.rabbitTemplate = rabbitTemplate;
  }

  public OrdemServico abrir(OrdemServico ordem) {
    buscarVeiculo(ordem.getVeiculoId());

    double valorPecas = 0;

    for (ItemOrdem item : ordem.getItens()) {
      PecaDto peca = buscarPeca(item.getPecaId());

      if (peca.quantidadeEstoque() < item.getQuantidade())
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estoque insuficiente para a peça " + peca.nome() + ".");

      item.setPrecoUnitario(peca.preco());
      valorPecas += peca.preco() * item.getQuantidade();
    }

    if (ordem.getValorMaoDeObra() == null)
      ordem.setValorMaoDeObra(0.0);

    ordem.setValorTotal(valorPecas + ordem.getValorMaoDeObra());
    ordem.setStatus("ABERTA");
    ordem.setDataAbertura(LocalDate.now());

    return ordemServicoRepository.save(ordem);
  }

  public List<OrdemServico> buscarTodos() {
    return ordemServicoRepository.findAll();
  }

  public OrdemServico buscarPorId(Long id) {
    return ordemServicoRepository.findById(id).orElse(null);
  }

  public OrdemServico finalizar(Long id) {
    OrdemServico ordem = buscarPorId(id);

    if (ordem == null)
      return null;

    if (ordem.getStatus().equals("FINALIZADA"))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A ordem de serviço já foi finalizada.");

    ordem.setStatus("FINALIZADA");
    ordem.setDataFinalizacao(LocalDate.now());

    OrdemServico ordemFinalizada = ordemServicoRepository.save(ordem);

    List<ItemDto> itens = new ArrayList<>();

    for (ItemOrdem item : ordemFinalizada.getItens()) {
      itens.add(new ItemDto(item.getPecaId(), item.getQuantidade()));
    }

    OrdemFinalizadaDto mensagem = new OrdemFinalizadaDto(
        ordemFinalizada.getId(),
        ordemFinalizada.getVeiculoId(),
        ordemFinalizada.getQuilometragem(),
        ordemFinalizada.getDataFinalizacao(),
        itens
    );

    rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "", mensagem);

    return ordemFinalizada;
  }

  private VeiculoDto buscarVeiculo(Long id) {
    try {
      return veiculoClient.buscarVeiculo(id);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O veículo informado não existe.");
    } catch (ResourceAccessException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O serviço de veículos está indisponível.");
    }
  }

  private PecaDto buscarPeca(Long id) {
    try {
      return pecaClient.buscarPeca(id);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A peça " + id + " não existe.");
    } catch (ResourceAccessException e) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "O serviço de peças está indisponível.");
    }
  }

}
