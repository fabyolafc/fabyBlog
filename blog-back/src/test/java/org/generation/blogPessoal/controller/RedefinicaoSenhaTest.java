package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.generation.blogPessoal.model.RedefinicaoSenha;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.RedefinicaoSenhaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.EmailService;
import org.generation.blogPessoal.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class RedefinicaoSenhaTest {

	private static final String EMAIL = "ana@email.com.br";

	@Autowired
	private TestRestTemplate rest;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private RedefinicaoSenhaRepository redefinicaoRepository;

	@MockBean
	private EmailService emailService;

	@BeforeEach
	void preparar() {
		redefinicaoRepository.deleteAll();
		usuarioRepository.deleteAll();
		usuarioService.cadastrarUsuario(new Usuario(0L, "Ana", EMAIL, "senhaantiga", ""));
	}

	private int post(String rota, Map<String, String> corpo) {
		return rest.postForEntity("/usuarios/" + rota, corpo, String.class).getStatusCodeValue();
	}

	private int redefinir(String codigo) {
		return post("redefinir-senha", Map.of("usuario", EMAIL, "codigo", codigo, "senha", "senhanova1"));
	}

	private String pedirCodigo() {
		assertEquals(204, post("esqueci-senha", Map.of("usuario", EMAIL)));
		ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
		verify(emailService).enviarCodigoRedefinicao(eq(EMAIL), any(), codigo.capture(), anyLong());
		return codigo.getValue();
	}

	private static String outro(String codigo) {
		return codigo.equals("000000") ? "000001" : "000000";
	}

	@Test
	@DisplayName("Redefine a senha e não aceita o mesmo código de novo")
	void redefineSenha() {
		String codigo = pedirCodigo();
		assertEquals(204, redefinir(codigo));
		assertEquals(401, post("logar", Map.of("usuario", EMAIL, "senha", "senhaantiga")));
		assertEquals(200, post("logar", Map.of("usuario", EMAIL, "senha", "senhanova1")));
		assertEquals(400, redefinir(codigo));
	}

	@Test
	@DisplayName("Bloqueia o código correto após 5 tentativas erradas")
	void limitaTentativas() {
		String codigo = pedirCodigo();
		for (int i = 0; i < 5; i++)
			assertEquals(400, redefinir(outro(codigo)));
		assertEquals(400, redefinir(codigo));
	}

	@Test
	@DisplayName("Recusa código expirado")
	void recusaExpirado() {
		String codigo = pedirCodigo();
		RedefinicaoSenha pedido = redefinicaoRepository.findAll().get(0);
		pedido.setCriadoEm(Instant.now().minus(Duration.ofMinutes(16)));
		redefinicaoRepository.save(pedido);
		assertEquals(400, redefinir(codigo));
	}

	@Test
	@DisplayName("E-mail sem cadastro recebe a mesma resposta e nada é enviado")
	void naoRevelaCadastro() {
		assertEquals(204, post("esqueci-senha", Map.of("usuario", "ninguem@email.com.br")));
		verify(emailService, never()).enviarCodigoRedefinicao(anyString(), any(), anyString(), anyLong());
	}

	@Test
	@DisplayName("Pedidos seguidos não disparam vários e-mails")
	void limitaPedidos() {
		post("esqueci-senha", Map.of("usuario", EMAIL));
		post("esqueci-senha", Map.of("usuario", EMAIL));
		verify(emailService, times(1)).enviarCodigoRedefinicao(anyString(), any(), anyString(), anyLong());
	}

	@Test
	@DisplayName("Aceita foto enviada como imagem")
	void aceitaFotoGrande() {
		String foto = "data:image/jpeg;base64," + "A".repeat(50000);
		assertEquals(201, post("cadastrar",
				Map.of("nome", "Bia", "usuario", "bia@email.com.br", "senha", "senha1234", "foto", foto)));
		assertEquals(foto, usuarioRepository.findByUsuario("bia@email.com.br").get().getFoto());
	}

}
