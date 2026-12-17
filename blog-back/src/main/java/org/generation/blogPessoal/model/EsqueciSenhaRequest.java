package org.generation.blogPessoal.model;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class EsqueciSenhaRequest {

	@NotBlank(message = "O e-mail é obrigatório!")
	@Email(message = "Informe um e-mail válido!")
	private String usuario;

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

}
