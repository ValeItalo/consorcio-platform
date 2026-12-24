package com.consorcioplatform.assembleia;

import com.consorcioplatform.apuracao.dominio.ApuradorSorteio;
import com.consorcioplatform.apuracao.dominio.CotaParticipante;
import com.consorcioplatform.apuracao.dominio.EntradaApuracao;
import com.consorcioplatform.apuracao.dominio.ResultadoApuracao;
import com.consorcioplatform.apuracao.dominio.SituacaoCotaDominio;
import com.consorcioplatform.apuracao.dominio.TipoResultadoApuracao;
import com.consorcioplatform.comum.ErroApiException;
import com.consorcioplatform.cota.Cota;
import com.consorcioplatform.cota.CotaRepository;
import com.consorcioplatform.cota.SituacaoCota;
import com.consorcioplatform.grupo.Grupo;
import com.consorcioplatform.grupo.GrupoRepository;
import com.consorcioplatform.grupo.GrupoService;
import com.consorcioplatform.grupo.ModalidadeContemplacao;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssembleiaService {

    private static final TypeReference<List<String>> LISTA_STRINGS = new TypeReference<>() {
    };

    private final GrupoService grupoService;
    private final GrupoRepository grupoRepository;
    private final CotaRepository cotaRepository;
    private final AssembleiaRepository assembleiaRepository;
    private final ApuradorSorteio apuradorSorteio;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public AssembleiaService(
            GrupoService grupoService,
            GrupoRepository grupoRepository,
            CotaRepository cotaRepository,
            AssembleiaRepository assembleiaRepository,
            ApuradorSorteio apuradorSorteio,
            ObjectMapper objectMapper,
            Clock clock) {
        this.grupoService = grupoService;
        this.grupoRepository = grupoRepository;
        this.cotaRepository = cotaRepository;
        this.assembleiaRepository = assembleiaRepository;
        this.apuradorSorteio = apuradorSorteio;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional
    public AssembleiaResponse apurar(UUID grupoId, ApurarAssembleiaRequest request) {
        Grupo grupo = grupoService.carregarGrupo(grupoId);

        if (!grupo.permiteModalidade(ModalidadeContemplacao.SORTEIO)) {
            throw new ErroApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "MODALIDADE_NAO_PERMITIDA",
                    "Grupo não permite contemplação por SORTEIO");
        }

        if (assembleiaRepository.existsByGrupoIdAndNumero(grupoId, request.numero())) {
            throw new ErroApiException(
                    HttpStatus.CONFLICT,
                    "ASSEMBLEIA_DUPLICADA",
                    "Já existe apuração para a assembleia " + request.numero() + " neste grupo");
        }

        List<Cota> cotasEntidades = cotaRepository.findByGrupoIdOrderByNumeroAsc(grupoId);
        List<CotaParticipante> cotasDominio = cotasEntidades.stream()
                .map(c -> new CotaParticipante(
                        c.getNumero(),
                        c.getSituacao() == SituacaoCota.ADIMPLENTE
                                ? SituacaoCotaDominio.ADIMPLENTE
                                : SituacaoCotaDominio.INADIMPLENTE,
                        c.isContemplada()))
                .toList();

        EntradaApuracao entrada;
        ResultadoApuracao resultado;
        try {
            entrada = new EntradaApuracao(
                    grupo.getTamanho(),
                    grupo.getValorCredito(),
                    grupo.getFundoDisponivel(),
                    grupo.getEstrategiaAproximacao(),
                    request.premiosLoteriaFederal(),
                    cotasDominio);
            resultado = apuradorSorteio.apurar(entrada);
        } catch (IllegalArgumentException ex) {
            throw new ErroApiException(HttpStatus.BAD_REQUEST, "PREMIOS_INVALIDOS", ex.getMessage());
        }

        Instant agora = clock.instant();
        Assembleia assembleia = new Assembleia(
                UUID.randomUUID(),
                grupoId,
                request.numero(),
                request.dataAssembleia(),
                agora,
                resultado.versaoRegras(),
                serializar(request.premiosLoteriaFederal()),
                serializar(entrada),
                serializar(resultado),
                agora
        );

        try {
            assembleiaRepository.saveAndFlush(assembleia);
        } catch (DataIntegrityViolationException ex) {
            throw new ErroApiException(
                    HttpStatus.CONFLICT,
                    "ASSEMBLEIA_DUPLICADA",
                    "Já existe apuração para a assembleia " + request.numero() + " neste grupo");
        }

        if (resultado.resultado() == TipoResultadoApuracao.CONTEMPLADA) {
            Cota cotaContemplada = cotasEntidades.stream()
                    .filter(c -> c.getNumero() == resultado.cotaContemplada())
                    .findFirst()
                    .orElseThrow();
            cotaContemplada.marcarContemplada(request.numero());
            cotaRepository.saveAndFlush(cotaContemplada);

            grupo.atualizarFundoDisponivel(resultado.fundoRestante());
            grupoRepository.saveAndFlush(grupo);
        }

        return AssembleiaResponse.de(
                assembleia,
                request.premiosLoteriaFederal(),
                grupo.getEstrategiaAproximacao(),
                resultado);
    }

    @Transactional(readOnly = true)
    public List<AssembleiaResumoResponse> listar(UUID grupoId) {
        grupoService.carregarGrupo(grupoId);
        return assembleiaRepository.findByGrupoIdOrderByNumeroAsc(grupoId).stream()
                .map(a -> {
                    ResultadoApuracao res = desserializar(a.getResultadoJson(), ResultadoApuracao.class);
                    return new AssembleiaResumoResponse(
                            a.getNumero(),
                            a.getDataAssembleia(),
                            res.resultado(),
                            res.cotaContemplada());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public AssembleiaResponse buscar(UUID grupoId, int numero) {
        grupoService.carregarGrupo(grupoId);
        Assembleia assembleia = carregarAssembleia(grupoId, numero);
        EntradaApuracao entrada = desserializar(assembleia.getEntradaJson(), EntradaApuracao.class);
        ResultadoApuracao resultado = desserializar(assembleia.getResultadoJson(), ResultadoApuracao.class);
        List<String> premios = desserializarPremios(assembleia.getPremiosLoteriaFederal());
        return AssembleiaResponse.de(assembleia, premios, entrada.estrategia(), resultado);
    }

    @Transactional(readOnly = true)
    public VerificacaoAssembleiaResponse verificar(UUID grupoId, int numero) {
        grupoService.carregarGrupo(grupoId);
        Assembleia assembleia = carregarAssembleia(grupoId, numero);

        if (!ApuradorSorteio.VERSAO_REGRAS.equals(assembleia.getVersaoRegras())) {
            return new VerificacaoAssembleiaResponse.Ignorada(
                    null,
                    "VERSAO_DE_REGRAS_DIFERENTE",
                    assembleia.getVersaoRegras(),
                    ApuradorSorteio.VERSAO_REGRAS);
        }

        EntradaApuracao entrada = desserializar(assembleia.getEntradaJson(), EntradaApuracao.class);
        ResultadoApuracao original = desserializar(assembleia.getResultadoJson(), ResultadoApuracao.class);
        ResultadoApuracao recalculado = apuradorSorteio.apurar(entrada);

        return new VerificacaoAssembleiaResponse.Executada(
                original.equals(recalculado),
                original,
                recalculado);
    }

    private Assembleia carregarAssembleia(UUID grupoId, int numero) {
        return assembleiaRepository.findByGrupoIdAndNumero(grupoId, numero)
                .orElseThrow(() -> new ErroApiException(
                        HttpStatus.NOT_FOUND,
                        "ASSEMBLEIA_NAO_ENCONTRADA",
                        "Assembleia " + numero + " não encontrada no grupo"));
    }

    private String serializar(Object valor) {
        try {
            return objectMapper.writeValueAsString(valor);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Falha ao serializar snapshot de auditoria", ex);
        }
    }

    private <T> T desserializar(String json, Class<T> tipo) {
        try {
            return objectMapper.readValue(json, tipo);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Falha ao desserializar snapshot de auditoria", ex);
        }
    }

    private List<String> desserializarPremios(String json) {
        try {
            return objectMapper.readValue(json, LISTA_STRINGS);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Falha ao desserializar prêmios da auditoria", ex);
        }
    }
}
