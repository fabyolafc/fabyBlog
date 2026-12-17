package org.generation.blogPessoal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailService.class);

	@Autowired
	private JavaMailSender mailSender;

	@Value("${spring.mail.username:}")
	private String remetente;

	/** Assíncrono para que o tempo de resposta não revele se o e-mail está cadastrado. */
	@Async
	public void enviarCodigoRedefinicao(String destinatario, String nome, String codigo, long minutos) {

		SimpleMailMessage mensagem = new SimpleMailMessage();
		mensagem.setFrom(remetente);
		mensagem.setTo(destinatario);
		mensagem.setSubject("Faby Blog - código para redefinir a senha");
		mensagem.setText("Olá, " + nome + "!\n\n"
				+ "Seu código para redefinir a senha é: " + codigo + "\n\n"
				+ "Ele vale por " + minutos + " minutos. "
				+ "Se você não pediu a redefinição, ignore este e-mail: sua senha continua a mesma.\n\n"
				+ "Faby Blog");

		try {
			mailSender.send(mensagem);
			log.info("E-mail de redefinição de senha enviado");
		} catch (MailException e) {
			log.error("Falha ao enviar o e-mail de redefinição de senha", e);
		}
	}

}
