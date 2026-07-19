package br.io.git.template.domain.controller;

import br.io.git.template.domain.model.HardwareDTO;
import br.io.git.template.domain.service.HardwareService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    private final HardwareService hardwareService;

    public HardwareController(HardwareService hardwareService) {
        this.hardwareService = hardwareService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Exige que o JWT extraído e validado no Keycloak/Banco contenha essa role
    @RateLimiter(name = "globalLimiter") // Restringe o número de requisições por segundo (definido no application.yml)
    public ResponseEntity<Map<String, String>> cadastrar(
            @Valid @RequestBody HardwareDTO hardwareRequest) {

        String idGerado = hardwareService.cadastrarComponente(hardwareRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensagem", "Requisição recebida com sucesso.",
                        "protocolo", idGerado
                ));
    }
}
