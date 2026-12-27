package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.generation.blogPessoal.model.Comentario;
import org.generation.blogPessoal.model.Curtida;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.ComentarioRepository;
import org.generation.blogPessoal.repository.CurtidaRepository;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.seguranca.Administracao;
import org.generation.blogPessoal.service.LimiteService;
import org.generation.blogPessoal.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Curtidas e comentários das postagens. */
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class InteracaoController {

	static final int MAX_COMENTARIOS_POR_MINUTO = 6;

	@Autowired
	private PostagemRepository postagemRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private CurtidaRepository curtidaRepository;

	@Autowired
	private ComentarioRepository comentarioRepository;

	@Autowired
	private LimiteService limiteService;

	@Autowired
	private NotificacaoService notificacaoService;

	@Autowired
	private Administracao administracao;

	@PutMapping("/postagens/{id}/curtida")
	public ResponseEntity<Void> curtir(@PathVariable Long id, Principal principal) {

		Postagem postagem = postagem(id);
		Usuario usuario = usuarioLogado(principal);

		if (!curtidaRepository.existsByPostagemIdAndUsuarioId(id, usuario.getId())) {
			try {
				curtidaRepository.saveAndFlush(new Curtida(postagem, usuario));
				notificacaoService.avisarCurtida(postagem, usuario);
			} catch (DataIntegrityViolationException e) {
				// dois cliques ao mesmo tempo: a curtida já foi registrada
			}
		}
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/postagens/{id}/curtida")
	public ResponseEntity<Void> descurtir(@PathVariable Long id, Principal principal) {
		Long usuarioId = usuarioLogado(principal).getId();
		curtidaRepository.descurtir(id, usuarioId);
		notificacaoService.desfazerCurtida(id, usuarioId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/postagens/{id}/comentarios")
	public ResponseEntity<List<Comentario>> listar(@PathVariable Long id) {
		postagem(id);
		return ResponseEntity.ok(comentarioRepository.findAllByPostagemIdOrderByIdAsc(id));
	}

	@PostMapping("/postagens/{id}/comentarios")
	public ResponseEntity<Comentario> comentar(@PathVariable Long id, @Valid @RequestBody Comentario comentario,
			Principal principal) {

		comentario.setId(null);
		comentario.setEditadoEm(null);
		comentario.setPostagem(postagem(id));
		comentario.setUsuario(usuarioLogado(principal));

		if (!limiteService.tentar("comentario:" + comentario.getUsuario().getId(), MAX_COMENTARIOS_POR_MINUTO,
				Duration.ofMinutes(1)))
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();

		Comentario salvo = comentarioRepository.save(comentario);
		notificacaoService.avisarComentario(salvo);
		return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
	}

	/** Só quem escreveu pode editar; a autora da postagem pode apenas apagar. */
	@PutMapping("/comentarios/{id}")
	public ResponseEntity<Comentario> editar(@PathVariable Long id, @Valid @RequestBody Comentario dados,
			Principal principal) {

		Comentario comentario = comentario(id);

		if (!comentario.getUsuario().getId().equals(usuarioLogado(principal).getId()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		if (!comentario.getTexto().equals(dados.getTexto())) {
			comentario.setTexto(dados.getTexto());
			comentario.setEditadoEm(LocalDateTime.now());
		}
		return ResponseEntity.ok(comentarioRepository.save(comentario));
	}

	/** Pode apagar quem escreveu o comentário, a autora da postagem ou a administradora. */
	@DeleteMapping("/comentarios/{id}")
	public ResponseEntity<Void> apagar(@PathVariable Long id, Principal principal) {

		Comentario comentario = comentario(id);
		Usuario usuario = usuarioLogado(principal);
		Long logado = usuario.getId();
		Usuario autoraDaPostagem = comentario.getPostagem().getUsuario();
		boolean pode = comentario.getUsuario().getId().equals(logado)
				|| (autoraDaPostagem != null && autoraDaPostagem.getId().equals(logado))
				|| administracao.ehAdmin(usuario);

		if (!pode)
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		comentarioRepository.delete(comentario);
		return ResponseEntity.noContent().build();
	}

	private Postagem postagem(Long id) {
		return postagemRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	private Comentario comentario(Long id) {
		return comentarioRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	private Usuario usuarioLogado(Principal principal) {
		return usuarioRepository.findByUsuario(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

}
