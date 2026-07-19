package br.io.git.template.core.exception;

import io.micrometer.tracing.CurrentTraceContext;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final Tracer tracer;

    public GlobalExceptionHandler(Tracer tracer) {
        this.tracer = tracer;
    }

    /**
     * Captura exceções customizadas de negócio (Erros de validação semântica - HTTP 4xx).
     */
    @ExceptionHandler(NegocialException.class)
    public ResponseEntity<Object> handleBusinessException(NegocialException ex, WebRequest request) {
        log.warn("Regra de negócio violada: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        problemDetail.setTitle("Violação de Regra de Negócio");
        problemDetail.setType(URI.create("https://api.empresa.com/errors/business-rule-violation"));

        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), ex.getStatus(), request);
    }

    /**
     * Trata erros de validação de payload (ex: campos obrigatórios ausentes usando @Valid).
     * Sobrescreve o comportamento padrão do ResponseEntityExceptionHandler para seguir a RFC 7807.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        log.warn("Falha na validação dos argumentos da requisição: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, "Um ou mais campos estão inválidos.");
        problemDetail.setTitle("Erro de Validação");
        problemDetail.setType(URI.create("https://api.empresa.com/errors/validation-failed"));

        // Extrai os campos inválidos e mapeia em uma estrutura de chave/valor
        Map<String, String> invalidFields = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> Optional.ofNullable(error.getDefaultMessage()).orElse("Campo inválido"),
                        (existing, replacement) -> existing // Evita duplicidade de chaves
                ));

        // Adiciona os detalhes dos campos nas propriedades estendidas da RFC 7807
        problemDetail.setProperty("invalid_fields", invalidFields);

        return handleExceptionInternal(ex, problemDetail, headers, status, request);
    }

    /**
     * Captura qualquer erro inesperado do sistema (HTTP 500 Internal Server Error).
     * Garante o mascaramento do stacktrace para evitar vazamento de dados de infraestrutura.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUncaughtException(Exception ex, WebRequest request) {
        String traceId = getTraceId();
        // O erro real e completo (com stacktrace) é logado internamente no servidor com segurança
        log.error("Erro não tratado capturado [TraceID: {}]", traceId, ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno inesperado no servidor. Por favor, tente novamente mais tarde ou contate o suporte."
        );
        problemDetail.setTitle("Erro Interno do Servidor");
        problemDetail.setType(URI.create("https://api.empresa.com/errors/internal-server-error"));

        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    /**
     * Método utilitário customizado para interceptar e injetar os metadados corporativos
     * (timestamp e traceId) em TODAS as respostas de erro geradas pelas estruturas acima.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        if (body instanceof ProblemDetail detail) {
            detail.setProperty("timestamp", Instant.now());
            detail.setProperty("traceId", getTraceId());
        }

        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    /**
     * Recupera o TraceID ativo do contexto do OpenTelemetry/Micrometer.
     */
    private String getTraceId() {
        return Optional.of(tracer.currentTraceContext())
                .map(CurrentTraceContext::context)
                .map(TraceContext::traceId)
                .orElse("N/A");
    }

}
