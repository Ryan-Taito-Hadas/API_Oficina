package edu.ifms.peca.service;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.ifms.peca.entity.Peca;
import edu.ifms.peca.repository.PecaRepository;

@Service
public class PecaService {

  private final PecaRepository pecaRepository;

  public PecaService(PecaRepository pecaRepository) {
    this.pecaRepository = pecaRepository;
  }

  public Peca cadastrar(Peca peca) {
    return pecaRepository.save(peca);
  }

  public List<Peca> buscarTodos() {
    return pecaRepository.findAll();
  }

  public Peca buscarPorId(Long id) {
    return pecaRepository.findById(id).orElse(null);
  }

  public Peca atualizar(Long id, Peca peca) {
    Peca pecaExistente = buscarPorId(id);

    if (pecaExistente == null)
      return null;

    pecaExistente.setNome(peca.getNome());
    pecaExistente.setPreco(peca.getPreco());
    pecaExistente.setQuantidadeEstoque(peca.getQuantidadeEstoque());

    return pecaRepository.save(pecaExistente);
  }

  public boolean excluir(Long id) {
    if (! pecaRepository.existsById(id))
      return false;

    pecaRepository.deleteById(id);

    return true;
  }

  public void baixarEstoque(Long id, Integer quantidade) {
    Peca peca = buscarPorId(id);

    if (peca == null)
      return;

    int novoEstoque = peca.getQuantidadeEstoque() - quantidade;

    peca.setQuantidadeEstoque(Math.max(novoEstoque, 0));

    pecaRepository.save(peca);
  }

}
