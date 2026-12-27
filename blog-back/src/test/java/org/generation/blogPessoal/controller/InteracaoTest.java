package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.generation.blogPessoal.model.Tema;
import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.ComentarioRepository;
import org.generation.blogPessoal.repository.CurtidaRepository;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.PostagemService;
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
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;

/** Leitura pública, curtidas, comentários, paginação e token de login. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class InteracaoTest {

	private static final String AUTORA = "autora@email.com.br";
	private static final String LEITORA = "leitora@email.com.br";
	private static final String SENHA = "senha12345";

	@Autowired
	private TestRestTemplate visitante;
	@Autowired
	private UsuarioService usuarioService;
	@Autowired
	private PostagemService postagemService;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private TemaRepository temaRepository;
	@Autowired
	private PostagemRepository postagemRepository;
	@Autowired
	private ComentarioRepository comentarioRepository;
	@Autowired
	private CurtidaRepository curtidaRepository;
	@Autowired
	private JdbcTemplate jdbc;

	private TestRestTemplate autora;
	private TestRestTemplate leitora;
	private Long autoraId;
	private Tema tema;

	@BeforeEach
	void preparar() {
		limpar();
		autoraId = usuarioService.cadastrarUsuario(new Usuario(0L, "Autora", AUTORA, SENHA, "")).get().getId();
		usuarioService.cadastrarUsuario(new Usuario(0L, "Leitora", LEITORA, SENHA, ""));
		autora = LoginTeste.como(visitante, AUTORA, SENHA);
		leitora = LoginTeste.como(visitante, LEITORA, SENHA);
		tema = novoTema("Leituras");
	}

	@AfterEach
	void limpar() {
		postagemRepository.deleteAll();
		temaRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	private Tema novoTema(String descricao) {
		Tema novo = new Tema();
		novo.setDescricao(descricao);
		return temaRepository.save(novo);
	}

	private Map<String, Object> corpo(Long id, String titulo, String texto, Tema tema) {
		Map<String, Object> corpo = new HashMap<>();
		corpo.put("id", id);
		corpo.put("titulo", titulo);
		corpo.put("texto", texto);
		corpo.put("tema", Map.of("id", tema.getId()));
		return corpo;
	}

	private Long postar(TestRestTemplate quem, String titulo) {
		return quem.postForObject("/postagens", corpo(0L, titulo, "Um texto para o teste", tema), JsonNode.class)
				.get("id").asLong();
	}

	private JsonNode ler(TestRestTemplate quem, String url) {
		return quem.getForObject(url, JsonNode.class);
	}

	private int status(TestRestTemplate quem, HttpMethod verbo, String url, Object corpo) {
		return quem.exchange(url, verbo, new HttpEntity<>(corpo), String.class).getStatusCodeValue();
	}

	private List<String> titulos(String filtro) {
		List<String> titulos = new ArrayList<>();
		ler(visitante, "/postagens?" + filtro).get("itens").forEach(p -> titulos.add(p.get("titulo").asText()));
		return titulos;
	}

	@Test
	@DisplayName("Visitante lê tudo sem ver e-mails, mas não escreve")
	void leituraPublica() {
		Long id = postar(autora, "Aberta ao público");
		String url = "/postagens/" + id;
		leitora.postForObject(url + "/comentarios", Map.of("texto", "Adorei!"), String.class);

		for (String publica : List.of("/postagens", url, "/postagens/titulo/aberta", url + "/comentarios", "/temas",
				"/temas/" + tema.getId(), "/usuarios/" + autoraId)) {
			var resposta = visitante.getForEntity(publica, String.class);
			assertEquals(200, resposta.getStatusCodeValue(), publica);
			assertFalse(resposta.getBody().contains("@email.com.br"), publica);
		}

		assertEquals(401, status(visitante, HttpMethod.GET, "/usuarios/all", null));
		assertEquals(401, status(visitante, HttpMethod.GET, "/usuarios/eu", null));
		assertEquals(401, status(visitante, HttpMethod.PUT, url + "/curtida", null));
		assertEquals(401, status(visitante, HttpMethod.DELETE, url, null));
		assertEquals(401, status(visitante, HttpMethod.DELETE, "/temas/" + tema.getId(), null));

		assertEquals(AUTORA, ler(autora, "/usuarios/eu").get("usuario").asText());
		assertFalse(autora.getForObject("/usuarios/all", String.class).contains("@email.com.br"));
	}

	@Test
	@DisplayName("Curtir duas vezes conta uma; descurtir remove")
	void curtidas() {
		Long id = postar(autora, "Muito curtida");
		String url = "/postagens/" + id;

		assertEquals(204, status(leitora, HttpMethod.PUT, url + "/curtida", null));
		assertEquals(204, status(leitora, HttpMethod.PUT, url + "/curtida", null));
		assertEquals(204, status(autora, HttpMethod.PUT, url + "/curtida", null));
		assertEquals(2, ler(leitora, url).get("curtidas").asInt());
		assertTrue(ler(leitora, url).get("curtiu").asBoolean());
		assertFalse(ler(visitante, url).get("curtiu").asBoolean());
		assertEquals(2, ler(visitante, "/postagens").get("itens").get(0).get("curtidas").asInt());

		assertEquals(204, status(leitora, HttpMethod.DELETE, url + "/curtida", null));
		assertEquals(1, ler(leitora, url).get("curtidas").asInt());
		assertFalse(ler(leitora, url).get("curtiu").asBoolean());
		assertEquals(404, status(leitora, HttpMethod.PUT, "/postagens/999999/curtida", null));
	}

	@Test
	@DisplayName("Comentário: apaga quem escreveu ou a autora da postagem; some junto com a postagem")
	void comentarios() {
		Long id = postar(autora, "Com comentários");
		String url = "/postagens/" + id + "/comentarios";

		assertEquals(401, status(visitante, HttpMethod.POST, url, Map.of("texto", "Oi")));
		assertEquals(400, status(leitora, HttpMethod.POST, url, Map.of("texto", "   ")));
		assertEquals(400, status(leitora, HttpMethod.POST, url, Map.of("texto", "a".repeat(501))));

		long daLeitora = leitora.postForObject(url, Map.of("texto", "Primeiro"), JsonNode.class).get("id").asLong();
		long daAutora = autora.postForObject(url, Map.of("texto", "Segundo"), JsonNode.class).get("id").asLong();
		assertEquals("Leitora", ler(visitante, url).get(0).get("usuario").get("nome").asText());
		assertEquals(2, ler(visitante, "/postagens/" + id).get("comentarios").asInt());

		assertEquals(403, status(leitora, HttpMethod.DELETE, "/comentarios/" + daAutora, null));
		assertEquals(204, status(autora, HttpMethod.DELETE, "/comentarios/" + daLeitora, null));

		status(leitora, HttpMethod.PUT, "/postagens/" + id + "/curtida", null);
		assertEquals(204, status(autora, HttpMethod.DELETE, "/postagens/" + id, null));
		assertEquals(0, comentarioRepository.count());
		assertEquals(0, curtidaRepository.count());
	}

	@Test
	@DisplayName("Só quem escreveu edita o comentário")
	void edicaoDeComentario() {
		String url = "/postagens/" + postar(autora, "Com comentários") + "/comentarios";
		JsonNode original = leitora.postForObject(url, Map.of("texto", "Primeiro"), JsonNode.class);
		String comentario = "/comentarios/" + original.get("id").asLong();
		assertTrue(original.get("editadoEm").isNull());

		assertEquals(401, status(visitante, HttpMethod.PUT, comentario, Map.of("texto", "Invadido")));
		assertEquals(403, status(autora, HttpMethod.PUT, comentario, Map.of("texto", "Invadido")));
		assertEquals(400, status(leitora, HttpMethod.PUT, comentario, Map.of("texto", " ")));
		assertEquals(404, status(leitora, HttpMethod.PUT, "/comentarios/999999", Map.of("texto", "Oi")));

		// salvar sem mudar nada não marca como editado
		assertEquals(200, status(leitora, HttpMethod.PUT, comentario, Map.of("texto", "Primeiro")));
		assertTrue(ler(visitante, url).get(0).get("editadoEm").isNull());

		assertEquals(200, status(leitora, HttpMethod.PUT, comentario, Map.of("texto", "Corrigido")));
		JsonNode salvo = ler(visitante, url).get(0);
		assertEquals("Corrigido", salvo.get("texto").asText());
		assertEquals("Leitora", salvo.get("usuario").get("nome").asText());
		assertFalse(salvo.get("editadoEm").isNull());
	}

	@Test
	@DisplayName("Lista em páginas, com busca sem acento e filtros por tema e autora")
	void paginacaoEFiltros() {
		postar(autora, "Café da manhã");
		postar(leitora, "Desconto de 50%");
		Tema outro = novoTema("Viagens");
		novoTema("Vazio");
		autora.postForObject("/postagens", corpo(0L, "Praia de abril", "Sol e mar o dia todo", outro), String.class);

		JsonNode primeira = ler(visitante, "/postagens?tamanho=2");
		assertEquals(3, primeira.get("total").asInt());
		assertFalse(primeira.get("ultima").asBoolean());
		assertEquals(List.of("Praia de abril", "Desconto de 50%"), titulos("tamanho=2"));
		assertEquals(List.of("Café da manhã"), titulos("tamanho=2&pagina=1"));

		assertEquals(List.of("Café da manhã"), titulos("busca=CAFE"));
		assertEquals(List.of("Praia de abril"), titulos("busca=mar o"));
		assertEquals(List.of("Desconto de 50%"), titulos("busca=%"));
		assertEquals(List.of("Praia de abril"), titulos("tema=" + outro.getId()));
		assertEquals(List.of("Praia de abril", "Café da manhã"), titulos("autor=" + autoraId));
		assertEquals(2, ler(visitante, "/temas?comPostagens=true").size());

		// postagens antigas, de antes da coluna de busca
		jdbc.update("update tb_postagens set busca = null");
		assertEquals(List.of(), titulos("busca=cafe"));
		postagemService.prepararBuscaDasAntigas();
		assertEquals(List.of("Café da manhã"), titulos("busca=cafe"));
	}

	@Test
	@DisplayName("Editar mantém a data de publicação e aceita textos longos")
	void edicao() {
		Long id = postar(autora, "Título original");
		JsonNode antes = ler(visitante, "/postagens/" + id);
		assertTrue(antes.get("editadaEm").isNull());

		String longo = "a".repeat(20000);
		assertEquals(200, status(autora, HttpMethod.PUT, "/postagens", corpo(id, "Título editado", longo, tema)));
		assertEquals(400, status(autora, HttpMethod.PUT, "/postagens", corpo(id, "Título", longo + "a", tema)));

		JsonNode depois = ler(visitante, "/postagens/" + id);
		assertEquals(antes.get("data"), depois.get("data"));
		assertFalse(depois.get("editadaEm").isNull());
		assertEquals(longo, depois.get("texto").asText());
	}

	@Test
	@DisplayName("Token não leva a senha; falso, Basic ou anterior à troca de senha é recusado")
	void token() {
		UserLogin login = visitante.postForObject("/usuarios/logar", Map.of("usuario", AUTORA, "senha", SENHA),
				UserLogin.class);
		assertTrue(login.getToken().startsWith("Bearer "));

		TestRestTemplate falso = LoginTeste.comToken(visitante, login.getToken() + "x");
		assertEquals(401, status(falso, HttpMethod.GET, "/postagens", null));
		assertEquals(401, status(LoginTeste.comToken(visitante, "Bearer nada"), HttpMethod.GET, "/usuarios/eu", null));
		assertEquals(401, status(visitante.withBasicAuth(AUTORA, SENHA), HttpMethod.GET, "/usuarios/eu", null));

		UserLogin novo = autora.exchange("/usuarios/atualizar", HttpMethod.PUT,
				new HttpEntity<>(Map.of("id", autoraId, "nome", "Autora", "usuario", AUTORA, "senha", "outrasenha1",
						"senhaAtual", SENHA)),
				UserLogin.class).getBody();
		assertNotEquals(login.getToken(), novo.getToken());
		assertEquals(401, status(autora, HttpMethod.GET, "/usuarios/eu", null));
		assertEquals(200, status(LoginTeste.comToken(visitante, novo.getToken()), HttpMethod.GET, "/usuarios/eu", null));
	}

}
