package com.consorcioplatform.cota;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CotaRepository extends JpaRepository<Cota, UUID> {

    List<Cota> findByGrupoIdOrderByNumeroAsc(UUID grupoId);

    Optional<Cota> findByGrupoIdAndNumero(UUID grupoId, int numero);

    boolean existsByGrupoIdAndNumero(UUID grupoId, int numero);
}
