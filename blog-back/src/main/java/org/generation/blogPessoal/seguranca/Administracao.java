package org.generation.blogPessoal.seguranca;

import org.generation.blogPessoal.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Diz quem administra o blog: a conta cujo e-mail está na variável ADMIN_EMAIL. */
@Component
public class Administracao {

	private final String email;

	public Administracao(@Value("${ADMIN_EMAIL:}") String email) {
		this.email = email.trim();
	}

	/** Compara maiúsculas e minúsculas: "Ana@x.com" e "ana@x.com" podem ser contas diferentes. */
	public boolean ehAdmin(Usuario usuario) {
		return !email.isEmpty() && email.equals(usuario.getUsuario());
	}

}
