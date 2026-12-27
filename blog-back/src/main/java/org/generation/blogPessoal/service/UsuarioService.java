package org.generation.blogPessoal.service;

import java.time.Duration;
import java.util.Locale;
import java.util.Optional;

import org.generation.blogPessoal.model.AtualizarPerfilRequest;
import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.MidiaRepository;
import org.generation.blogPessoal.repository.RedefinicaoSenhaRepository;
import org.generation.blogPessoal.repository.TemaRepository;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.seguranca.Administracao;
import org.generation.blogPessoal.seguranca.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

	@Autowired
	private LimiteService limiteService;

	@Autowired
	private Administracao administracao;

	@Autowired
	private TemaRepository temaRepository;

	@Autowired
	private MidiaRepository midiaRepository;

	@Autowired
	private RedefinicaoSenhaRepository redefinicaoRepository;

	private static final int MAX_TENTATIVAS = 10;
	private static final Duration BLOQUEIO = Duration.ofMinutes(15);
	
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
	 *  Nome e foto mudam direto. Trocar a senha ou o e-mail exige a senha atual, para que
	 *  uma sessão esquecida aberta não baste para tomar a conta.
	 */
	public UserLogin atualizarUsuario(AtualizarPerfilRequest dados, String emailLogado) {

		// Cada pessoa só pode alterar a própria conta
		Usuario usuario = usuarioRepository.findByUsuario(emailLogado)
				.filter(logado -> logado.getId().equals(dados.getId()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
						"Você só pode alterar a própria conta!"));

		boolean trocaEmail = !dados.getUsuario().equals(usuario.getUsuario());

		if (trocaEmail || dados.getSenha() != null)
			conferirSenhaAtual(usuario, dados.getSenhaAtual());

		if (trocaEmail && usuarioRepository.findByUsuario(dados.getUsuario()).isPresent())
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuário já existe!", null);

		usuario.setNome(dados.getNome());
		usuario.setUsuario(dados.getUsuario());
		usuario.setFoto(dados.getFoto());
		if (dados.getSenha() != null)
			usuario.setSenha(criptografarSenha(dados.getSenha()));

		return sessao(usuarioRepository.save(usuario));

	}

	/** Apaga a conta com suas postagens, fotos, vídeos, comentários, curtidas e avisos. */
	@Transactional
	public void excluirConta(String emailLogado, String senha) {

		Usuario usuario = usuarioRepository.findByUsuario(emailLogado)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

		// Com o e-mail livre, outra pessoa poderia se cadastrar com ele e administrar o blog
		if (administracao.ehAdmin(usuario))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);

		conferirSenhaAtual(usuario, senha);

		temaRepository.retirarDona(usuario.getId());
		redefinicaoRepository.findByUsuarioId(usuario.getId()).ifPresent(redefinicaoRepository::delete);
		midiaRepository.deleteAll(midiaRepository.findAllByAutorIdAndPostagemIsNull(usuario.getId()));

		// As postagens vão em cascata; comentários, curtidas e avisos, o próprio banco apaga
		usuarioRepository.delete(usuario);
	}

	/** 409 = senha atual errada (401 encerraria a sessão no front-end) */
	private void conferirSenhaAtual(Usuario usuario, String senhaAtual) {
		String chave = "senha:" + usuario.getId();
		if (!limiteService.tentar(chave, MAX_TENTATIVAS, BLOQUEIO))
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
		if (senhaAtual == null || !compararSenhas(senhaAtual, usuario.getSenha()))
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Senha atual incorreta!");
		limiteService.limpar(chave);
	}

	/**
	 *  A principal função do método autenticarUsuario, que é executado no endpoint logar,
	 *  é conferir a senha e gerar o token JWT (TokenService). Nas próximas requisições, quem
	 *  identifica a pessoa pelo token é o TokenFilter
	 */
	public Optional<UserLogin> autenticarUsuario(Optional<UserLogin> usuarioLogin) {

		String email = usuarioLogin.map(UserLogin::getUsuario).orElse(null);

		if (email == null || usuarioLogin.get().getSenha() == null)
			return Optional.empty();

		// Conta também os e-mails sem cadastro, para não revelar quais existem
		String chave = chaveDeLogin(email);
		if (!limiteService.tentar(chave, MAX_TENTATIVAS, BLOQUEIO))
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);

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

				limiteService.limpar(chave);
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
		UserLogin sessao = new UserLogin(usuario.getId(), usuario.getNome(), usuario.getUsuario(), null,
				usuario.getFoto(), tokenService.gerar(usuario));
		sessao.setAdmin(administracao.ehAdmin(usuario));
		return sessao;
	}

	/** Também usada pela redefinição de senha, para liberar o login na hora */
	static String chaveDeLogin(String email) {
		return "login:" + email.trim().toLowerCase(Locale.ROOT);
	}

}
