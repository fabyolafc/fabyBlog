package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.LimiteService;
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

/** Administradora, dona do tema, limite de tentativas e edição do perfil. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ModeracaoTest {

	private static final String ADMIN = "admin@email.com.br"; // ADMIN_EMAIL em application.properties
	private static final String ANA = "ana@email.com.br";
	private static final String BIA = "bia@email.com.br";
	private static final String SENHA = "senha12345";

	@Autowired
	private TestRestTemplate rest;
	@Autowired
	private UsuarioService usuarioService;
	@Autowired
	private LimiteService limiteService;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private TemaRepository temaRepository;
	@Autowired
	private PostagemRepository postagemRepository;
	@Autowired
	private JdbcTemplate jdbc;

	private TestRestTemplate admin;
	private TestRestTemplate ana;
	private TestRestTemplate bia;

	@BeforeEach
	void preparar() {
		limpar();
		for (String email : new String[] { ADMIN, ANA, BIA })
			usuarioService.cadastrarUsuario(new Usuario(0L, "Pessoa", email, SENHA, ""));
		admin = LoginTeste.como(rest, ADMIN, SENHA);
		ana = LoginTeste.como(rest, ANA, SENHA);
		bia = LoginTeste.como(rest, BIA, SENHA);
	}

	@AfterEach
	void limpar() {
		postagemRepository.deleteAll();
		temaRepository.deleteAll();
		usuarioRepository.deleteAll();
		limiteService.limpar("login:" + ANA);
	}

	private int status(TestRestTemplate quem, HttpMethod verbo, String url, Object corpo) {
		return quem.exchange(url, verbo, new HttpEntity<>(corpo), String.class).getStatusCodeValue();
	}

	private long criar(TestRestTemplate quem, String url, Object corpo) {
		return quem.postForObject(url, corpo, JsonNode.class).get("id").asLong();
	}

	private Map<String, Object> postagem(Long id, long tema) {
		Map<String, Object> corpo = new HashMap<>();
		corpo.put("id", id);
		corpo.put("titulo", "Um título qualquer");
		corpo.put("texto", "Um texto para o teste");
		corpo.put("tema", Map.of("id", tema));
		return corpo;
	}

	private UserLogin logar(String email) {
		return rest.postForObject("/usuarios/logar", Map.of("usuario", email, "senha", SENHA), UserLogin.class);
	}

	@Test
	@DisplayName("Só quem criou o tema ou a administradora o altera")
	void donaDoTema() {
		long tema = criar(ana, "/temas", Map.of("descricao", "Leituras"));

		assertEquals(403, status(bia, HttpMethod.PUT, "/temas", Map.of("id", tema, "descricao", "Invadido")));
		assertEquals(403, status(bia, HttpMethod.DELETE, "/temas/" + tema, null));
		assertEquals(200, status(ana, HttpMethod.PUT, "/temas", Map.of("id", tema, "descricao", "Livros")));

		// criar com o id de outro tema não sobrescreve nem toma o existente
		long novo = criar(bia, "/temas", Map.of("id", tema, "descricao", "Da Bia"));
		assertFalse(novo == tema);
		assertEquals("Livros", rest.getForObject("/temas/" + tema, JsonNode.class).get("descricao").asText());

		// tema antigo, sem dona registrada
		jdbc.update("update tb_temas set usuario_id = null where id = ?", tema);
		assertEquals(403, status(ana, HttpMethod.DELETE, "/temas/" + tema, null));
		assertEquals(204, status(admin, HttpMethod.DELETE, "/temas/" + tema, null));
		assertEquals(204, status(bia, HttpMethod.DELETE, "/temas/" + novo, null));
	}

	@Test
	@DisplayName("A administradora apaga postagens e comentários de outras pessoas, mas não os edita")
	void moderacao() {
		assertTrue(logar(ADMIN).isAdmin());
		assertFalse(logar(ANA).isAdmin());

		long tema = criar(ana, "/temas", Map.of("descricao", "Leituras"));
		long post = criar(ana, "/postagens", postagem(0L, tema));
		long comentario = criar(ana, "/postagens/" + post + "/comentarios", Map.of("texto", "Impróprio"));

		assertEquals(403, status(bia, HttpMethod.DELETE, "/comentarios/" + comentario, null));
		assertEquals(403, status(admin, HttpMethod.PUT, "/comentarios/" + comentario, Map.of("texto", "Outro")));
		assertEquals(403, status(admin, HttpMethod.PUT, "/postagens", postagem(post, tema)));

		assertEquals(204, status(admin, HttpMethod.DELETE, "/comentarios/" + comentario, null));
		assertEquals(204, status(admin, HttpMethod.DELETE, "/postagens/" + post, null));
	}

	@Test
	@DisplayName("Dez senhas erradas bloqueiam o login daquele e-mail, mesmo com a senha certa")
	void limiteDeLogin() {
		for (int i = 0; i < 10; i++)
			assertEquals(401, status(rest, HttpMethod.POST, "/usuarios/logar", Map.of("usuario", ANA, "senha", "errada")));

		assertEquals(429, status(rest, HttpMethod.POST, "/usuarios/logar", Map.of("usuario", ANA, "senha", SENHA)));
		assertEquals(200, status(rest, HttpMethod.POST, "/usuarios/logar", Map.of("usuario", BIA, "senha", SENHA)));
		// quem já estava com a sessão aberta continua
		assertEquals(200, status(ana, HttpMethod.GET, "/usuarios/eu", null));
	}

	@Test
	@DisplayName("Comentários em excesso são recusados")
	void limiteDeComentarios() {
		long tema = criar(ana, "/temas", Map.of("descricao", "Leituras"));
		String url = "/postagens/" + criar(ana, "/postagens", postagem(0L, tema)) + "/comentarios";

		for (int i = 0; i < InteracaoController.MAX_COMENTARIOS_POR_MINUTO; i++)
			assertEquals(201, status(bia, HttpMethod.POST, url, Map.of("texto", "Oi")));

		assertEquals(429, status(bia, HttpMethod.POST, url, Map.of("texto", "Oi")));
		assertEquals(201, status(ana, HttpMethod.POST, url, Map.of("texto", "Oi")));
	}

	@Test
	@DisplayName("Nome e foto mudam sem senha; trocar senha ou e-mail exige a atual")
	void edicaoDoPerfil() {
		Map<String, Object> dados = new HashMap<>();
		dados.put("id", logar(ANA).getId());
		dados.put("nome", "Ana Maria");
		dados.put("usuario", ANA);
		dados.put("foto", "");

		assertEquals(200, status(ana, HttpMethod.PUT, "/usuarios/atualizar", dados));
		assertEquals("Ana Maria", logar(ANA).getNome());
		assertEquals(200, status(ana, HttpMethod.GET, "/usuarios/eu", null));

		dados.put("senha", "novasenha1");
		assertEquals(409, status(ana, HttpMethod.PUT, "/usuarios/atualizar", dados));
		dados.put("senhaAtual", "errada");
		assertEquals(409, status(ana, HttpMethod.PUT, "/usuarios/atualizar", dados));
		dados.remove("senha");
		dados.put("usuario", "nova@email.com.br");
		assertEquals(409, status(ana, HttpMethod.PUT, "/usuarios/atualizar", dados));

		dados.put("usuario", ANA);
		dados.put("senha", "novasenha1");
		dados.put("senhaAtual", SENHA);
		assertEquals(200, status(ana, HttpMethod.PUT, "/usuarios/atualizar", dados));
		assertEquals(401, status(ana, HttpMethod.GET, "/usuarios/eu", null));
	}

}
