package edu.ifms.veiculo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.veiculo.entity.Veiculo;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

}
