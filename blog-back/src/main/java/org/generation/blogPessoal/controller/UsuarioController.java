package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.generation.blogPessoal.model.AtualizarPerfilRequest;
import org.generation.blogPessoal.model.EsqueciSenhaRequest;
import org.generation.blogPessoal.model.ExcluirContaRequest;
import org.generation.blogPessoal.model.PerfilPublico;
import org.generation.blogPessoal.model.RedefinirSenhaRequest;
import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.RedefinicaoSenhaService;
import org.generation.blogPessoal.service.UsuarioService;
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

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UsuarioController {

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private RedefinicaoSenhaService redefinicaoSenhaService;

	@Autowired
	private UsuarioRepository usuarioRepository;
	
	@GetMapping("/all")
	public ResponseEntity <List<PerfilPublico>> getAll(){
		
		return ResponseEntity.ok(usuarioRepository.findAll().stream()
			.map(PerfilPublico::new).collect(Collectors.toList()));
		
	}

	/** Dados da própria conta, com o e-mail */
	@GetMapping("/eu")
	public ResponseEntity<Usuario> getEu(Principal principal) {
		return usuarioRepository.findByUsuario(principal.getName())
			.map(resposta -> ResponseEntity.ok(resposta))
			.orElse(ResponseEntity.notFound().build());
	}

	/** POST com a senha no corpo, que alguns servidores descartam em um DELETE. */
	@PostMapping("/eu/excluir")
	public ResponseEntity<Void> excluirConta(@Valid @RequestBody ExcluirContaRequest pedido, Principal principal) {
		usuarioService.excluirConta(principal.getName(), pedido.getSenha());
		return ResponseEntity.noContent().build();
	}

	/** Perfil público: não mostra o e-mail */
	@GetMapping("/{id}")
	public ResponseEntity<PerfilPublico> getById(@PathVariable Long id) {
		return usuarioRepository.findById(id)
			.map(resposta -> ResponseEntity.ok(new PerfilPublico(resposta)))
			.orElse(ResponseEntity.notFound().build());
	}
	
	@PostMapping("/logar")
	public ResponseEntity<UserLogin> login(@RequestBody Optional<UserLogin> usuarioLogin) {
		return usuarioService.autenticarUsuario(usuarioLogin)
			.map(resposta -> ResponseEntity.ok(resposta))
			.orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@PostMapping("/cadastrar")
	public ResponseEntity<Usuario> postUsuario(@Valid @RequestBody Usuario usuario) {

		return usuarioService.cadastrarUsuario(usuario)
			.map(resposta -> ResponseEntity.status(HttpStatus.CREATED).body(resposta))
			.orElse(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());

	}

	/** Devolve um token novo, porque trocar a senha invalida os anteriores. */
	@PutMapping("/atualizar")
	public ResponseEntity<UserLogin> putUsuario(@Valid @RequestBody AtualizarPerfilRequest dados,
			Principal principal) {
		return ResponseEntity.ok(usuarioService.atualizarUsuario(dados, principal.getName()));
	}

	/** Responde sempre 204, exista ou não o cadastro. */
	@PostMapping("/esqueci-senha")
	public ResponseEntity<Void> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest pedido) {
		redefinicaoSenhaService.solicitar(pedido.getUsuario());
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/redefinir-senha")
	public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest pedido) {
		return redefinicaoSenhaService.redefinir(pedido.getUsuario(), pedido.getCodigo(), pedido.getSenha())
			? ResponseEntity.noContent().build()
			: ResponseEntity.badRequest().build();
	}

}
