package org.generation.blogPessoal.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.generation.blogPessoal.model.RedefinicaoSenha;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.RedefinicaoSenhaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RedefinicaoSenhaService {

	private static final Duration VALIDADE = Duration.ofMinutes(15);
	private static final Duration INTERVALO_ENTRE_PEDIDOS = Duration.ofMinutes(1);
	private static final int MAX_TENTATIVAS = 5;

	private final SecureRandom random = new SecureRandom();

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private RedefinicaoSenhaRepository redefinicaoRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EmailService emailService;

	@Autowired
	private LimiteService limiteService;

	/** Não informa se o e-mail existe, para não expor quem tem cadastro. */
	public void solicitar(String email) {

		String codigo = String.format("%06d", random.nextInt(1_000_000));
		String hash = passwordEncoder.encode(codigo);

		Optional<Usuario> usuario = usuarioRepository.findByUsuario(email);
		if (usuario.isEmpty())
			return;

		Instant agora = Instant.now();
		RedefinicaoSenha pedido = redefinicaoRepository.findByUsuarioId(usuario.get().getId())
				.orElseGet(RedefinicaoSenha::new);

		if (pedido.getCriadoEm() != null && agora.isBefore(pedido.getCriadoEm().plus(INTERVALO_ENTRE_PEDIDOS)))
			return;

		pedido.setUsuarioId(usuario.get().getId());
		pedido.setCodigoHash(hash);
		pedido.setCriadoEm(agora);
		pedido.setTentativas(0);
		redefinicaoRepository.save(pedido);

		emailService.enviarCodigoRedefinicao(usuario.get().getUsuario(), usuario.get().getNome(), codigo,
				VALIDADE.toMinutes());
	}

	/** Retorna false para código errado, expirado, já usado ou com tentativas esgotadas. */
	@Transactional
	public boolean redefinir(String email, String codigo, String novaSenha) {

		Optional<Usuario> usuario = usuarioRepository.findByUsuario(email);
		if (usuario.isEmpty())
			return false;

		Optional<RedefinicaoSenha> pedido = redefinicaoRepository.findByUsuarioId(usuario.get().getId());
		if (pedido.isEmpty() || Instant.now().isAfter(pedido.get().getCriadoEm().plus(VALIDADE)))
			return false;

		if (redefinicaoRepository.registrarTentativa(pedido.get().getId(), MAX_TENTATIVAS) == 0)
			return false;

		if (!passwordEncoder.matches(codigo, pedido.get().getCodigoHash()))
			return false;

		usuario.get().setSenha(passwordEncoder.encode(novaSenha));
		usuarioRepository.save(usuario.get());
		redefinicaoRepository.delete(pedido.get());
		limiteService.limpar(UsuarioService.chaveDeLogin(email));
		return true;
	}

}
