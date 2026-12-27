package org.generation.blogPessoal.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Cada pessoa curte uma postagem no máximo uma vez. */
@Entity
@Table(name = "tb_curtidas", uniqueConstraints = @UniqueConstraint(columnNames = { "postagem_id", "usuario_id" }))
public class Curtida {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Postagem postagem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Usuario usuario;

	public Curtida() {	}

	public Curtida(Postagem postagem, Usuario usuario) {
		this.postagem = postagem;
		this.usuario = usuario;
	}

	public Long getId() {
		return id;
	}

	public Postagem getPostagem() {
		return postagem;
	}

	public Usuario getUsuario() {
		return usuario;
	}

}
