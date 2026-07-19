# Spring Boot 3.x Enterprise Architecture Template

[![Java Version](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.x-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Architecture](https://img.shields.io/badge/Architecture-Modular__Clean-blue?style=for-the-badge)]()
[![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

Este repositório fornece um **Template de Arquitetura Base (Production-Ready Boilerplate)** altamente opinativo para a construção de microserviços corporativos utilizando **Java 21** e **Spring Boot 3.x**.

O objetivo principal deste projeto é mitigar o débito técnico decorrente da fragmentação de padrões em ecossistemas de microserviços, reduzindo o tempo de setup inicial de novas APIs de dias para minutos. Ele encapsula as melhores práticas de mercado em termos de **observabilidade distribuída, segurança resiliente, logs estruturados e tratamento padronizado de falhas**.

---

## 🚀 Pilares Arquiteturais & Funcionalidades

### 1. Observabilidade Avançada (OpenTelemetry & Micrometer)
*   **Distributed Tracing:** Integração nativa com OpenTelemetry para geração automática de `traceId` e `spanId` correlacionados em todas as requisições HTTP e logs.
*   **Métricas Promissores:** Endpoint `/actuator/prometheus` customizado e protegido para coleta automatizada de telemetria de JVM, Garbage Collector, pools de conexões (HikariCP) e tráfego HTTP.
*   **Painel Integrado:** Arquivos de provisionamento prontos para subir o ecossistema de monitoramento (**Prometheus, Jaeger e Grafana**).

### 2. Auditoria e Logs Estruturados (MDC & JSON Logging)
*   **Formato JSON Nativo:** Configuração via `logback-spring.xml` para saída estruturada em JSON, otimizada para ingestão centralizada em stacks como Grafana Loki, ELK (Elasticsearch, Logstash, Kibana) ou Datadog.
*   **Rastreabilidade via MDC:** Utilização do *Mapped Diagnostic Context* para injetar dinamicamente metadados críticos (`traceId`, `spanId`, `userId`, `clientIp`) em cada linha de log de forma transparente.

### 3. Resiliência de Malha e Tolerância a Falhas (Resilience4j)
*   **Circuit Breaker:** Proteção contra falhas em cascata ao consuming serviços externos instáveis.
*   **Rate Limiter Global:** Mecanismo de defesa nativo para prevenir abusos de tráfego, Denial of Service (DoS) e garantir o Fair Use dos recursos computacionais da aplicação.

### 4. Tratamento Padronizado de Exceções (RFC 7807)
*   **Problem Details for HTTP APIs:** Implementação do padrão especificado na **RFC 7807** utilizando as novas capacidades nativas do Spring Boot 3.x via `@RestControllerAdvice`.
*   **Anti-Leakage de Stacktrace:** Mascaramento completo de logs de depuração internos da JVM para o cliente final, retornando apenas contratos semânticos limpos e seguros em caso de falhas internas (`500 Internal Server Error`).

---

## 📐 Topologia e Fluxo de Dados

Abaixo está descrita a jornada de uma requisição HTTP através das camadas transversais de infraestrutura fornecidas por este template:

```mermaid
graph TD
    Client[Cliente / Gateway] -->|1. Requisição HTTP| API[Spring Boot Application]
    
    subgraph Core Infrastructure Filters
        API --> Security[Spring Security Filter: JWT validation]
        Security --> OTel[OpenTelemetry Filter: Trace/Span injection]
        OTel --> ErrorHandler[RFC 7807 Error Interceptor]
    end

    ErrorHandler --> CoreBusiness[REST Controller & Domain Layer]
    
    subgraph Observability Platform
        OTel -.->|Métricas / HTTP Scraping| Prometheus[Prometheus & Grafana]
        OTel -.->|Traces Distribuídos / gRPC| Jaeger[Jaeger / Zipkin]
        CoreBusiness -.->|Logs em JSON com MDC| Loki[Grafana Loki / ELK Stack]
    end