package com.consorcioplatform.assembleia;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grupos/{grupoId}/assembleias")
public class AssembleiaController {

    private final AssembleiaService assembleiaService;

    public AssembleiaController(AssembleiaService assembleiaService) {
        this.assembleiaService = assembleiaService;
    }

    @PostMapping
    public ResponseEntity<AssembleiaResponse> apurar(
            @PathVariable UUID grupoId,
            @Valid @RequestBody ApurarAssembleiaRequest request) {
        AssembleiaResponse resposta = assembleiaService.apurar(grupoId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public List<AssembleiaResumoResponse> listar(@PathVariable UUID grupoId) {
        return assembleiaService.listar(grupoId);
    }

    @GetMapping("/{numero}")
    public AssembleiaResponse buscar(@PathVariable UUID grupoId, @PathVariable int numero) {
        return assembleiaService.buscar(grupoId, numero);
    }

    @GetMapping("/{numero}/verificacao")
    public VerificacaoAssembleiaResponse verificar(@PathVariable UUID grupoId, @PathVariable int numero) {
        return assembleiaService.verificar(grupoId, numero);
    }
}
