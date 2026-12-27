package org.generation.blogPessoal.service;

import java.util.Optional;

import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.seguranca.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 *  A Classe UsuarioService implementa as regras de negócio do Recurso Usuario.
 *  
 *  Regras de negócio são as particularidades das funcionalidades a serem 
 *  implementadas no objeto, tais como:
 *  
 *  1) O Usuário não pode estar duplicado no Banco de dados
 *  2) A senha do Usuario deve ser criptografada
 *  
 *  Observe que toda a implementação dos metodos Cadastrar, Atualizar e 
 *  Logar estão implmentadas na classe de serviço, enquanto a Classe
 *  Controller se limitará a checar a resposta da requisição.
 */

 /**
 * A Anotação @Service indica que esta é uma Classe de Serviço, ou seja,
 * implementa todas regras de negócio do Recurso Usuário.
 */


@Service
public class UsuarioService {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private TokenService tokenService;
	
	/**
	 *  Cadastrar Usuário
	 * 
	 *  Checa se o usuário já existe no Banco de Dados através do método findByUsuario, 
	 *  porquê não pode existir 2 usuários com o mesmo email. 
	 *  Se não existir retorna um Optional vazio.
	 *  
	 *  isPresent() -> Se um valor estiver presente retorna true, caso contrário
	 *  retorna false.
	 * 
	 *  empty -> Retorna uma instância de Optional vazia.
	 */
	public Optional<Usuario> cadastrarUsuario(Usuario usuario) {

		if (usuarioRepository.findByUsuario(usuario.getUsuario()).isPresent())
			return Optional.empty();
		
		/**
		 * Se o Usuário não existir no Banco de Dados, a senha será criptografada
		 * através do Método criptografarSenha.
		 */
		usuario.setSenha(criptografarSenha(usuario.getSenha()));

		/**
		 * Assim como na Expressão Lambda, o resultado do método save será retornado dentro
		 * de um Optional, com o Usuario persistido no Banco de Dados.
		 * 
		 * of​ -> Retorna um Optional com o valor fornecido, mas o valor não pode ser nulo. 
		 * Se não tiver certeza de que o valor não é nulo use ofNullable.
		 */
		// Ignora o id recebido: com um id existente, o save sobrescreveria a conta de outra pessoa
		usuario.setId(null);

		return Optional.of(usuarioRepository.save(usuario));
	
	}

	/**
	 *  Atualizar Usuário
	 * 
	 *  Checa se o usuário já existe no Banco de Dados através do método findById, 
	 *  porquê não é possíve atualizar 1 usuário inexistente. 
	 *  Se não existir retorna um Optional vazio.
	 *  
	 *  isPresent() -> Se um valor estiver presente retorna true, caso contrário
	 *  retorna false.
	 * 
	 */
	public Optional<UserLogin> atualizarUsuario(Usuario usuario, String emailLogado) {

		// Cada pessoa só pode alterar a própria conta
		boolean donoDaConta = usuarioRepository.findByUsuario(emailLogado)
				.filter(logado -> logado.getId().equals(usuario.getId()))
				.isPresent();

		if (!donoDaConta)
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode alterar a própria conta!");

		if(usuarioRepository.findById(usuario.getId()).isPresent()) {
			
			/**
			 * Cria um Objeto Optional com o resultado do método findById
			 */
			Optional<Usuario> buscaUsuario = usuarioRepository.findByUsuario(usuario.getUsuario());
			
			/**
			 * Se o Usuário existir no Banco de dados e o Id do Usuário encontrado no Banco for 
			 * diferente do usuário do Id do Usuário enviado na requisição, a Atualização dos 
			 * dados do Usuário não pode ser realizada.
			 */
			if ( (buscaUsuario.isPresent()) && !buscaUsuario.get().getId().equals(usuario.getId()))
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST, "Usuário já existe!", null);

			/**
		 	* Se o Usuário existir no Banco de Dados e o Id for o mesmo, a senha será criptografada
		 	* através do Método criptografarSenha.
		 	*/
			usuario.setSenha(criptografarSenha(usuario.getSenha()));

			/**
		 	* Assim como na Expressão Lambda, o resultado do método save será retornado dentro
		 	* de um Optional, com o Usuario persistido no Banco de Dados ou um Optional vazio,
			* caso aconteça algum erro.
			* 
			* ofNullable​ -> Se um valor estiver presente, retorna um Optional com o valor, 
			* caso contrário, retorna um Optional vazio.
		 	*/
			return Optional.of(sessao(usuarioRepository.save(usuario)));
			
		}
		
