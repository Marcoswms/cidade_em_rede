
package com.marcos.cidade_em_rede.repository;

import com.marcos.cidade_em_rede.entity.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {

    List<HistoricoStatus> findByOcorrenciaIdOrderByDataAlteracaoAsc(Long ocorrenciaId);

    boolean existsByOcorrenciaId(Long ocorrenciaId);
}