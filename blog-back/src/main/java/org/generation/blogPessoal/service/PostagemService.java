package org.generation.blogPessoal.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.generation.blogPessoal.model.Midia;
import org.generation.blogPessoal.model.Postagem;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.ComentarioRepository;
import org.generation.blogPessoal.repository.ContagemPorPostagem;
import org.generation.blogPessoal.repository.CurtidaRepository;
import org.generation.blogPessoal.repository.PostagemRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostagemService {

	private static final int MAX_POR_PAGINA = 30;

	@Autowired
	private PostagemRepository postagemRepository;

	@Autowired
	private TemaRepository temaRepository;

	@Autowired
	private CurtidaRepository curtidaRepository;

	@Autowired
	private ComentarioRepository comentarioRepository;

	@Autowired
	private MidiaService midiaService;

	/** Mais recentes primeiro; os filtros nulos ou vazios são ignorados. */
	public Page<Postagem> listar(int pagina, int tamanho, Long temaId, Long autorId, String busca) {

		Specification<Postagem> filtro = Specification.where(null);

		if (temaId != null)
			filtro = filtro.and((p, q, cb) -> cb.equal(p.get("tema").get("id"), temaId));

		if (autorId != null)
			filtro = filtro.and((p, q, cb) -> cb.equal(p.get("usuario").get("id"), autorId));

		if (busca != null && !busca.isBlank()) {
			String termo = Postagem.normalizar(busca.trim()).replaceAll("([!%_])", "!$1");
			filtro = filtro.and((p, q, cb) -> cb.like(p.get("busca"), "%" + termo + "%", '!'));
		}

		return postagemRepository.findAll(filtro, PageRequest.of(Math.max(pagina, 0),
				Math.min(Math.max(tamanho, 1), MAX_POR_PAGINA), Sort.by(Sort.Direction.DESC, "data", "id")));
	}

	/** Preenche curtidas e comentários; email nulo = visitante. */
	public List<Postagem> completar(List<Postagem> postagens, String email) {

		if (postagens.isEmpty())
			return postagens;

		List<Long> ids = postagens.stream().map(Postagem::getId).collect(Collectors.toList());
		Map<Long, Long> curtidas = porPostagem(curtidaRepository.contar(ids));
		Map<Long, Long> comentarios = porPostagem(comentarioRepository.contar(ids));
		Set<Long> minhas = email == null ? Set.of() : curtidaRepository.curtidasPor(email, ids);

		for (Postagem postagem : postagens) {
			postagem.setCurtidas(curtidas.getOrDefault(postagem.getId(), 0L));
			postagem.setComentarios(comentarios.getOrDefault(postagem.getId(), 0L));
			postagem.setCurtiu(minhas.contains(postagem.getId()));
		}
		return postagens;
	}

	private static Map<Long, Long> porPostagem(List<ContagemPorPostagem> contagens) {
		return contagens.stream()
				.collect(Collectors.toMap(ContagemPorPostagem::getPostagemId, ContagemPorPostagem::getTotal));
	}

	@Transactional
	public Postagem criar(Postagem postagem, Usuario autora) {

		List<Midia> pedidas = postagem.getMidias() == null ? List.of() : postagem.getMidias();
		List<Midia> midias = midiaService.conferir(pedidas, autora.getId(), null);

		// Com um id existente, o save sobrescreveria outra postagem
		postagem.setId(null);
		postagem.setUsuario(autora);
		postagem.setEditadaEm(null);
		postagem.setMidias(new ArrayList<>());

		Postagem salva = postagemRepository.save(postagem);
		midiaService.anexar(salva, midias);
		return salva;
	}

	/** Sem o campo "midias" na requisição, as fotos e vídeos atuais são mantidos. */
	@Transactional
	public Postagem editar(Long id, Postagem dados) {

		Postagem postagem = postagemRepository.findById(id).orElseThrow();

		if (dados.getMidias() != null)
			midiaService.anexar(postagem,
					midiaService.conferir(dados.getMidias(), postagem.getUsuario().getId(), id));

		postagem.setTitulo(dados.getTitulo());
		postagem.setTexto(dados.getTexto());
		postagem.setTema(temaRepository.findById(dados.getTema().getId()).orElseThrow());
		postagem.setEditadaEm(LocalDateTime.now());

		return postagemRepository.saveAndFlush(postagem);
	}

	/** Postagens anteriores à busca no servidor ainda não têm o texto normalizado. */
	@EventListener(ApplicationReadyEvent.class)
	public void prepararBuscaDasAntigas() {
		for (Postagem postagem : postagemRepository.findAllByBuscaIsNull())
			postagemRepository.gravarBusca(postagem.getId(),
					Postagem.normalizar(postagem.getTitulo() + " " + postagem.getTexto()));
	}

}
