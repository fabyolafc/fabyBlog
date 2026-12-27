package org.generation.blogPessoal.model;

import javax.validation.constraints.NotBlank;

public class ExcluirContaRequest {

	@NotBlank(message = "O atributo Senha é Obrigatório!")
	private String senha;

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

}
