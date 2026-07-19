package br.io.git.template.core.security.core;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class JpaJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserSecurityRepository repository;

    public JpaJwtAuthenticationConverter(UserSecurityRepository repository) {
        this.repository = repository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // Tenta buscar no email, depois no preferred_username, e por fim no subject
        String email = jwt.getClaimAsString("email");
        if (email == null) {
            email = jwt.getClaimAsString("preferred_username");
        }
        if (email == null) {
            email = jwt.getSubject();
        }

        // Se o email extraído não for "arquiteto@empresa.com", o banco vai retornar vazio e lançar o 401
        UsuarioSecurityDetails usuario = repository.findByEmailActive(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não autorizado pelo banco: "));

        if (!usuario.ativo()) {
            throw new DisabledException("A conta deste usuário foi desativada.");
        }

        List<SimpleGrantedAuthority> authorities = usuario.permissoes().stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(email, jwt, authorities);
    }
}
