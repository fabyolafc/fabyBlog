package org.generation.blogPessoal.service;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.MockServerRestTemplateCustomizer;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

public class EmailServiceTest {

	private final JavaMailSender smtp = mock(JavaMailSender.class);
	private final MockServerRestTemplateCustomizer brevo = new MockServerRestTemplateCustomizer();

	private EmailService servico(String chave) {
		return new EmailService(smtp, new RestTemplateBuilder(brevo), "blog@email.com", chave);
	}

	@Test
	@DisplayName("Com BREVO_API_KEY envia pela API do Brevo")
	void enviaPeloBrevo() {
		EmailService servico = servico("chave-teste");
		brevo.getServer().expect(requestTo("https://api.brevo.com/v3/smtp/email"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(header("api-key", "chave-teste"))
				.andExpect(jsonPath("$.sender.email").value("blog@email.com"))
				.andExpect(jsonPath("$.to[0].email").value("ana@email.com"))
				.andExpect(jsonPath("$.textContent", containsString("123456")))
				.andExpect(jsonPath("$.htmlContent", containsString("&lt;b&gt;Ana")))
				.andRespond(withStatus(HttpStatus.CREATED));

		servico.enviarCodigoRedefinicao("ana@email.com", "<b>Ana", "123456", 15);

		brevo.getServer().verify();
		verifyNoInteractions(smtp);
	}

	@Test
	@DisplayName("Sem BREVO_API_KEY envia por SMTP")
	void enviaPorSmtp() {
		servico("").enviarCodigoRedefinicao("ana@email.com", "Ana", "123456", 15);
		verify(smtp).send(any(SimpleMailMessage.class));
	}

}
