package br.io.git.template.domain.service;

import br.io.git.template.core.exception.NegocialException;
import br.io.git.template.domain.model.HardwareDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class HardwareService {
    private static final Logger log = LoggerFactory.getLogger(HardwareService.class);

    @CircuitBreaker(name = "backendBff", fallbackMethod = "fallbackCadastroHardware")
    public String cadastrarComponente(HardwareDTO hardware) {
        log.info("Iniciando processamento do componente de hardware: {}", hardware.description());

        // Regra de Negócio Pura (Demonstrando a BusinessException)
        if (hardware.description().contains("RTX 4090") && hardware.precoBase().doubleValue() < 10000) {
            throw new NegocialException(
                    "Alerta de Fraude: Preço base incompatível com a categoria do componente de alto desempenho.",
                    HttpStatus.UNPROCESSABLE_ENTITY
            );
        }

        // Simulação de Integração Externa (que poderia falhar e abrir o circuito)
        simularChamadaFornecedorExterno();

        String codigoRegistro = UUID.randomUUID().toString();
        log.info("Componente cadastrado com sucesso com ID: {}", codigoRegistro);

        return codigoRegistro;
    }

    /**
     * Método de Fallback executado automaticamente pelo Resilience4j caso o circuito
     * esteja ABERTO ou a chamada principal lance uma exceção (como timeout).
     */
    private String fallbackCadastroHardware(HardwareDTO hardware, Throwable exception) {
        log.warn("Circuito Aberto ou Falha Crítica! Executando fallback para o componente: {}. Motivo: {}",
                hardware.description(), exception.getMessage());

        // Em um cenário real, você poderia salvar na fila de um Apache Kafka/RabbitMQ para processamento assíncrono posterior
        return "PENDENTE_PROCESSAMENTO_ASSINCRONO";
    }

    private void simularChamadaFornecedorExterno() {
        // Simula uma pequena latência do mundo real (ex: verificação de estoque no distribuidor)
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
