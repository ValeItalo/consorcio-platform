package com.consorcioplatform.assembleia;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssembleiaRepository extends JpaRepository<Assembleia, UUID> {

    List<Assembleia> findByGrupoIdOrderByNumeroAsc(UUID grupoId);

    Optional<Assembleia> findByGrupoIdAndNumero(UUID grupoId, int numero);

    boolean existsByGrupoIdAndNumero(UUID grupoId, int numero);
}
