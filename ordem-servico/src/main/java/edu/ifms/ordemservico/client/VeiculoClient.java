package edu.ifms.ordemservico.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import edu.ifms.ordemservico.dto.VeiculoDto;

@Component
public class VeiculoClient {

  private final RestClient restClient;

  public VeiculoClient(@Value("${services.veiculo.url}") String baseUrl) {
    restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  public VeiculoDto buscarVeiculo(Long id) {
    return restClient.get()
        .uri("/veiculos/{id}", id)
        .retrieve()
        .body(VeiculoDto.class);
  }

}
