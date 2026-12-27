package org.generation.blogPessoal.model;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/** Dados do perfil. A senha atual só é exigida para trocar a senha ou o e-mail. */
public class AtualizarPerfilRequest {

	@NotNull(message = "O atributo Id é Obrigatório!")
	private Long id;

	@NotBlank(message = "O atributo Nome é Obrigatório!")
	private String nome;

	@NotBlank(message = "O atributo Usuário é Obrigatório!")
	@Email(message = "O atributo Usuário deve ser um email válido!")
	private String usuario;

	@Size(max = 60000, message = "A Foto é grande demais!")
	private String foto;

	private String senhaAtual;

	/** Nova senha; nula = continua a mesma */
	@Size(min = 8, message = "A Senha deve ter no mínimo 8 caracteres")
	private String senha;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	public String getSenhaAtual() {
		return senhaAtual;
	}

	public void setSenhaAtual(String senhaAtual) {
		this.senhaAtual = senhaAtual;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

}
