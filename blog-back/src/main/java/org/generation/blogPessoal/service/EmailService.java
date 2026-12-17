package org.generation.blogPessoal.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.HtmlUtils;

/**
 * Envia pela API HTTP do Brevo quando há BREVO_API_KEY; sem ela, usa SMTP (Gmail).
 * O plano gratuito do Render bloqueia as portas de SMTP, por isso a API em produção.
 */
@Service
public class EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailService.class);
	private static final String BREVO_URL = "https://api.brevo.com/v3/smtp/email";
	private static final String BREVO_CONSULTA_URL = "https://api.brevo.com/v3/smtp/statistics/events?limit=1";
	private static final String NOME_REMETENTE = "Faby Blog";

	private final JavaMailSender mailSender;
	private final RestTemplate restTemplate;
	private final String remetente;
	private final String brevoApiKey;

	public EmailService(JavaMailSender mailSender, RestTemplateBuilder restTemplateBuilder,
			@Value("${spring.mail.username:}") String remetente, @Value("${BREVO_API_KEY:}") String brevoApiKey) {
		this.mailSender = mailSender;
		this.restTemplate = restTemplateBuilder
				.setConnectTimeout(Duration.ofSeconds(10))
				.setReadTimeout(Duration.ofSeconds(10))
				.build();
		this.remetente = remetente.trim();
		this.brevoApiKey = brevoApiKey.trim();
	}

	/**
	 * A chave do Brevo expira após 90 dias sem uso. Uma consulta a cada inicialização a mantém
	 * em uso (no plano gratuito, o Render religa a API quando alguém visita o site) e ainda
	 * mostra no log se a chave está funcionando.
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void manterChaveBrevoEmUso() {

		if (brevoApiKey.isEmpty()) {
			log.info("BREVO_API_KEY não definida: e-mails serão enviados por SMTP");
			return;
		}

		try {
			restTemplate.exchange(BREVO_CONSULTA_URL, HttpMethod.GET, new HttpEntity<>(cabecalhosBrevo()), Void.class);
			log.info("Chave do Brevo aceita");
		} catch (RuntimeException e) {
			log.error("O Brevo não aceitou a consulta com a BREVO_API_KEY: {}", e.getMessage());
		}
	}

	/** Assíncrono para que o tempo de resposta não revele se o e-mail está cadastrado. */
	@Async
	public void enviarCodigoRedefinicao(String destinatario, String nome, String codigo, long minutos) {

		String assunto = "Faby Blog - código para redefinir a senha";
		String texto = "Olá, " + nome + "!\n\n"
				+ "Seu código para redefinir a senha é: " + codigo + "\n\n"
				+ "Ele vale por " + minutos + " minutos. "
				+ "Se você não pediu a redefinição, ignore este e-mail: sua senha continua a mesma.\n\n"
				+ "Faby Blog";
		String via = brevoApiKey.isEmpty() ? "SMTP" : "Brevo";

		try {
			if (brevoApiKey.isEmpty())
				enviarPorSmtp(destinatario, assunto, texto);
			else
				enviarPorBrevo(destinatario, assunto, texto);
			log.info("E-mail de redefinição de senha enviado via {}", via);
		} catch (RuntimeException e) {
			log.error("Falha ao enviar o e-mail de redefinição de senha via {}", via, e);
		}
	}

	private void enviarPorSmtp(String destinatario, String assunto, String texto) {
		SimpleMailMessage mensagem = new SimpleMailMessage();
		mensagem.setFrom(remetente);
		mensagem.setTo(destinatario);
		mensagem.setSubject(assunto);
		mensagem.setText(texto);
		mailSender.send(mensagem);
	}

	private void enviarPorBrevo(String destinatario, String assunto, String texto) {
		HttpHeaders headers = cabecalhosBrevo();
		headers.setContentType(MediaType.APPLICATION_JSON);

		Map<String, Object> corpo = Map.of(
				"sender", Map.of("name", NOME_REMETENTE, "email", remetente),
				"to", List.of(Map.of("email", destinatario)),
				"subject", assunto,
				"textContent", texto,
				"htmlContent", "<p>" + HtmlUtils.htmlEscape(texto, "UTF-8").replace("\n", "<br>") + "</p>");

		restTemplate.postForEntity(BREVO_URL, new HttpEntity<>(corpo, headers), Void.class);
	}

	private HttpHeaders cabecalhosBrevo() {
		HttpHeaders headers = new HttpHeaders();
		headers.set("api-key", brevoApiKey);
		return headers;
	}

}
