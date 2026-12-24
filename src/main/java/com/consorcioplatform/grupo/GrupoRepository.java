package com.consorcioplatform.grupo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoRepository extends JpaRepository<Grupo, UUID> {

    List<Grupo> findBySessaoIdOrderByCriadoEmAsc(String sessaoId);

    Optional<Grupo> findByIdAndSessaoId(UUID id, String sessaoId);

    boolean existsBySessaoId(String sessaoId);
}
