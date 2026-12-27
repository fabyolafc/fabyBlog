package org.generation.blogPessoal.seguranca;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.generation.blogPessoal.model.Usuario;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Identifica quem fez a requisição pelo token do cabeçalho Authorization. */
public class TokenFilter extends OncePerRequestFilter {

	private final TokenService tokenService;

	public TokenFilter(TokenService tokenService) {
		this.tokenService = tokenService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
			throws ServletException, IOException {

		String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);

		if (cabecalho != null && cabecalho.startsWith(TokenService.PREFIXO)) {
			Optional<Usuario> usuario = tokenService.conferir(cabecalho);

			// Mesmo nas rotas públicas: assim o front-end percebe que a sessão acabou
			if (usuario.isEmpty()) {
				resposta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				return;
			}

			SecurityContextHolder.getContext().setAuthentication(
					new UsernamePasswordAuthenticationToken(usuario.get().getUsuario(), null, List.of()));
		}

		cadeia.doFilter(requisicao, resposta);
	}

}
