package br.io.git.template.core.security.core;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public class UserSecurityRepository {
    // Na implementação real, você estenderia JpaRepository<Usuario, Long>
    public Optional<UsuarioSecurityDetails> findByEmailActive(String email) {
        // Simulando o retorno do banco de dados
        if ("arquiteto@empresa.com".equals(email)) {
            return Optional.of(new UsuarioSecurityDetails(email, true, Set.of("ROLE_ADMIN", "SCOPE_produtos:write")));
        }
        return Optional.empty();
    }
}

record UsuarioSecurityDetails(String email, boolean ativo, Set<String> permissoes) {}
