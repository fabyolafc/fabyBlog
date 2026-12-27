package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.generation.blogPessoal.model.Midia;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.MidiaRepository;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.RedefinicaoSenhaRepository;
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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.databind.JsonNode;

/** Notificações e exclusão da própria conta. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ContaTest {

	private static final String ADMIN = "admin@email.com.br"; // ADMIN_EMAIL em application.properties
	private static final String ANA = "ana@email.com.br";
	private static final String BIA = "bia@email.com.br";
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
	@Autowired
	private MidiaRepository midiaRepository;
	@Autowired
	private RedefinicaoSenhaRepository redefinicaoRepository;
	@Autowired
	private JdbcTemplate jdbc;

	private TestRestTemplate ana;
	private TestRestTemplate bia;
	private long tema;

	@BeforeEach
	void preparar() {
		limpar();
		for (String email : new String[] { ADMIN, ANA, BIA })
			usuarioService.cadastrarUsuario(new Usuario(0L, "Pessoa " + email.substring(0, 3), email, SENHA, ""));
		ana = LoginTeste.como(rest, ANA, SENHA);
		bia = LoginTeste.como(rest, BIA, SENHA);
		tema = criar(ana, "/temas", Map.of("descricao", "Leituras"));
	}

	@AfterEach
	void limpar() {
		redefinicaoRepository.deleteAll(); // outros testes podem deixar pedidos abertos
		postagemRepository.deleteAll();
		midiaRepository.deleteAll();
		temaRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	private int status(TestRestTemplate quem, HttpMethod verbo, String url, Object corpo) {
		return quem.exchange(url, verbo, new HttpEntity<>(corpo), String.class).getStatusCodeValue();
	}

	private long criar(TestRestTemplate quem, String url, Object corpo) {
		return quem.postForObject(url, corpo, JsonNode.class).get("id").asLong();
	}

	private String postar(TestRestTemplate quem, String... midias) {
		Map<String, Object> corpo = new HashMap<>();
		corpo.put("titulo", "Um título qualquer");
		corpo.put("texto", "Um texto para o teste");
		corpo.put("tema", Map.of("id", tema));
		if (midias.length > 0)
			corpo.put("midias", new Object[] { Map.of("id", midias[0]) });
		return "/postagens/" + criar(quem, "/postagens", corpo);
	}

	private String enviarFoto(TestRestTemplate quem) {
		byte[] foto = new byte[500];
		foto[0] = (byte) 0xFF;
		foto[1] = (byte) 0xD8;
		foto[2] = (byte) 0xFF;
		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
		form.add("arquivo", new ByteArrayResource(foto) {
			@Override
			public String getFilename() {
				return "foto.jpg";
			}
		});
		return quem.postForObject("/midias", form, Midia.class).getId();
	}

	private int naoLidas(TestRestTemplate quem) {
		return quem.getForObject("/notificacoes/nao-lidas", JsonNode.class).get("total").asInt();
	}

	private int linhas(String tabela) {
		return jdbc.queryForObject("select count(*) from " + tabela, Integer.class);
	}

	@Test
	@DisplayName("A autora é avisada de curtidas e comentários de outras pessoas")
	void notificacoes() {
		String post = postar(ana);

		status(ana, HttpMethod.PUT, post + "/curtida", null);
		criar(ana, post + "/comentarios", Map.of("texto", "Eu mesma"));
		assertEquals(0, naoLidas(ana));

		status(bia, HttpMethod.PUT, post + "/curtida", null);
		status(bia, HttpMethod.PUT, post + "/curtida", null);
		long comentario = criar(bia, post + "/comentarios", Map.of("texto", "Que lindo!"));
		assertEquals(2, naoLidas(ana));
		assertEquals(0, naoLidas(bia));

		String texto = ana.getForObject("/notificacoes", String.class);
		assertFalse(texto.contains("@email.com.br"));
		JsonNode avisos = ana.getForObject("/notificacoes", JsonNode.class);
		assertEquals("COMENTARIO", avisos.get(0).get("tipo").asText());
		assertEquals("Que lindo!", avisos.get(0).get("comentario").asText());
		assertEquals("Pessoa bia", avisos.get(0).get("autor").get("nome").asText());
		assertEquals("CURTIDA", avisos.get(1).get("tipo").asText());

		assertEquals(204, status(ana, HttpMethod.PUT, "/notificacoes/lidas", null));
		assertEquals(0, naoLidas(ana));
		assertTrue(ana.getForObject("/notificacoes", JsonNode.class).get(0).get("lida").asBoolean());

		// desfazer a ação retira o aviso
		status(bia, HttpMethod.DELETE, post + "/curtida", null);
		status(bia, HttpMethod.DELETE, "/comentarios/" + comentario, null);
		assertEquals(0, linhas("tb_notificacoes"));

		assertEquals(401, status(rest, HttpMethod.GET, "/notificacoes", null));
	}

	@Test
	@DisplayName("Excluir a conta apaga tudo da pessoa e preserva o que é dos outros")
	void excluirConta() {
		String daAna = postar(ana, enviarFoto(ana));
		enviarFoto(ana); // enviada e nunca publicada
		String daBia = postar(bia);
		criar(bia, daAna + "/comentarios", Map.of("texto", "Na página da Ana"));
		criar(ana, daBia + "/comentarios", Map.of("texto", "Na página da Bia"));
		status(ana, HttpMethod.PUT, daBia + "/curtida", null);
		status(bia, HttpMethod.PUT, daAna + "/curtida", null);
		rest.postForEntity("/usuarios/esqueci-senha", Map.of("usuario", ANA), Void.class);
		assertEquals(1, linhas("tb_redefinicoes_senha"));

		String url = "/usuarios/eu/excluir";
		assertEquals(401, status(rest, HttpMethod.POST, url, Map.of("senha", SENHA)));
		assertEquals(409, status(ana, HttpMethod.POST, url, Map.of("senha", "errada")));
		assertEquals(400, status(ana, HttpMethod.POST, url, Map.of()));
		assertTrue(usuarioRepository.findByUsuario(ANA).isPresent());

		assertEquals(204, status(ana, HttpMethod.POST, url, Map.of("senha", SENHA)));

		assertFalse(usuarioRepository.findByUsuario(ANA).isPresent());
		assertEquals(401, status(ana, HttpMethod.GET, "/usuarios/eu", null));
		assertEquals(404, status(rest, HttpMethod.GET, daAna, null));
		assertEquals(200, status(rest, HttpMethod.GET, daBia, null));
		assertEquals(1, postagemRepository.count());
		for (String tabela : new String[] { "tb_midias", "tb_midia_partes", "tb_comentarios", "tb_curtidas",
				"tb_notificacoes", "tb_redefinicoes_senha" })
			assertEquals(0, linhas(tabela), tabela);

		// o tema continua, porque a postagem da Bia usa
		assertTrue(rest.getForObject("/temas/" + tema, JsonNode.class).get("autorId").isNull());
	}

	@Test
	@DisplayName("A administradora não exclui a conta sem antes deixar o cargo")
	void administradora() {
		TestRestTemplate admin = LoginTeste.como(rest, ADMIN, SENHA);
		assertEquals(403, status(admin, HttpMethod.POST, "/usuarios/eu/excluir", Map.of("senha", SENHA)));
		assertTrue(usuarioRepository.findByUsuario(ADMIN).isPresent());
	}

}
