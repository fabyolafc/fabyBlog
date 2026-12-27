package org.generation.blogPessoal.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Aviso de curtida ou comentário. O banco apaga junto com a postagem, o comentário ou as contas. */
@Entity
@Table(name = "tb_notificacoes")
public class Notificacao {

	public enum Tipo {
		CURTIDA, COMENTARIO
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Tipo tipo;

	/** Quem recebe: a autora da postagem */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Usuario destinatario;

	/** Quem curtiu ou comentou */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Usuario autor;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Postagem postagem;

	/** Nulo nas curtidas */
	@ManyToOne(fetch = FetchType.LAZY)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Comentario comentario;

	@Column(nullable = false)
	private boolean lida;

	@CreationTimestamp
	private LocalDateTime data;

	public Notificacao() {	}

	public Notificacao(Tipo tipo, Usuario autor, Postagem postagem, Comentario comentario) {
		this.tipo = tipo;
		this.destinatario = postagem.getUsuario();
		this.autor = autor;
		this.postagem = postagem;
		this.comentario = comentario;
	}

	public Long getId() {
		return id;
	}

	public Tipo getTipo() {
		return tipo;
	}

	public Usuario getDestinatario() {
		return destinatario;
	}

	public Usuario getAutor() {
		return autor;
	}

	public Postagem getPostagem() {
		return postagem;
	}

	public Comentario getComentario() {
		return comentario;
	}

	public boolean isLida() {
		return lida;
	}

	public LocalDateTime getData() {
		return data;
	}

}