		/**
		 * empty -> Retorna uma instância de Optional vazia, caso o usuário não seja encontrado.
		 */
		return Optional.empty();
	
	}	

	/**
	 *  A principal função do método autenticarUsuario, que é executado no endpoint logar,
	 *  é conferir a senha e gerar o token JWT (TokenService). Nas próximas requisições, quem
	 *  identifica a pessoa pelo token é o TokenFilter
	 */
	public Optional<UserLogin> autenticarUsuario(Optional<UserLogin> usuarioLogin) {

		/**
		 * Cria um objeto Optional do tipo Usuario para receber o resultado do 
		 * método findByUsuario().
		 * 
		 * Observe que o método autenticarUsuario recebe como parâmetro um objeto da
		 * Classe UsuarioLogin, ao invés de Usuario.
		 * 
		 * get() -> Se um valor estiver presente no objeto ele retorna o valor, caso contrário,
		 * lança uma Exception NoSuchElementException. Então para usar get é preciso ter certeza 
		 * de que o Optional não está vazio.
		 * O get() funciona como uma chave que abre o Objeto Optional e permite acessar os Métodos
		 * do Objeto encpsulado.
		 * 
		 */
		Optional<Usuario> usuario = usuarioRepository.findByUsuario(usuarioLogin.get().getUsuario());

		/**
		 * Checa se o usuario existe
		 */
		if (usuario.isPresent()) {

			/**
			 *  Checa se a senha enviada, depois de criptografada, é igual a senha
			 *  gravada no Banco de Dados, através do Método compararSenhas.
			 * 
			 *  O Método Retorna verdadeiro se as senhas forem iguais, e falso caso contrário.
			 * 
			 */
			if (compararSenhas(usuarioLogin.get().getSenha(), usuario.get().getSenha())) {

				return usuario.map(this::sessao);

			}
		}	
		
		/**
		 * empty -> Retorna uma instância de Optional vazia, caso o usuário não seja encontrado.
		 */
		return Optional.empty();
		
	}

	/**
	*  Método Criptografar Senhas.
	*   
	*  Instancia um objeto da Classe BCryptPasswordEncoder para criptografar
	*  a senha do usuário.
	*
	*  O método encode retorna a senha criptografada no formato BCrypt. Para mais detalhes,
	*  consulte a documentação do BCryptPasswordEncoder.
	* 
	*/
	private String criptografarSenha(String senha) {

		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		
		return encoder.encode(senha);

	}
	
	/**
	*  Método Comparar Senhas.
	*   
	*  Checa se a senha enviada, depois de criptografada, é igual a senha
	*  gravada no Banco de Dados.
	* 
	*  Instancia um objeto da Classe BCryptPasswordEncoder para comparar
	*  a senha do usuário com a senha gravad no Banco de dados.
	*
	*  matches -> Verifca se a senha codificada obtida do banco de dados corresponde à 
	*  senha enviada depois que ela também for codificada. Retorna verdadeiro se as 
	*  senhas coincidem e falso se não coincidem.  
	* 
	*/
	private boolean compararSenhas(String senhaDigitada, String senhaBanco) {
		
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		
		return encoder.matches(senhaDigitada, senhaBanco);

	}

	/** Dados da pessoa para o front-end, com um token novo e sem a senha. */
	private UserLogin sessao(Usuario usuario) {
		return new UserLogin(usuario.getId(), usuario.getNome(), usuario.getUsuario(), null, usuario.getFoto(),
				tokenService.gerar(usuario));
	}

}
