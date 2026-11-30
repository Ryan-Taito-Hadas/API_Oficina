package edu.ifms.ordemservico.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import edu.ifms.ordemservico.dto.PecaDto;

@Component
public class PecaClient {

  private final RestClient restClient;

  public PecaClient(@Value("${services.peca.url}") String baseUrl) {
    restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  public PecaDto buscarPeca(Long id) {
    return restClient.get()
        .uri("/pecas/{id}", id)
        .retrieve()
        .body(PecaDto.class);
  }

}
