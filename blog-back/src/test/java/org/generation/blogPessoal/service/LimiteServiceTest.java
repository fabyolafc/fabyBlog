package org.generation.blogPessoal.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LimiteServiceTest {

	private static final Duration MINUTO = Duration.ofMinutes(1);

	@Test
	@DisplayName("Bloqueia após o máximo, por chave, e libera quando o tempo passa ou ao limpar")
	void limite() {
		LimiteService limite = new LimiteService();
		Instant agora = Instant.now();

		assertTrue(limite.tentar("a", 2, MINUTO, agora));
		assertTrue(limite.tentar("a", 2, MINUTO, agora));
		assertFalse(limite.tentar("a", 2, MINUTO, agora.plusSeconds(59)));
		assertTrue(limite.tentar("b", 2, MINUTO, agora));
		assertTrue(limite.tentar("a", 2, MINUTO, agora.plusSeconds(60)));

		assertTrue(limite.tentar("a", 2, MINUTO, agora.plusSeconds(61)));
		assertFalse(limite.tentar("a", 2, MINUTO, agora.plusSeconds(62)));
		limite.limpar("a");
		assertTrue(limite.tentar("a", 2, MINUTO, agora.plusSeconds(63)));
	}

}
