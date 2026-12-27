package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Tema;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.UsuarioService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class PostagemControllerTest {

	private static final String AUTORA = "autora@email.com.br";
	private static final String OUTRA = "outrapessoa@email.com.br";
	private static final String SENHA = "senha12345";

	@Autowired
	private TestRestTemplate rest;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private TemaRepository temaRepository;

	@Autowired
	private PostagemRepository postagemRepository;

	private Usuario autora;
	private Tema tema;

	@BeforeEach
	void preparar() {
		limpar();
		autora = usuarioService.cadastrarUsuario(new Usuario(0L, "Autora", AUTORA, SENHA, "")).get();
		Usuario outra = usuarioService.cadastrarUsuario(new Usuario(0L, "Outra", OUTRA, SENHA, "")).get();
		tema = new Tema();
		tema.setDescricao("Leituras");
		tema.setUsuario(outra);
		tema = temaRepository.save(tema);
	}

	@AfterEach
	void limpar() {
		postagemRepository.deleteAll();
		temaRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	private ResponseEntity<Postagem> enviar(String email, HttpMethod verbo, Long id, String titulo) {
		Map<String, Object> corpo = new HashMap<>();
		corpo.put("id", id);
		corpo.put("titulo", titulo);
		corpo.put("texto", "Um texto qualquer para o teste");
		corpo.put("tema", Map.of("id", tema.getId()));
		// sempre se declara como a autora; a API deve ignorar
		corpo.put("usuario", Map.of("id", autora.getId()));
		return LoginTeste.como(rest, email, SENHA).exchange("/postagens", verbo, new HttpEntity<>(corpo), Postagem.class);
	}

	private int apagar(String email, Long id) {
		return LoginTeste.como(rest, email, SENHA).exchange("/postagens/" + id, HttpMethod.DELETE, null, Void.class)
				.getStatusCodeValue();
	}

	private String autorNoBanco(Long id) {
		return postagemRepository.findById(id).get().getUsuario().getUsuario();
	}

	@Test
	@DisplayName("A autora cria, edita e apaga a própria postagem")
	void autoraGerenciaPostagem() {
		ResponseEntity<Postagem> criada = enviar(AUTORA, HttpMethod.POST, 0L, "Primeiro título");
		assertEquals(201, criada.getStatusCodeValue());
		Long id = criada.getBody().getId();

		ResponseEntity<Postagem> editada = enviar(AUTORA, HttpMethod.PUT, id, "Título editado");
		assertEquals(200, editada.getStatusCodeValue());
		assertEquals("Título editado", postagemRepository.findById(id).get().getTitulo());
		assertEquals(AUTORA, autorNoBanco(id));

		assertEquals(204, apagar(AUTORA, id));
		assertFalse(postagemRepository.existsById(id));
	}

	@Test
	@DisplayName("Outra pessoa não edita nem apaga a postagem")
	void outraPessoaNaoAltera() {
		Long id = enviar(AUTORA, HttpMethod.POST, 0L, "Título original").getBody().getId();

		assertEquals(403, enviar(OUTRA, HttpMethod.PUT, id, "Título invadido").getStatusCodeValue());
		assertEquals(403, apagar(OUTRA, id));
		assertTrue(postagemRepository.existsById(id));
		assertEquals("Título original", postagemRepository.findById(id).get().getTitulo());
	}

	@Test
	@DisplayName("Não dá para publicar em nome de outra pessoa nem sobrescrever pelo cadastro")
	void autoriaVemDoLogin() {
		Long id = enviar(AUTORA, HttpMethod.POST, 0L, "Título original").getBody().getId();

		Long nova = enviar(OUTRA, HttpMethod.POST, id, "Título da outra").getBody().getId();

		assertEquals(OUTRA, autorNoBanco(nova));
		assertEquals("Título original", postagemRepository.findById(id).get().getTitulo());
		assertEquals(AUTORA, autorNoBanco(id));
	}

	@Test
	@DisplayName("Tema com postagens não pode ser apagado; tema vazio pode")
	void temaComPostagensNaoEhApagado() {
		Long id = enviar(AUTORA, HttpMethod.POST, 0L, "Título original").getBody().getId();

		assertEquals(409, apagarTema());
		assertTrue(postagemRepository.existsById(id));
		assertTrue(temaRepository.existsById(tema.getId()));

		assertEquals(204, apagar(AUTORA, id));
		assertEquals(204, apagarTema());
		assertFalse(temaRepository.existsById(tema.getId()));
	}

	private int apagarTema() {
		return LoginTeste.como(rest, OUTRA, SENHA)
				.exchange("/temas/" + tema.getId(), HttpMethod.DELETE, null, Void.class).getStatusCodeValue();
	}

}
