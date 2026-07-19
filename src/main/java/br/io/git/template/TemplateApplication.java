package br.io.git.template;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;

@SpringBootApplication
public class TemplateApplication {
    private static final Logger log = LoggerFactory.getLogger(TemplateApplication.class);

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(TemplateApplication.class);
        Environment env = app.run(args).getEnvironment();
        logApplicationStartup(env);
    }

    /**
     * Utilitário para gerar um log rico de inicialização.
     * Extremamente útil ao analisar logs de Pods em clusters orquestrados.
     */
    private static void logApplicationStartup(Environment env) {
        String protocol = Optional.ofNullable(env.getProperty("server.ssl.key-store")).map(key -> "https").orElse("http");
        String serverPort = env.getProperty("server.port", "8080");
        String contextPath = Optional.ofNullable(env.getProperty("server.servlet.context-path"))
                .filter(StringUtils::hasText)
                .orElse("/");
        String hostAddress = "localhost";

        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.warn("O nome do host não pôde ser determinado, utilizando 'localhost' como fallback");
        }

        String[] activeProfiles = env.getActiveProfiles().length == 0 ? env.getDefaultProfiles() : env.getActiveProfiles();

        log.info("""
                
                ----------------------------------------------------------
                \tAplicação '{}' inicializada com sucesso!
                \tURLs de Acesso:
                \tLocal: \t\t{}://localhost:{}{}
                \tExterna: \t{}://{}:{}{}
                \tPerfis Ativos: \t{}
                \tJava Version: \t{}
                ----------------------------------------------------------""",
                env.getProperty("spring.application.name", "Enterprise Template API"),
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath,
                activeProfiles,
                System.getProperty("java.version")
        );
    }
}
