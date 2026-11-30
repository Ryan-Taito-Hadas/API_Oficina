package edu.ifms.veiculo.controller;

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

import edu.ifms.veiculo.entity.Veiculo;
import edu.ifms.veiculo.service.VeiculoService;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

  private final VeiculoService veiculoService;

  public VeiculoController(VeiculoService veiculoService) {
    this.veiculoService = veiculoService;
  }

  @PostMapping
  public ResponseEntity<Veiculo> create(@RequestBody Veiculo veiculo) {
    Veiculo veiculoSalvo = veiculoService.cadastrar(veiculo);

    return ResponseEntity.status(HttpStatus.CREATED).body(veiculoSalvo);
  }

  @GetMapping
  public List<Veiculo> readAll() {
    return veiculoService.buscarTodos();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Veiculo> readById(@PathVariable Long id) {
    Veiculo veiculo = veiculoService.buscarPorId(id);

    if (veiculo == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(veiculo);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Veiculo> update(@PathVariable Long id, @RequestBody Veiculo veiculo) {
    Veiculo veiculoAtualizado = veiculoService.atualizar(id, veiculo);

    if (veiculoAtualizado == null)
      return ResponseEntity.notFound().build();

    return ResponseEntity.ok(veiculoAtualizado);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    boolean excluido = veiculoService.excluir(id);

    if (! excluido)
      return ResponseEntity.notFound().build();

    return ResponseEntity.noContent().build();
  }

}
