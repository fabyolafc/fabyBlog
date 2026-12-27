package org.generation.blogPessoal.model;

/** O que qualquer visitante pode ver de uma pessoa: nunca o e-mail. */
public class PerfilPublico {

	private final Long id;
	private final String nome;
	private final String foto;

	public PerfilPublico(Usuario usuario) {
		this.id = usuario.getId();
		this.nome = usuario.getNome();
		this.foto = usuario.getFoto();
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getFoto() {
		return foto;
	}

}
