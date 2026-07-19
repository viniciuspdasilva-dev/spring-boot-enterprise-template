package br.io.git.template.core.logging;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.LogRecord;

@Component
public class McdLoggingFilter implements Filter {

    private static final String MDC_CLIENT_IP = "clientIp";
    private static final String MDC_USER_ID = "userId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest) {
            // 1. Extrai o IP real do cliente (considerando proxies ou API Gateways)
            String clientIp = Optional.ofNullable(httpRequest.getHeader("X-Forwarded-For"))
                    .orElse(request.getRemoteAddr());
            MDC.put(MDC_CLIENT_IP, clientIp);

            // 2. Simula a extração de um ID de usuário vindo de um Token JWT (se houver)
            String userId = Optional.ofNullable(httpRequest.getHeader("X-User-Id"))
                    .orElse("anonymous");
            MDC.put(MDC_USER_ID, userId);
        }

        try {
            // Continua a execução da requisição HTTP
            chain.doFilter(request, response);
        } finally {
            // MANDATÓRIO: Limpa o MDC após o fim da thread para evitar memory leaks e vazamento de contexto entre requisições
            MDC.remove(MDC_CLIENT_IP);
            MDC.remove(MDC_USER_ID);
        }
    }
}
