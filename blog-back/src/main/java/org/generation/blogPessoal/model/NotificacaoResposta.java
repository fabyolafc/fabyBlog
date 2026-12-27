package org.generation.blogPessoal.model;

import java.time.LocalDateTime;

/** Notificação como o front-end mostra, sem levar a postagem inteira. */
public class NotificacaoResposta {

	private final Long id;
	private final Notificacao.Tipo tipo;
	private final PerfilPublico autor;
	private final Long postagemId;
	private final String postagemTitulo;
	private final String comentario;
	private final boolean lida;
	private final LocalDateTime data;

	public NotificacaoResposta(Notificacao notificacao) {
		this.id = notificacao.getId();
		this.tipo = notificacao.getTipo();
		this.autor = new PerfilPublico(notificacao.getAutor());
		this.postagemId = notificacao.getPostagem().getId();
		this.postagemTitulo = notificacao.getPostagem().getTitulo();
		this.comentario = notificacao.getComentario() == null ? null : notificacao.getComentario().getTexto();
		this.lida = notificacao.isLida();
		this.data = notificacao.getData();
	}

	public Long getId() {
		return id;
	}

	public Notificacao.Tipo getTipo() {
		return tipo;
	}

	public PerfilPublico getAutor() {
		return autor;
	}

	public Long getPostagemId() {
		return postagemId;
	}

	public String getPostagemTitulo() {
		return postagemTitulo;
	}

	public String getComentario() {
		return comentario;
	}

	public boolean isLida() {
		return lida;
	}

	public LocalDateTime getData() {
		return data;
	}

}
