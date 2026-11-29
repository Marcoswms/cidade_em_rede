
package com.marcos.cidade_em_rede.service;

import com.marcos.cidade_em_rede.entity.HistoricoStatus;
import com.marcos.cidade_em_rede.entity.Ocorrencia;
import com.marcos.cidade_em_rede.enums.CategoriaOcorrencia;
import com.marcos.cidade_em_rede.enums.StatusOcorrencia;
import com.marcos.cidade_em_rede.exception.OcorrenciaEncerradaException;
import com.marcos.cidade_em_rede.repository.HistoricoStatusRepository;
import com.marcos.cidade_em_rede.repository.OcorrenciaRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoStatusRepository historicoStatusRepository;

    public OcorrenciaService(
            OcorrenciaRepository ocorrenciaRepository,
            HistoricoStatusRepository historicoStatusRepository) {

        this.ocorrenciaRepository = ocorrenciaRepository;
        this.historicoStatusRepository = historicoStatusRepository;
    }

    @Transactional
    public Ocorrencia registrarOcorrencia(Ocorrencia ocorrencia) {

        ocorrencia.setProtocolo(
                UUID.randomUUID().toString().replace("-", "").toUpperCase()
        );

        ocorrencia.setStatus(StatusOcorrencia.RECEBIDO);
        ocorrencia.setDataCriacao(LocalDateTime.now());

        Ocorrencia ocorrenciaSalva = ocorrenciaRepository.save(ocorrencia);

        HistoricoStatus historico = new HistoricoStatus();

        historico.setStatus(ocorrenciaSalva.getStatus());
        historico.setDataAlteracao(LocalDateTime.now());
        historico.setOcorrencia(ocorrenciaSalva);

        historicoStatusRepository.save(historico);

        return ocorrenciaSalva;
    }

    public List<Ocorrencia> listarOcorrencias() {
        return ocorrenciaRepository.findAll();
    }

    public Optional<Ocorrencia> buscarPorProtocolo(String protocolo) {
        return ocorrenciaRepository.findByProtocolo(protocolo);
    }

    public List<Ocorrencia> listarPorCategoria(CategoriaOcorrencia categoria) {
        return ocorrenciaRepository.findByCategoria(categoria);
    }

    public List<Ocorrencia> listarPorStatus(StatusOcorrencia status) {
        return ocorrenciaRepository.findByStatus(status);
    }

    public List<Ocorrencia> listarPorCategoriaEStatus(
            CategoriaOcorrencia categoria,
            StatusOcorrencia status) {

        return ocorrenciaRepository.findByCategoriaAndStatus(categoria, status);
    }

    public Page<Ocorrencia> listaOcorrenciasPaginadas(Pageable pageable) {
        return ocorrenciaRepository.findAll(pageable);
    }

    public Page<Ocorrencia> listarPorCategoriaPaginada(
            CategoriaOcorrencia categoria,
            Pageable pageable) {

        return ocorrenciaRepository.findByCategoria(categoria, pageable);
    }

    public Page<Ocorrencia> listarPorStatusPaginado(
            StatusOcorrencia status,
            Pageable pageable) {

        return ocorrenciaRepository.findByStatus(status, pageable);
    }

    public Page<Ocorrencia> listarPorCategoriaEStatusPaginadas(
            CategoriaOcorrencia categoria,
            StatusOcorrencia status,
            Pageable pageable) {

        return ocorrenciaRepository.findByCategoriaAndStatus(
                categoria, status, pageable
        );
    }

    public Optional<Ocorrencia> buscarPorId(Long id) {
        return ocorrenciaRepository.findById(id);
    }

    public List<HistoricoStatus> listarHistoricoPorOcorrencia(Long ocorrenciaId) {
        return historicoStatusRepository
                .findByOcorrenciaIdOrderByDataAlteracaoAsc(ocorrenciaId);
    }

    @Transactional
    public Optional<Ocorrencia> atualizarStatus(
            Long id,
            StatusOcorrencia novoStatus) {

        Optional<Ocorrencia> resultado = ocorrenciaRepository.findById(id);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Ocorrencia ocorrencia = resultado.get();

        if (ocorrencia.getStatus() == StatusOcorrencia.ENCERRADO) {
            throw new OcorrenciaEncerradaException(
                    "Não é possível alterar o status de uma ocorrência encerrada."
            );
        }

        if (ocorrencia.getStatus() == novoStatus) {
            return Optional.of(ocorrencia);
        }

        ocorrencia.setStatus(novoStatus);
        ocorrenciaRepository.save(ocorrencia);

        HistoricoStatus historico = new HistoricoStatus();

        historico.setStatus(novoStatus);
        historico.setDataAlteracao(LocalDateTime.now());
        historico.setOcorrencia(ocorrencia);

        historicoStatusRepository.save(historico);

        return Optional.of(ocorrencia);
    }

    public Optional<Ocorrencia> atualizarPorId(
            Long id,
            Ocorrencia dadosAtualizados) {

        return ocorrenciaRepository.findById(id)
                .map(ocorrencia -> {

                    ocorrencia.setDescricao(dadosAtualizados.getDescricao());
                    ocorrencia.setCategoria(dadosAtualizados.getCategoria());
                    ocorrencia.setLatitude(dadosAtualizados.getLatitude());
                    ocorrencia.setLongitude(dadosAtualizados.getLongitude());

                    return ocorrenciaRepository.save(ocorrencia);
                });
    }

    @Transactional
    public boolean deletarPorId(Long id) {

        if (!ocorrenciaRepository.existsById(id)) {
            return false;
        }

        if (historicoStatusRepository.existsByOcorrenciaId(id)) {
            return false;
        }

        ocorrenciaRepository.deleteById(id);

        return true;
    }
}