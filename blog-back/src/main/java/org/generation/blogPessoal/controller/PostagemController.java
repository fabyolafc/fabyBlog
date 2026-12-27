package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import org.generation.blogPessoal.model.Pagina;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.seguranca.Administracao;
import org.generation.blogPessoal.service.PostagemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

@RestController
@RequestMapping("/postagens") 
@CrossOrigin(origins = "*", allowedHeaders = "*") 
public class PostagemController {
	
	@Autowired 
	private PostagemRepository postagemRepository;
	
	@Autowired
	private TemaRepository temaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PostagemService postagemService;

	@Autowired
	private Administracao administracao;
	
	@GetMapping
	public ResponseEntity<Pagina<Postagem>> getAll(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "9") int tamanho, @RequestParam(required = false) Long tema,
			@RequestParam(required = false) Long autor, @RequestParam(required = false) String busca,
			Principal principal) {

		Page<Postagem> postagens = postagemService.listar(pagina, tamanho, tema, autor, busca);
		postagemService.completar(postagens.getContent(), email(principal));
		return ResponseEntity.ok(new Pagina<>(postagens));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Postagem> getById(@PathVariable Long id, Principal principal) {
		return postagemRepository.findById(id)
			.map(resposta -> ResponseEntity.ok(completa(resposta, principal)))
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/titulo/{titulo}")
	public ResponseEntity<List<Postagem>> getByTitulo(@PathVariable String titulo, Principal principal){
		return ResponseEntity.ok(postagemService.completar(
				postagemRepository.findAllByTituloContainingIgnoreCase(titulo), email(principal)));
	}

	/** A autoria vem sempre do login, nunca do corpo da requisição. */
	@PostMapping
	public ResponseEntity<Postagem> postPostagem (@Valid @RequestBody Postagem postagem, Principal principal){

		if (!temaExiste(postagem))
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(postagemService.criar(postagem, usuarioLogado(principal)));

	}

	@PutMapping
	public ResponseEntity<Postagem> putPostagem (@Valid @RequestBody Postagem postagem, Principal principal){

		if (postagem.getId() == null || !temaExiste(postagem))
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

		Optional<Postagem> existente = postagemRepository.findById(postagem.getId());

		if (existente.isEmpty())
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		if (!ehAutor(existente.get(), principal))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		return ResponseEntity.ok(completa(postagemService.editar(postagem.getId(), postagem), principal));

	}

	/** Pode apagar a autora ou, para moderar o blog, a administradora. */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePostagem(@PathVariable Long id, Principal principal) {

		Optional<Postagem> existente = postagemRepository.findById(id);

		if (existente.isEmpty())
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		if (!ehAutor(existente.get(), principal) && !administracao.ehAdmin(usuarioLogado(principal)))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		postagemRepository.deleteById(id);

		return ResponseEntity.noContent().build();

	}

	private Postagem completa(Postagem postagem, Principal principal) {
		return postagemService.completar(List.of(postagem), email(principal)).get(0);
	}

	/** Nulo para visitantes, já que a leitura é pública */
	private String email(Principal principal) {
		return principal == null ? null : principal.getName();
	}

	private boolean temaExiste(Postagem postagem) {
		return postagem.getTema() != null && postagem.getTema().getId() != null
				&& temaRepository.existsById(postagem.getTema().getId());
	}

	private Usuario usuarioLogado(Principal principal) {
		return usuarioRepository.findByUsuario(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
	}

	private boolean ehAutor(Postagem postagem, Principal principal) {
		return postagem.getUsuario() != null
				&& postagem.getUsuario().getId().equals(usuarioLogado(principal).getId());
	}

}
