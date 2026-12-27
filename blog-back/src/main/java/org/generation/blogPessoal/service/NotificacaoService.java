package org.generation.blogPessoal.service;

import java.util.List;
import java.util.stream.Collectors;

import org.generation.blogPessoal.model.Comentario;
import org.generation.blogPessoal.model.Notificacao;
import org.generation.blogPessoal.model.NotificacaoResposta;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.NotificacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {

	@Autowired
	private NotificacaoRepository notificacaoRepository;

	public void avisarCurtida(Postagem postagem, Usuario quem) {
		avisar(Notificacao.Tipo.CURTIDA, quem, postagem, null);
	}

	public void avisarComentario(Comentario comentario) {
		avisar(Notificacao.Tipo.COMENTARIO, comentario.getUsuario(), comentario.getPostagem(), comentario);
	}

	/** Ninguém é avisado do que fez na própria postagem. */
	private void avisar(Notificacao.Tipo tipo, Usuario quem, Postagem postagem, Comentario comentario) {
		Usuario autora = postagem.getUsuario();
		if (autora != null && !autora.getId().equals(quem.getId()))
			notificacaoRepository.save(new Notificacao(tipo, quem, postagem, comentario));
	}

	/** Descurtir retira o aviso; assim, curtir e descurtir várias vezes não acumula avisos. */
	public void desfazerCurtida(Long postagemId, Long autorId) {
		notificacaoRepository.apagar(postagemId, autorId, Notificacao.Tipo.CURTIDA);
	}

	public List<NotificacaoResposta> recentes(Long usuarioId) {
		return notificacaoRepository.findTop30ByDestinatarioIdOrderByIdDesc(usuarioId).stream()
				.map(NotificacaoResposta::new).collect(Collectors.toList());
	}

	public long naoLidas(Long usuarioId) {
		return notificacaoRepository.countByDestinatarioIdAndLidaFalse(usuarioId);
	}

	public void marcarLidas(Long usuarioId) {
		notificacaoRepository.marcarLidas(usuarioId);
	}

}
