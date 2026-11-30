package edu.ifms.peca.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ifms.peca.entity.Peca;
import edu.ifms.peca.service.PecaService;

@RestController
@RequestMapping("/pecas")
public class PecaController {

  private final PecaService pecaService;

  public PecaController(PecaService pecaService) {
    this.pecaService = pecaService;
  }

  @PostMapping
  public ResponseEntity<Peca> create(@RequestBody Peca peca) {
    Peca pecaSalva = pecaService.cadastrar(peca);

    return ResponseEntity.status(HttpStatus.CREATED).body(pecaSalva);
  }

  @GetMapping
  public List<Peca> readAll() {
    return pecaService.buscarTodos();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Peca> readById(@PathVariable Long id) {
    Peca peca = pecaService.buscarPorId(id);

    if (peca == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(peca);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Peca> update(@PathVariable Long id, @RequestBody Peca peca) {
    Peca pecaAtualizada = pecaService.atualizar(id, peca);

    if (pecaAtualizada == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(pecaAtualizada);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    boolean excluido = pecaService.excluir(id);

    if (! excluido)
      return ResponseEntity.notFound().build();

    return ResponseEntity.noContent().build();
  }

}
