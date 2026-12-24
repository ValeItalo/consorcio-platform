package com.consorcioplatform.cota;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos/{grupoId}/cotas")
public class CotaController {

    private final CotaService cotaService;

    public CotaController(CotaService cotaService) {
        this.cotaService = cotaService;
    }

    @PostMapping
    public ResponseEntity<CotaResponse> criar(
            @PathVariable UUID grupoId,
            @Valid @RequestBody CriarCotaRequest request) {
        CotaResponse criada = cotaService.criar(grupoId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping
    public List<CotaResponse> listar(@PathVariable UUID grupoId) {
        return cotaService.listarPorGrupo(grupoId);
    }

    @PatchMapping("/{numero}/situacao")
    public CotaResponse alterarSituacao(
            @PathVariable UUID grupoId,
            @PathVariable int numero,
            @Valid @RequestBody AtualizarSituacaoCotaRequest request) {
        return cotaService.alterarSituacao(grupoId, numero, request.situacao());
    }
}
