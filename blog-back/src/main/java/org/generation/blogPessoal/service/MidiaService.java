package org.generation.blogPessoal.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.generation.blogPessoal.model.Midia;
import org.generation.blogPessoal.model.MidiaParte;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.repository.MidiaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MidiaService {

	public static final int MAX_POR_POSTAGEM = 4;
	private static final int MAX_LEGENDA = 150;

	private static final long MB = 1024 * 1024;
	private static final long MAX_IMAGEM = 5 * MB;
	private static final long MAX_VIDEO = 25 * MB;

	/** O banco gratuito é pequeno: impede que uma única conta ocupe tudo */
	private static final long MAX_POR_PESSOA = 100 * MB;

	@Autowired
	private MidiaRepository midiaRepository;

	@PersistenceContext
	private EntityManager em;

	@Transactional(rollbackFor = Exception.class)
	public Midia guardar(MultipartFile arquivo, Long autorId) throws IOException {

		midiaRepository.deleteAll(midiaRepository.findAllByAutorIdAndPostagemIsNullAndCriadaEmBefore(autorId,
				LocalDateTime.now().minusDays(1)));

		try (InputStream entrada = arquivo.getInputStream()) {

			byte[] dados = entrada.readNBytes(MidiaParte.TAMANHO);
			String tipo = identificarTipo(dados);

			if (tipo == null)
				throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);

			if (arquivo.getSize() > (tipo.startsWith("video/") ? MAX_VIDEO : MAX_IMAGEM))
				throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);

			if (midiaRepository.espacoUsado(autorId) + arquivo.getSize() > MAX_POR_PESSOA)
				throw new ResponseStatusException(HttpStatus.INSUFFICIENT_STORAGE);

			Midia midia = new Midia();
			midia.setId(UUID.randomUUID().toString());
			midia.setTipo(tipo);
			midia.setTamanho(arquivo.getSize());
			midia.setAutorId(autorId);
			em.persist(midia);

			for (int numero = 0; dados.length > 0; numero++) {
				MidiaParte parte = new MidiaParte(midia, numero, dados);
				em.persist(parte);
				em.flush();
				em.detach(parte); // libera a memória antes da próxima parte
				dados = entrada.readNBytes(MidiaParte.TAMANHO);
			}

			return midia;
		}
	}

	/**
	 * Busca as mídias pedidas para uma postagem. Só valem as enviadas pela própria
	 * autora e que não estejam em outra postagem (postagemId nulo = postagem nova).
	 */
	public List<Midia> conferir(List<Midia> pedidas, Long autorId, Long postagemId) {

		Map<String, String> legendas = new LinkedHashMap<>();
		for (Midia pedida : pedidas) {
			if (pedida == null || pedida.getId() == null)
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
			String legenda = pedida.getLegenda() == null ? "" : pedida.getLegenda().trim();
			if (legenda.length() > MAX_LEGENDA)
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
			legendas.put(pedida.getId(), legenda.isEmpty() ? null : legenda);
		}

		if (legendas.size() > MAX_POR_POSTAGEM)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

		List<Midia> midias = new ArrayList<>();
		for (String id : legendas.keySet()) {
			Midia midia = midiaRepository.findById(id)
					.filter(m -> m.getAutorId().equals(autorId))
					.filter(m -> m.getPostagem() == null || m.getPostagem().getId().equals(postagemId))
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
			midia.setLegenda(legendas.get(id));
			midias.add(midia);
		}
		return midias;
	}

	/** Troca as mídias da postagem; as que saíram são apagadas do banco. */
	public void anexar(Postagem postagem, List<Midia> midias) {
		for (int i = 0; i < midias.size(); i++) {
			midias.get(i).setOrdem(i);
			midias.get(i).setPostagem(postagem);
		}
		postagem.getMidias().clear();
		postagem.getMidias().addAll(midias);
	}

	/** Descobre o formato pelos primeiros bytes; o tipo informado por quem envia não é confiável. */
	static String identificarTipo(byte[] b) {
		if (b.length < 12)
			return null;
		if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF)
			return "image/jpeg";
		if ((b[0] & 0xFF) == 0x89 && texto(b, 1, 3).equals("PNG"))
			return "image/png";
		if (texto(b, 0, 4).equals("GIF8"))
			return "image/gif";
		if (texto(b, 0, 4).equals("RIFF") && texto(b, 8, 4).equals("WEBP"))
			return "image/webp";
		if (b[0] == 0x1A && b[1] == 0x45 && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3)
			return "video/webm";
		if (texto(b, 4, 4).equals("ftyp")) {
			String marca = texto(b, 8, 4);
			// HEIC e AVIF usam o mesmo contêiner do MP4, mas são imagens
			boolean imagem = marca.startsWith("hei") || marca.startsWith("hev") || marca.startsWith("avi")
					|| marca.equals("mif1") || marca.equals("msf1");
			return imagem ? null : "video/mp4"; // o .mov do iPhone também toca como mp4
		}
		return null;
	}

	private static String texto(byte[] b, int inicio, int tamanho) {
		return new String(b, inicio, tamanho, StandardCharsets.ISO_8859_1);
	}

}
