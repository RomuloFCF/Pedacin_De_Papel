package br.edu.uniesp.pedacin.internal.material.repository;

import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialEntity, Long> {

    boolean existsByNomeIgnoreCase(String nome);
}
