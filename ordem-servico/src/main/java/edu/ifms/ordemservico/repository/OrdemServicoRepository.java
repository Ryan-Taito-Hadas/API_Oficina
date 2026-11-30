package edu.ifms.ordemservico.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.ordemservico.entity.OrdemServico;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

}
