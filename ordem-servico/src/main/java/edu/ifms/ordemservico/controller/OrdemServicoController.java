package edu.ifms.ordemservico.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ifms.ordemservico.entity.OrdemServico;
import edu.ifms.ordemservico.service.OrdemServicoService;

@RestController
@RequestMapping("/ordens")
public class OrdemServicoController {

  private final OrdemServicoService ordemServicoService;

  public OrdemServicoController(OrdemServicoService ordemServicoService) {
    this.ordemServicoService = ordemServicoService;
  }

  @PostMapping
  public ResponseEntity<OrdemServico> create(@RequestBody OrdemServico ordem) {
    OrdemServico novaOrdem = ordemServicoService.abrir(ordem);

    return ResponseEntity.status(HttpStatus.CREATED).body(novaOrdem);
  }

  @GetMapping
  public List<OrdemServico> readAll() {
    return ordemServicoService.buscarTodos();
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrdemServico> readById(@PathVariable Long id) {
    OrdemServico ordem = ordemServicoService.buscarPorId(id);

    if (ordem == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(ordem);
  }

  @PutMapping("/{id}/finalizar")
  public ResponseEntity<OrdemServico> finalizar(@PathVariable Long id) {
    OrdemServico ordem = ordemServicoService.finalizar(id);

    if (ordem == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(ordem);
  }

}
