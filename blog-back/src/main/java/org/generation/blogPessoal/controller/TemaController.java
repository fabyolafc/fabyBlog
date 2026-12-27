package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import org.generation.blogPessoal.model.Tema;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.seguranca.Administracao;

@RestController
@RequestMapping("/temas")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TemaController {

	@Autowired
	private TemaRepository temaRepository;

	@Autowired
	private PostagemRepository postagemRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private Administracao administracao;

	@GetMapping
	public ResponseEntity<List<Tema>> getAll(@RequestParam(defaultValue = "false") boolean comPostagens) {
		return ResponseEntity.ok(comPostagens ? temaRepository.findAllComPostagens() : temaRepository.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Tema> getById(@PathVariable Long id) {
		return temaRepository.findById(id)
			.map(resposta -> ResponseEntity.ok(resposta))
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/descricao/{descricao}")
	public ResponseEntity<List<Tema>> getByDescricao(@PathVariable String descricao) {
		return ResponseEntity.ok(temaRepository.findAllByDescricaoContainingIgnoreCase(descricao));
	}

	@PostMapping
	public ResponseEntity<Tema> postTema(@Valid @RequestBody Tema tema, Principal principal) {
		// Com um id existente, o save sobrescreveria outro tema
		tema.setId(null);
		tema.setUsuario(usuarioLogado(principal));
		return ResponseEntity.status(HttpStatus.CREATED).body(temaRepository.save(tema));
	}

	@PutMapping
	public ResponseEntity<Tema> putTema(@Valid @RequestBody Tema tema, Principal principal) {

		if (tema.getId() == null)
			return ResponseEntity.badRequest().build();

		Optional<Tema> existente = temaRepository.findById(tema.getId());

		if (existente.isEmpty())
			return ResponseEntity.notFound().build();

		if (!podeAlterar(existente.get(), principal))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		existente.get().setDescricao(tema.getDescricao());
		return ResponseEntity.ok(temaRepository.save(existente.get()));

	}

	/** Um tema com postagens não pode ser apagado (409). */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTema(@PathVariable Long id, Principal principal) {

		Optional<Tema> existente = temaRepository.findById(id);

		if (existente.isEmpty())
			return ResponseEntity.notFound().build();

		if (!podeAlterar(existente.get(), principal))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		if (postagemRepository.existsByTemaId(id))
			return ResponseEntity.status(HttpStatus.CONFLICT).build();

		temaRepository.deleteById(id);

		return ResponseEntity.noContent().build();
	}

	/** Quem criou o tema ou a administradora */
	private boolean podeAlterar(Tema tema, Principal principal) {
		Usuario logado = usuarioLogado(principal);
		return logado.getId().equals(tema.getAutorId()) || administracao.ehAdmin(logado);
	}

	private Usuario usuarioLogado(Principal principal) {
		return usuarioRepository.findByUsuario(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

}
