package org.generation.blogPessoal.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.generation.blogPessoal.model.NotificacaoResposta;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Notificações de quem está logado(a). */
@RestController
@RequestMapping("/notificacoes")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class NotificacaoController {

	@Autowired
	private NotificacaoService notificacaoService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@GetMapping
	public ResponseEntity<List<NotificacaoResposta>> recentes(Principal principal) {
		return ResponseEntity.ok(notificacaoService.recentes(usuarioId(principal)));
	}

	@GetMapping("/nao-lidas")
	public ResponseEntity<Map<String, Long>> naoLidas(Principal principal) {
		return ResponseEntity.ok(Map.of("total", notificacaoService.naoLidas(usuarioId(principal))));
	}

	@PutMapping("/lidas")
	public ResponseEntity<Void> marcarLidas(Principal principal) {
		notificacaoService.marcarLidas(usuarioId(principal));
		return ResponseEntity.noContent().build();
	}

	private Long usuarioId(Principal principal) {
		return usuarioRepository.findByUsuario(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
	}

}
