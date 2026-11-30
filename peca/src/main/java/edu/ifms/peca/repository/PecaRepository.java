package edu.ifms.peca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.ifms.peca.entity.Peca;

public interface PecaRepository extends JpaRepository<Peca, Long> {

}
