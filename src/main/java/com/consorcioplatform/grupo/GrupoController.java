package com.consorcioplatform.grupo;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping
    public ResponseEntity<GrupoResponse> criar(@Valid @RequestBody CriarGrupoRequest request) {
        GrupoResponse criado = grupoService.criar(request);
        URI location = URI.create("/api/grupos/" + criado.id());
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping("/{id}")
    public GrupoResponse buscarPorId(@PathVariable UUID id) {
        return grupoService.buscarPorId(id);
    }

    @GetMapping
    public List<GrupoResponse> listar() {
        return grupoService.listar();
    }

    @PatchMapping("/{id}/fundo")
    public GrupoResponse atualizarFundo(
            @PathVariable UUID id,
            @Valid @RequestBody AtualizarFundoRequest request) {
        return grupoService.atualizarFundo(id, request.fundoDisponivel());
    }
}
