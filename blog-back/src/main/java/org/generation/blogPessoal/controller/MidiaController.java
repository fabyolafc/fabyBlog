package org.generation.blogPessoal.controller;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletResponse;

import org.generation.blogPessoal.model.Midia;
import org.generation.blogPessoal.model.MidiaParte;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.MidiaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.MidiaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/midias")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class MidiaController {

	@Autowired
	private MidiaService midiaService;

	@Autowired
	private MidiaRepository midiaRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	/** Guarda o arquivo; o id devolvido vai no campo "midias" da postagem. */
	@PostMapping
	public ResponseEntity<Midia> enviar(@RequestParam("arquivo") MultipartFile arquivo, Principal principal)
			throws IOException {

		Usuario autora = usuarioRepository.findByUsuario(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

		return ResponseEntity.status(HttpStatus.CREATED).body(midiaService.guardar(arquivo, autora.getId()));
	}

	/**
	 * Entrega o arquivo. É público porque as tags img e video não enviam o token.
	 * Os players pedem vídeos com o cabeçalho Range: cada resposta leva no máximo uma
	 * parte, e o player pede a continuação.
	 */
	@GetMapping("/{id}")
	public void ler(@PathVariable String id, @RequestHeader(value = HttpHeaders.RANGE, required = false) String range,
			HttpServletResponse resposta) throws IOException {

		Optional<Midia> existente = midiaRepository.findById(id);

		if (existente.isEmpty()) {
			resposta.setStatus(HttpStatus.NOT_FOUND.value());
			return;
		}

		Midia midia = existente.get();
		long total = midia.getTamanho();

		resposta.setHeader(HttpHeaders.ACCEPT_RANGES, "bytes");

		if (range == null) {
			prepararArquivo(resposta, midia);
			resposta.setContentLengthLong(total);
			for (int numero = 0; (long) numero * MidiaParte.TAMANHO < total; numero++)
				resposta.getOutputStream().write(midiaRepository.lerParte(id, numero));
			return;
		}

		long inicio;
		long fim;
		try {
			List<HttpRange> pedidos = HttpRange.parseRanges(range);
			inicio = pedidos.get(0).getRangeStart(total);
			fim = pedidos.get(0).getRangeEnd(total);
		} catch (IllegalArgumentException | IndexOutOfBoundsException e) {
			inicio = total;
			fim = total;
		}

		if (inicio >= total || inicio > fim) {
			resposta.setHeader(HttpHeaders.CONTENT_RANGE, "bytes */" + total);
			resposta.setStatus(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE.value());
			return;
		}

		int numero = (int) (inicio / MidiaParte.TAMANHO);
		int deslocamento = (int) (inicio % MidiaParte.TAMANHO);
		byte[] parte = midiaRepository.lerParte(id, numero);
		int quantidade = (int) Math.min(fim - inicio + 1, parte.length - deslocamento);

		prepararArquivo(resposta, midia);
		resposta.setStatus(HttpStatus.PARTIAL_CONTENT.value());
		resposta.setHeader(HttpHeaders.CONTENT_RANGE,
				"bytes " + inicio + "-" + (inicio + quantidade - 1) + "/" + total);
		resposta.setContentLength(quantidade);
		resposta.getOutputStream().write(parte, deslocamento, quantidade);
	}

	/** O conteúdo de um id nunca muda, então o navegador pode guardar em cache. */
	private void prepararArquivo(HttpServletResponse resposta, Midia midia) {
		resposta.setContentType(midia.getTipo());
		resposta.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=31536000, immutable");
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<Void> arquivoGrandeDemais() {
		return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
	}

}
