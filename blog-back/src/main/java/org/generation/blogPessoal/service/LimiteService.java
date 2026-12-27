package org.generation.blogPessoal.service;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

/** Conta tentativas em memória, para frear quem testa senhas ou enche o blog de comentários. */
@Service
public class LimiteService {

	private static final int MAX_CHAVES = 10_000;

	/** As chaves mais antigas saem primeiro, para a memória não crescer sem limite */
	private final Map<String, Contagem> contagens = new LinkedHashMap<>() {
		private static final long serialVersionUID = 1L;

		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Contagem> maisAntiga) {
			return size() > MAX_CHAVES;
		}
	};

	private static class Contagem {
		private Instant fim;
		private int total;
	}

	/** Registra uma tentativa; false se já houve o máximo dentro da janela de tempo. */
	public boolean tentar(String chave, int maximo, Duration janela) {
		return tentar(chave, maximo, janela, Instant.now());
	}

	synchronized boolean tentar(String chave, int maximo, Duration janela, Instant agora) {

		Contagem contagem = contagens.get(chave);

		if (contagem == null || !agora.isBefore(contagem.fim)) {
			contagens.remove(chave);
			contagem = new Contagem();
			contagem.fim = agora.plus(janela);
			contagens.put(chave, contagem);
		}

		if (contagem.total >= maximo)
			return false;

		contagem.total++;
		return true;
	}

	public synchronized void limpar(String chave) {
		contagens.remove(chave);
	}

}
