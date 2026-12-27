package org.generation.blogPessoal.controller;

import java.util.Map;

import org.generation.blogPessoal.model.UserLogin;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;

/** Faz login pela API e devolve um cliente que envia o token em todas as requisições. */
final class LoginTeste {

	private LoginTeste() {	}

	static TestRestTemplate como(TestRestTemplate rest, String email, String senha) {
		String token = rest.postForObject("/usuarios/logar", Map.of("usuario", email, "senha", senha), UserLogin.class)
				.getToken();
		return comToken(rest, token);
	}

	static TestRestTemplate comToken(TestRestTemplate rest, String token) {
		return new TestRestTemplate(new RestTemplateBuilder().rootUri(rest.getRootUri())
				.defaultHeader(HttpHeaders.AUTHORIZATION, token));
	}

}
