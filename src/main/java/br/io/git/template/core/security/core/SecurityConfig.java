package br.io.git.template.core.security.core;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JpaJwtAuthenticationConverter jpaJwtAuthenticationConverter;

    public SecurityConfig(JpaJwtAuthenticationConverter jpaJwtAuthenticationConverter) {
        this.jpaJwtAuthenticationConverter = jpaJwtAuthenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // 1. Desabilita proteção CSRF e CORS padrão, pois APIs Stateless usando JWT não sofrem esse tipo de ataque baseado em sessão/cookies
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configure(http))

                // 2. Garante política de sessão 100% STATELESS (Sem estado no servidor)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Regras de autorização de rotas
                .authorizeHttpRequests(auth -> auth
                        // Permite livre acesso aos endpoints de Observabilidade (Actuator/Prometheus) e documentação técnica
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // Restringe qualquer outra rota do ecossistema empresarial
                        .anyRequest().authenticated()
                )

                // 4. Configura o microserviço como um Resource Server OAuth2
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jpaJwtAuthenticationConverter))
                )

                .build();
    }
}
