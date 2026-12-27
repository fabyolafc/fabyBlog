package org.generation.blogPessoal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.generation.blogPessoal.model.UserLogin;
import org.generation.blogPessoal.model.Usuario;
import org.generation.blogPessoal.repository.UsuarioRepository;
import org.generation.blogPessoal.service.UsuarioService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UsuarioControllerTest {

	private static final String EMAIL_LOGADO = "logado@email.com.br";
	private static final String SENHA_LOGADO = "senha12345";

	/**
	 * Injeta um objeto da Classe TestRestTemplate, responsável por fazer requisições HTTP (semelhante ao Postman)
	 */
	@Autowired
	private TestRestTemplate testRestTemplate;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@BeforeAll
	void start(){

		/**
		 * Apaga todos os registros do banco de dados antes de iniciar os testes
		 */

		usuarioRepository.deleteAll();

		usuarioService.cadastrarUsuario(new Usuario(0L, "Usuário Logado", EMAIL_LOGADO, SENHA_LOGADO, ""));

	}

	@Test
	@Order(1)
	@DisplayName("Cadastrar Um Usuário")
	public void deveCriarUmUsuario() {

		/**
		 * Cria um objeto da Classe Usuario e insere dentro de um Objeto da Classe HttpEntity (Entidade HTTP)
		 */
		Usuario usuario = new Usuario(0L, 
			"Paulo Antunes", "paulo_antunes@email.com.br", "13465278", "https://i.imgur.com/JR7kUFU.jpg");
		HttpEntity<Map<String, Object>> corpoRequisicao = new HttpEntity<>(corpo(usuario));

		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso (/usuarios/cadastrar), o verbo (POST), a entidade
		 * HTTP criada acima (corpoRequisicao) e a Classe de retornos da Resposta (Usuario).
		 */
		ResponseEntity<Usuario> corpoResposta = testRestTemplate
			.exchange("/usuarios/cadastrar", HttpMethod.POST, corpoRequisicao, Usuario.class);

		/**
		 * Verifica se a requisição retornou o Status Code CREATED (201) 
		 * Se for verdadeira, o teste passa, se não, o teste falha.
		 */
		assertEquals(HttpStatus.CREATED, corpoResposta.getStatusCode());

		/**
		 * Verifica se o Atributo Nome do Objeto da Classe Usuario retornado no Corpo da Requisição 
		 * é igual ao Atributo Nome do Objeto da Classe Usuario Retornado no Corpo da Resposta
		 * Se for verdadeiro, o teste passa, senão o teste falha.
		 */
		assertEquals(usuario.getNome(), corpoResposta.getBody().getNome());

		/**
		 * Verifica se o Atributo Usuario do Objeto da Classe Usuario retornado no Corpo da Requisição 
		 * é igual ao Atributo Usuario do Objeto da Classe Usuario Retornado no Corpo da Resposta
		 * Se for verdadeiro, o teste passa, senão o teste falha.
		 */
		assertEquals(usuario.getUsuario(), corpoResposta.getBody().getUsuario());
	}

	@Test
	@Order(2)
	@DisplayName("Não deve permitir duplicação do Usuário")
	public void naoDeveDuplicarUsuario() {

		/**
		 * Persiste um objeto da Classe Usuario no Banco de dados através do Objeto da Classe UsuarioService
		 */
		usuarioService.cadastrarUsuario(new Usuario(0L, 
			"Maria da Silva", "maria_silva@email.com.br", "13465278", "https://i.imgur.com/T12NIp9.jpg"));

		/**
		 * Cria o mesmo objeto da Classe Usuario que foi persistido no Banco de dados na linha anterior para
		 * simular uma duplicação de usuário e insere dentro de um Objeto da Classe HttpEntity (Entidade HTTP)
		 */
		Usuario usuario = new Usuario(0L, 
			"Maria da Silva", "maria_silva@email.com.br", "13465278", "https://i.imgur.com/T12NIp9.jpg");
		HttpEntity<Map<String, Object>> corpoRequisicao = new HttpEntity<>(corpo(usuario));

		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso (/usuarios/cadastrar), o verbo (POST), a entidade
		 * HTTP criada acima (corpoRequisicao) e a Classe de retornos da Resposta (Usuario).
		 */
		ResponseEntity<Usuario> corpoResposta = testRestTemplate
			.exchange("/usuarios/cadastrar", HttpMethod.POST, corpoRequisicao, Usuario.class);

		/**
		 * Verifica se a requisição retornou o Status Code BAD_REQUEST (400), que indica que o usuário já existe no
		 * Banco de dados. 
		 * Se for verdadeira, o teste passa, senão o teste falha.
		 */
		assertEquals(HttpStatus.BAD_REQUEST, corpoResposta.getStatusCode());
	}

	@Test
	@Order(3)
	@DisplayName("Atualizar um Usuário")
	public void deveAtualizarUmUsuario() {

		/**
		 * Persiste um objeto da Classe Usuario no Banco de dados através do Objeto da Classe UsuarioService e
		 * guarda o objeto persistido no Banco de Dadoas no Objeto usuarioCadastrado, que será reutilizado abaixo. 
		 * 
		 * O Objeto usuarioCadastrado será do tipo Optional porquê caso o usuário não seja persistido no Banco 
		 * de dados, o Optional evitará o erro NullPointerException (Objeto Nulo).
		 */
		Optional<Usuario> usuarioCadastrado = usuarioService.cadastrarUsuario(new Usuario(0L, 
			"Juliana Andrews", "juliana_andrews@email.com.br", "juliana123", "https://i.imgur.com/yDRVeK7.jpg"));
		/**
		 *  Cria um Objeto da Classe Usuário contendo os dados do Objeto usuarioCadastrado, que foi persistido na
		 *  linha anterior, alterando os Atributos Nome e Usuário (Atualização dos Atributos). 
		 *  
		 * Observe que para obter o Id de forma automática, foi utilizado o método getId() do Objeto usuarioCadastrado.
		 */
		Usuario usuarioUpdate = new Usuario(usuarioCadastrado.get().getId(), 
			"Juliana Andrews Ramos", "juliana_ramos@email.com.br", "juliana123" , "https://i.imgur.com/yDRVeK7.jpg");
		
		/**
		 * Insere o objeto da Classe Usuario (usuarioUpdate) dentro de um Objeto da Classe HttpEntity (Entidade HTTP)
		 */
		Map<String, Object> dados = new HashMap<>(corpo(usuarioUpdate));
		dados.put("senhaAtual", "juliana123"); // exigida para trocar o e-mail
		HttpEntity<Map<String, Object>> corpoRequisicao = new HttpEntity<>(dados);

		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso (/usuarios/atualizar), o verbo (PUT), a entidade
		 * HTTP criada acima (corpoRequisicao) e a Classe de retornos da Resposta (Usuario).
		 * 
		 * Observe que o Método Atualizar não está liberado de autenticação (Login do usuário), por isso utilizamos o
		 * LoginTeste.como, para autenticar o próprio usuário que será atualizado.
		 * 
		 * Usuário: juliana_andrews@email.com.br
		 * Senha: juliana123
		 */
		ResponseEntity<Usuario> corpoResposta = LoginTeste.como(testRestTemplate, "juliana_andrews@email.com.br", "juliana123")
			.exchange("/usuarios/atualizar", HttpMethod.PUT, corpoRequisicao, Usuario.class);

		/**
		 *  Verifica se a requisição retornou o Status Code OK (200) 
		 * Se for verdadeira, o teste passa, se não, o teste falha.
		 */
		assertEquals(HttpStatus.OK, corpoResposta.getStatusCode());

		/**
		 * Verifica se o Atributo Nome do Objeto da Classe Usuario retornado no Corpo da Requisição 
		 * é igual ao Atributo Nome do Objeto da Classe Usuario Retornado no Corpo da Resposta
		 * Se for verdadeiro, o teste passa, senão o teste falha.
		 */
		assertEquals(usuarioUpdate.getNome(), corpoResposta.getBody().getNome());

		/**
		 * Verifica se o Atributo Usuario do Objeto da Classe Usuario retornado no Corpo da Requisição 
		 * é igual ao Atributo Usuario do Objeto da Classe Usuario Retornado no Corpo da Resposta
		 * Se for verdadeiro, o teste passa, senão o teste falha.
		 */
		assertEquals(usuarioUpdate.getUsuario(), corpoResposta.getBody().getUsuario());
	}

	@Test
	@Order(4)
	@DisplayName("Listar todos os Usuários")
	public void deveMostrarTodosUsuarios() {

		/**
		 * Persiste dois objetos diferentes da Classe Usuario no Banco de dados através do Objeto da Classe UsuarioService
		 */
		usuarioService.cadastrarUsuario(new Usuario(0L, 
			"Sabrina Sanches", "sabrina_sanches@email.com.br", "sabrina123", "https://i.imgur.com/5M2p5Wb.jpg"));
		
		usuarioService.cadastrarUsuario(new Usuario(0L, 
			"Ricardo Marques", "ricardo_marques@email.com.br", "ricardo123", "https://i.imgur.com/Sk5SjWE.jpg"));

		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso (/usuarios/all), o verbo (GET), a entidade
		 * HTTP será nula (Requisição GET não envia nada no Corpo da Requisição) e a Classe de retorno da Resposta 
		 * (String), porquê a lista de Usuários será do tipo String.
		 * 
		 * Observe que o Método All não está liberado de autenticação (Login do usuário), por isso utilizamos o
		 * LoginTeste.como, para autenticar o usuário cadastrado no método start().
		 * 
		 * Usuário: EMAIL_LOGADO
		 * Senha: SENHA_LOGADO
		 */
		ResponseEntity<String> resposta = LoginTeste.como(testRestTemplate, EMAIL_LOGADO, SENHA_LOGADO)
			.exchange("/usuarios/all", HttpMethod.GET, null, String.class);

		/**
		 *  Verifica se a requisição retornou o Status Code OK (200) 
		 * Se for verdadeira, o teste passa, se não, o teste falha.
		 */
		assertEquals(HttpStatus.OK, resposta.getStatusCode());

	}

	/** RESPOSTA DO DESAFIO! */

	@Test
	@Order(5)
	@DisplayName("Listar Um Usuário Específico")
	public void deveListarApenasUmUsuario() {
		
		/**
		 * Persiste um objeto da Classe Usuario no Banco de dados através do Objeto da Classe UsuarioService e
		 * guarda o objeto persistido no Banco de Dadoas no Objeto usuarioCadastrado, que será reutilizado abaixo. 
		 * 
		 * O Objeto usuarioCadastrado será do tipo Optional porquê caso o usuário não seja persistido no Banco 
		 * de dados, o Optional evitará o erro NullPointerException (Objeto Nulo).
		 */
		Optional<Usuario> usuarioBusca = usuarioService.cadastrarUsuario(new Usuario(0L, 
				"Laura Santolia", "laura_santolia@email.com.br", "laura12345", "https://i.imgur.com/EcJG8kB.jpg"));
			
		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso ("/usuarios/" + usuarioBusca.get().getId()), o verbo (GET), a entidade
		 * HTTP será nula (Requisição GET não envia nada no Corpo da Requisição) e a Classe de retorno da Resposta 
		 * (String), porquê a lista de Usuários será do tipo String.
		 * 
		 * Para obtero Id de forma automática, foi utilizado o método getId() do Objeto usuarioBusca.
		 * 
		 * Observe que o Método All não está liberado de autenticação (Login do usuário), por isso utilizamos o
		 * LoginTeste.como, para autenticar o usuário cadastrado no método start().
		 * 
		 * Usuário: EMAIL_LOGADO
		 * Senha: SENHA_LOGADO
		 */
		ResponseEntity<String> resposta = LoginTeste.como(testRestTemplate, EMAIL_LOGADO, SENHA_LOGADO)
				.exchange("/usuarios/" + usuarioBusca.get().getId(), HttpMethod.GET, null, String.class);
		
		/**
		 *  Verifica se a requisição retornou o Status Code OK (200) 
		 * Se for verdadeira, o teste passa, se não, o teste falha.
		 */
		assertEquals(HttpStatus.OK, resposta.getStatusCode());
		
	}

	@Test
	@Order(6)
	@DisplayName("Login do Usuário")
	public void deveAutenticarUsuario() {

		/**
		 * Persiste um objeto da Classe Usuario no Banco de dados através do Método cadastrarUsuario
		 * da Classe UsuarioService
		 */
		usuarioService.cadastrarUsuario(new Usuario(0L, 
			"Marisa Souza", "marisa_souza@email.com.br", "13465278", "https://i.imgur.com/T12NIp9.jpg"));

		/**
		 * Cria um Objeto da Classe UsuarioLogin dentro de um Objeto da Classe HttpEntity (Entidade HTTP).
		 * O Objeto desta Classe será preenchido apenas como o usuário e senha do usuário criado acima.
		 */
		HttpEntity<UserLogin> corpoRequisicao = new HttpEntity<UserLogin>(new UserLogin(0L, 
			"", "marisa_souza@email.com.br", "13465278", "", ""));

		/**
		 * Cria um Objeto da Classe ResponseEntity (corpoResposta), que receberá a Resposta da Requisição que será 
		 * enviada pelo Objeto da Classe TestRestTemplate.
		 * 
		 * Na requisição HTTP será enviada a URL do recurso (/usuarios/logar), o verbo (POST), a entidade
		 * HTTP criada acima (corpoRequisicao) e a Classe de retornos da Resposta (UsuarioLogin).
		 */
		ResponseEntity<UserLogin> corpoResposta = testRestTemplate
			.exchange("/usuarios/logar", HttpMethod.POST, corpoRequisicao, UserLogin.class);

		/**
		 *  Verifica se a requisição retornou o Status Code OK (200) 
		 * Se for verdadeira, o teste passa, se não, o teste falha.
		 */
		assertEquals(HttpStatus.OK, corpoResposta.getStatusCode());

	}

	@Test
	@Order(7)
	@DisplayName("Não deve permitir alterar a conta de outra pessoa")
	public void naoDeveAtualizarOutroUsuario() {

		Usuario outro = usuarioService.cadastrarUsuario(new Usuario(0L,
			"Outra Pessoa", "outra@email.com.br", "senhaoutra1", "")).get();

		ResponseEntity<String> resposta = LoginTeste.como(testRestTemplate, EMAIL_LOGADO, SENHA_LOGADO)
			.exchange("/usuarios/atualizar", HttpMethod.PUT, new HttpEntity<>(corpo(new Usuario(outro.getId(),
				"Invasor", "outra@email.com.br", "senhainvasor", ""))), String.class);

		assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
		assertEquals("Outra Pessoa", usuarioRepository.findById(outro.getId()).get().getNome());
	}

	@Test
	@Order(8)
	@DisplayName("Cadastro com id existente não sobrescreve a conta")
	public void cadastroNaoSobrescreveConta() {

		Usuario vitima = usuarioService.cadastrarUsuario(new Usuario(0L,
			"Vítima", "vitima@email.com.br", "senhavitima1", "")).get();

		ResponseEntity<String> resposta = testRestTemplate.postForEntity("/usuarios/cadastrar",
			corpo(new Usuario(vitima.getId(), "Invasor", "invasor@email.com.br", "senhainvasor", "")), String.class);

		assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
		assertEquals("vitima@email.com.br", usuarioRepository.findById(vitima.getId()).get().getUsuario());
	}

	@Test
	@Order(9)
	@DisplayName("As respostas não devem conter a senha")
	public void naoDeveDevolverSenha() {

		TestRestTemplate logado = LoginTeste.como(testRestTemplate, EMAIL_LOGADO, SENHA_LOGADO);

		// "$2a$" é o prefixo dos hashes BCrypt
		assertFalse(logado.getForObject("/usuarios/all", String.class).contains("$2a$"));
		assertFalse(testRestTemplate.postForObject("/usuarios/logar",
			Map.of("usuario", EMAIL_LOGADO, "senha", SENHA_LOGADO), String.class).contains("$2a$"));
	}

	/** A senha não é serializada em Usuario, então o corpo da requisição é montado à parte. */
	private static Map<String, Object> corpo(Usuario usuario) {
		return Map.of("id", usuario.getId(), "nome", usuario.getNome(), "usuario", usuario.getUsuario(),
			"senha", usuario.getSenha(), "foto", usuario.getFoto());
	}
}
