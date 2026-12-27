package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.generation.blogPessoal.model.Midia;
import org.generation.blogPessoal.model.MidiaParte;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Tema;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.MidiaRepository;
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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class MidiaControllerTest {

	private static final String AUTORA = "autora@email.com.br";
	private static final String OUTRA = "outrapessoa@email.com.br";
	private static final String SENHA = "senha12345";
	private static final int MB = MidiaParte.TAMANHO;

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
	private JdbcTemplate jdbc;

	private Tema tema;

	@BeforeEach
	void preparar() {
		limpar();
		usuarioService.cadastrarUsuario(new Usuario(0L, "Autora", AUTORA, SENHA, ""));
		usuarioService.cadastrarUsuario(new Usuario(0L, "Outra", OUTRA, SENHA, ""));
		tema = new Tema();
		tema.setDescricao("Leituras");
		tema = temaRepository.save(tema);
	}

	@AfterEach
	void limpar() {
		postagemRepository.deleteAll();
		midiaRepository.deleteAll();
		temaRepository.deleteAll();
		usuarioRepository.deleteAll();
	}

	private byte[] bytes(int tamanho, int... inicio) {
		byte[] b = new byte[tamanho];
		new Random(1).nextBytes(b);
		for (int i = 0; i < inicio.length; i++)
			b[i] = (byte) inicio[i];
		return b;
	}

	private byte[] foto(int tamanho) {
		return bytes(tamanho, 0xFF, 0xD8, 0xFF, 0xE0);
	}

	private byte[] video(int tamanho) {
		return bytes(tamanho, 0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2');
	}

	private ResponseEntity<Midia> enviar(String email, byte[] conteudo) {
		MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
		form.add("arquivo", new ByteArrayResource(conteudo) {
			@Override
			public String getFilename() {
				return "arquivo.jpg";
			}
		});
		return LoginTeste.como(rest, email, SENHA).postForEntity("/midias", form, Midia.class);
	}

	private String novaFoto(String email) {
		return enviar(email, foto(500)).getBody().getId();
	}

	private ResponseEntity<Postagem> postar(String email, HttpMethod verbo, Long id, List<String> midias) {
		Map<String, Object> corpo = new HashMap<>();
		corpo.put("id", id);
		corpo.put("titulo", "Um título qualquer");
		corpo.put("texto", "Um texto qualquer para o teste");
		corpo.put("tema", Map.of("id", tema.getId()));
		if (midias != null)
			corpo.put("midias", midias.stream().map(m -> Map.of("id", m)).collect(Collectors.toList()));
		return LoginTeste.como(rest, email, SENHA).exchange("/postagens", verbo, new HttpEntity<>(corpo), Postagem.class);
	}

	private List<String> ids(Postagem postagem) {
		return postagem.getMidias().stream().map(Midia::getId).collect(Collectors.toList());
	}

	private List<String> idsSalvos(Long postagem) {
		return ids(LoginTeste.como(rest, AUTORA, SENHA).getForObject("/postagens/" + postagem, Postagem.class));
	}

	private int partes() {
		return jdbc.queryForObject("select count(*) from tb_midia_partes", Integer.class);
	}

	private ResponseEntity<byte[]> ler(String id, String range) {
		HttpHeaders cabecalho = new HttpHeaders();
		if (range != null)
			cabecalho.set(HttpHeaders.RANGE, range);
		return rest.exchange("/midias/" + id, HttpMethod.GET, new HttpEntity<>(cabecalho), byte[].class);
	}

	@Test
	@DisplayName("Vídeo é lido inteiro ou em partes, sem login")
	void leituraDoArquivo() {
		byte[] original = video(2 * MB + 300);
		String id = enviar(AUTORA, original).getBody().getId();

		ResponseEntity<byte[]> inteiro = ler(id, null);
		assertEquals(200, inteiro.getStatusCodeValue());
		assertEquals("video/mp4", inteiro.getHeaders().getContentType().toString());
		assertArrayEquals(original, inteiro.getBody());

		ResponseEntity<byte[]> meio = ler(id, "bytes=" + (MB + 10) + "-");
		assertEquals(206, meio.getStatusCodeValue());
		assertEquals("bytes " + (MB + 10) + "-" + (2 * MB - 1) + "/" + original.length,
				meio.getHeaders().getFirst(HttpHeaders.CONTENT_RANGE));
		assertArrayEquals(Arrays.copyOfRange(original, MB + 10, 2 * MB), meio.getBody());

		assertArrayEquals(Arrays.copyOfRange(original, 5, 8), ler(id, "bytes=5-7").getBody());
		assertArrayEquals(Arrays.copyOfRange(original, original.length - 100, original.length),
				ler(id, "bytes=-100").getBody());
		assertEquals(416, ler(id, "bytes=99999999-").getStatusCodeValue());
		assertEquals(404, ler("nao-existe", null).getStatusCodeValue());
	}

	@Test
	@DisplayName("Recusa arquivo de outro formato, grande demais, acima da cota ou sem login")
	void enviosRecusados() {
		assertEquals(415, enviar(AUTORA, "<html><script>alert(1)</script></html>".getBytes()).getStatusCodeValue());
		assertEquals(413, enviar(AUTORA, foto(5 * MB + 1)).getStatusCodeValue());
		assertEquals(413, enviar(AUTORA, video(25 * MB + 1)).getStatusCodeValue());
		assertEquals(0, midiaRepository.count());

		String id = novaFoto(AUTORA);
		jdbc.update("update tb_midias set tamanho = ? where id = ?", 100L * MB, id);
		assertEquals(507, enviar(AUTORA, foto(500)).getStatusCodeValue());

		assertEquals(401, rest.postForEntity("/midias", new LinkedMultiValueMap<>(), Void.class).getStatusCodeValue());
	}

	@Test
	@DisplayName("Postagem guarda as mídias na ordem; editar troca e apagar limpa o banco")
	void midiasDaPostagem() {
		String a = novaFoto(AUTORA);
		String b = novaFoto(AUTORA);
		String c = novaFoto(AUTORA);

		ResponseEntity<Postagem> criada = postar(AUTORA, HttpMethod.POST, 0L, List.of(b, a));
		assertEquals(201, criada.getStatusCodeValue());
		Long id = criada.getBody().getId();
		assertEquals(List.of(b, a), idsSalvos(id));

		// sem o campo midias, nada muda
		assertEquals(200, postar(AUTORA, HttpMethod.PUT, id, null).getStatusCodeValue());
		assertEquals(List.of(b, a), idsSalvos(id));

		assertEquals(List.of(c, b), ids(postar(AUTORA, HttpMethod.PUT, id, List.of(c, b)).getBody()));
		assertEquals(List.of(c, b), idsSalvos(id));
		assertEquals(404, ler(a, null).getStatusCodeValue());
		assertEquals(2, partes());

		LoginTeste.como(rest, AUTORA, SENHA).delete("/postagens/" + id);
		assertEquals(0, midiaRepository.count());
		assertEquals(0, partes());
	}

	@Test
	@DisplayName("Postagem só com texto continua funcionando")
	void somenteTexto() {
		ResponseEntity<Postagem> criada = postar(AUTORA, HttpMethod.POST, 0L, null);
		assertEquals(201, criada.getStatusCodeValue());
		assertTrue(idsSalvos(criada.getBody().getId()).isEmpty());
	}

	@Test
	@DisplayName("Não dá para usar mídia de outra pessoa, de outra postagem ou mais de quatro")
	void midiasInvalidas() {
		String minha = novaFoto(AUTORA);
		assertEquals(400, postar(OUTRA, HttpMethod.POST, 0L, List.of(minha)).getStatusCodeValue());

		Long id = postar(AUTORA, HttpMethod.POST, 0L, List.of(minha)).getBody().getId();
		assertEquals(400, postar(AUTORA, HttpMethod.POST, 0L, List.of(minha)).getStatusCodeValue());

		List<String> cinco = List.of(novaFoto(AUTORA), novaFoto(AUTORA), novaFoto(AUTORA), novaFoto(AUTORA),
				novaFoto(AUTORA));
		assertEquals(400, postar(AUTORA, HttpMethod.PUT, id, cinco).getStatusCodeValue());
		assertEquals(List.of(minha), idsSalvos(id));
	}

	@Test
	@DisplayName("Arquivo enviado e não publicado some no envio seguinte, depois de um dia")
	void limpaAbandonadas() {
		String antiga = novaFoto(AUTORA);
		jdbc.update("update tb_midias set criada_em = dateadd('DAY', -2, criada_em) where id = ?", antiga);
		String nova = novaFoto(AUTORA);
		assertEquals(404, ler(antiga, null).getStatusCodeValue());
		assertEquals(200, ler(nova, null).getStatusCodeValue());
	}

}
