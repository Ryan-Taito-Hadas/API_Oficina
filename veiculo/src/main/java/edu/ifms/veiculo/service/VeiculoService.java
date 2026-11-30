package edu.ifms.veiculo.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.ifms.veiculo.entity.Veiculo;
import edu.ifms.veiculo.repository.VeiculoRepository;

@Service
public class VeiculoService {

  private final VeiculoRepository veiculoRepository;

  public VeiculoService(VeiculoRepository veiculoRepository) {
    this.veiculoRepository = veiculoRepository;
  }

  public Veiculo cadastrar(Veiculo veiculo) {
    return veiculoRepository.save(veiculo);
  }

  public List<Veiculo> buscarTodos() {
    return veiculoRepository.findAll();
  }

  public Veiculo buscarPorId(Long id) {
    return veiculoRepository.findById(id).orElse(null);
  }

  public Veiculo atualizar(Long id, Veiculo veiculo) {
    Veiculo veiculoExistente = buscarPorId(id);

    if (veiculoExistente == null)
      return null;

    veiculoExistente.setPlaca(veiculo.getPlaca());
    veiculoExistente.setModelo(veiculo.getModelo());
    veiculoExistente.setAno(veiculo.getAno());
    veiculoExistente.setNomeCliente(veiculo.getNomeCliente());
    veiculoExistente.setTelefoneCliente(veiculo.getTelefoneCliente());
    veiculoExistente.setQuilometragem(veiculo.getQuilometragem());

    return veiculoRepository.save(veiculoExistente);
  }

  public boolean excluir(Long id) {
    if (! veiculoRepository.existsById(id))
      return false;

    veiculoRepository.deleteById(id);

    return true;
  }

  public void registrarRevisao(Long id, Integer quilometragem, LocalDate data) {
    Veiculo veiculo = buscarPorId(id);

    if (veiculo == null)
      return;

    if (quilometragem != null && (veiculo.getQuilometragem() == null || quilometragem > veiculo.getQuilometragem()))
      veiculo.setQuilometragem(quilometragem);

    veiculo.setDataUltimaRevisao(data);

    veiculoRepository.save(veiculo);
  }

}
