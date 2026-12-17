package org.generation.blogPessoal.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class RedefinirSenhaRequest {

	@NotBlank(message = "O e-mail é obrigatório!")
	private String usuario;

	@NotBlank(message = "O código é obrigatório!")
	private String codigo;

	@NotBlank(message = "A nova senha é obrigatória!")
	@Size(min = 8, message = "A Senha deve ter no mínimo 8 caracteres")
	private String senha;

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

}
