package org.generation.blogPessoal.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/** Cria e confere os tokens de login (JWT). O token leva só o id da pessoa, nunca a senha. */
@Service
public class TokenService {

	public static final String PREFIXO = "Bearer ";

	private static final Logger log = LoggerFactory.getLogger(TokenService.class);
	private static final Duration VALIDADE = Duration.ofDays(7);
	private static final int MIN_SEGREDO = 32;

	private final UsuarioRepository usuarioRepository;
	private final SecretKey chave;

	public TokenService(UsuarioRepository usuarioRepository, @Value("${JWT_SECRET:}") String segredo) {
		this.usuarioRepository = usuarioRepository;

		if (segredo.isBlank()) {
			log.warn("JWT_SECRET não definida: usando uma chave temporária. Todas as sessões caem a cada reinício.");
			this.chave = Keys.secretKeyFor(SignatureAlgorithm.HS256);
		} else if (segredo.length() < MIN_SEGREDO) {
			throw new IllegalStateException("JWT_SECRET precisa ter pelo menos " + MIN_SEGREDO + " caracteres");
		} else {
			this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
		}
	}

	public String gerar(Usuario usuario) {
		Instant agora = Instant.now();
		return PREFIXO + Jwts.builder()
				.setSubject(usuario.getId().toString())
				.claim("senha", versaoDaSenha(usuario))
				.setIssuedAt(Date.from(agora))
				.setExpiration(Date.from(agora.plus(VALIDADE)))
				.signWith(chave)
				.compact();
	}

	/** Vazio se o token for falso, estiver vencido ou for anterior à última troca de senha. */
	public Optional<Usuario> conferir(String cabecalho) {
		try {
			Claims dados = Jwts.parserBuilder().setSigningKey(chave).build()
					.parseClaimsJws(cabecalho.substring(PREFIXO.length())).getBody();
			return usuarioRepository.findById(Long.valueOf(dados.getSubject()))
					.filter(usuario -> versaoDaSenha(usuario).equals(dados.get("senha", String.class)));
		} catch (JwtException | IllegalArgumentException e) {
			return Optional.empty();
		}
	}

	/** Resumo do hash BCrypt: muda quando a senha muda e não permite descobri-la. */
	private static String versaoDaSenha(Usuario usuario) {
		try {
			byte[] resumo = MessageDigest.getInstance("SHA-256")
					.digest(usuario.getSenha().getBytes(StandardCharsets.UTF_8));
			return Base64.getUrlEncoder().withoutPadding().encodeToString(resumo).substring(0, 16);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

}
