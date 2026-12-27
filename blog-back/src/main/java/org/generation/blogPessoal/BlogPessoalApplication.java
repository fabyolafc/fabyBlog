package org.generation.blogPessoal;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class BlogPessoalApplication {

	public static void main(String[] args) {
		// O servidor de produção pode estar em UTC; as datas do blog são no horário de Brasília
		TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
		SpringApplication.run(BlogPessoalApplication.class, args);
	}

}
