package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import javax.validation.Valid;

import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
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
	
	@GetMapping
	public ResponseEntity<List<Postagem>> getAll (){
		return ResponseEntity.ok(postagemRepository.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Postagem> getById(@PathVariable Long id) {
		return postagemRepository.findById(id)
			.map(resposta -> ResponseEntity.ok(resposta))
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/titulo/{titulo}")
	public ResponseEntity<List<Postagem>> getByTitulo(@PathVariable String titulo){
		return ResponseEntity.ok(postagemRepository.findAllByTituloContainingIgnoreCase(titulo));
	}

	/** A autoria vem sempre do login, nunca do corpo da requisição. */
	@PostMapping
	public ResponseEntity<Postagem> postPostagem (@Valid @RequestBody Postagem postagem, Principal principal){

		if (!temaExiste(postagem))
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

		// Com um id existente, o save sobrescreveria outra postagem
		postagem.setId(null);
		postagem.setUsuario(usuarioLogado(principal));

		return ResponseEntity.status(HttpStatus.CREATED).body(postagemRepository.save(postagem));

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

		postagem.setUsuario(existente.get().getUsuario());

		return ResponseEntity.ok(postagemRepository.save(postagem));

	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePostagem(@PathVariable Long id, Principal principal) {

		Optional<Postagem> existente = postagemRepository.findById(id);

		if (existente.isEmpty())
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		if (!ehAutor(existente.get(), principal))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		postagemRepository.deleteById(id);

		return ResponseEntity.noContent().build();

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
