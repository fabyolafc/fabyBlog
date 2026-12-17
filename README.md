<h1 align="center">📓 Faby Blog</h1>

<p align="center">
  Um caderno aberto de ideias, leituras, tecnologia e pensamentos do dia a dia.<br/>
  Blog pessoal <b>full stack</b>: API REST em Java/Spring Boot e front-end em React/TypeScript.
</p>

<p align="center">
  <a href="https://fabyblog.netlify.app"><b>🌐 Acessar o blog</b></a> ·
  <a href="https://fabyblogg.onrender.com">⚙️ API</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring_Boot-2.6-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/React-17-61DAFB?logo=react&logoColor=white" alt="React 17"/>
  <img src="https://img.shields.io/badge/TypeScript-4-3178C6?logo=typescript&logoColor=white" alt="TypeScript"/>
  <img src="https://img.shields.io/badge/PostgreSQL-banco-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL"/>
</p>

---

## ✨ Preview

<p align="center">
  <img src="docs/login.png" alt="Tela de login" width="900"/>
</p>

| Início | Temas |
| :---: | :---: |
| <img src="docs/home.png" alt="Página inicial" width="440"/> | <img src="docs/temas.png" alt="Mural de temas" width="440"/> |

<p align="center">
  <img src="docs/perfil.png" alt="Perfil" width="700"/>
</p>

---

## 📚 Sobre o projeto

O **Faby Blog** é um blog pessoal onde é possível se cadastrar, entrar, escrever postagens e organizá-las por temas.
O visual foi pensado como um **caderno de anotações**: folhas pautadas com margem e espiral, fita adesiva,
post-its em um mural de cortiça, letra manuscrita e uma paleta inspirada em livros — vinho, creme e verde-sálvia.

### Funcionalidades

- 🔐 **Cadastro e login** com autenticação por token — a sessão continua ativa ao atualizar a página
- 🔑 **Redefinição de senha** com código de 6 dígitos enviado por e-mail, válido por 15 minutos
- 🖼️ **Foto de perfil** escolhida da galeria
- ⏳ **Sessão expirada**: logout automático com aviso
- ✍️ **Postagens**: criar, listar, editar e apagar — editar/apagar aparecem só para a autora do post
- 📖 **Página de leitura** do post completo, com letra capitular e tempo estimado de leitura
- 🔎 **Busca** por título ou texto (ignora acentos) + **filtro por tema**
- 📝 **Rascunho automático** e **contador de caracteres** ao escrever
- 🏷️ **Temas**: CRUD completo exibido como post-its em um mural — temas com postagens não podem ser apagados
- 👤 **Perfil**: dados do usuário, edição de perfil e lista das próprias postagens
- 🌙 **Modo noturno** (o site lembra a sua escolha)
- 📱 **Totalmente responsivo**, com página 404 personalizada, toasts e estados de carregamento

---

## 🗂️ Estrutura do repositório

```
FabyBlog/
├── docs/                    # Imagens do preview
├── blog-back/               # API REST (Java 17 + Spring Boot)
│   └── src/main/java/org/generation/blogPessoal
│       ├── configuration/   # Configuração do Swagger
│       ├── controller/      # Endpoints REST
│       ├── model/           # Entidades JPA
│       ├── repository/      # Acesso ao banco
│       ├── seguranca/       # Spring Security
│       └── service/         # Usuários, redefinição de senha e envio de e-mail
└── blog-front/              # Front-end (React + TypeScript)
    ├── public/
    └── src/
        ├── components/      # Navbar, Footer, postagens, temas e UI
        ├── hooks/           # useAuth
        ├── models/          # Interfaces TypeScript
        ├── paginas/         # Login, Cadastro, Redefinir senha, Home, Perfil, Configurações
        ├── services/        # Axios e chamadas à API
        ├── store/           # Redux (token e id)
        └── utils/           # Notificações e datas
```

---

## 🛠️ Tecnologias

| Back-end | Front-end |
|---|---|
| Java 17 | React 17 + TypeScript |
| Spring Boot 2.6 (Web, Data JPA, Validation, Security) | React Router v6 |
| PostgreSQL (prod) · MySQL (dev) · H2 (testes) | Redux + React Redux |
| Springdoc OpenAPI (Swagger) | Axios |
| Maven · Docker | React Toastify · MUI Icons |
| E-mail: [Brevo](https://www.brevo.com) (API HTTP) · SMTP do Gmail (local) | |
| Deploy: [Render](https://render.com) + [Neon](https://neon.tech) | CSS puro com design tokens · Deploy: [Netlify](https://www.netlify.com/) |

---

## 🧩 Modelo de dados

```
Usuario 1 ──── N Postagem N ──── 1 Tema
```

| Entidade | Atributos |
|---|---|
| **Usuario** | id, nome, usuario (e-mail), senha, foto |
| **Postagem** | id, titulo, texto, data, tema, usuario |
| **Tema** | id, descricao |

---

## 🔌 Endpoints da API

Apenas cadastro, login e redefinição de senha são públicos; as demais rotas exigem o cabeçalho `Authorization` com o token retornado no login.

| Recurso | Rotas |
|---|---|
| **Usuários** `/usuarios` | `POST /cadastrar` · `POST /logar` · `POST /esqueci-senha` · `POST /redefinir-senha` · `GET /all` · `GET /{id}` · `PUT /atualizar` |
| **Postagens** `/postagens` | `GET /` · `GET /{id}` · `GET /titulo/{titulo}` · `POST /` · `PUT /` · `DELETE /{id}` |
| **Temas** `/temas` | `GET /` · `GET /{id}` · `GET /descricao/{descricao}` · `POST /` · `PUT /` · `DELETE /{id}` |

---

## ✉️ Envio de e-mail

O código de redefinição de senha sai pela **API HTTP do Brevo** em produção, porque o plano gratuito do Render
[bloqueia as portas de SMTP](https://render.com/docs/free). Sem `BREVO_API_KEY`, a API usa o SMTP do Gmail.

| Variável | Uso |
|---|---|
| `BREVO_API_KEY` | Chave de API do Brevo, com permissão para e-mails transacionais |
| `MAIL_USERNAME` | E-mail remetente (verificado no Brevo); no SMTP, também é o login |
| `MAIL_PASSWORD` | Senha de app do Gmail, só para o envio por SMTP |

As variáveis ficam no painel do Render ou, localmente, em `blog-back/.env`, que não vai para o git. Como a chave do Brevo
expira após 90 dias sem uso, a API faz uma consulta com ela a cada inicialização e registra no log se foi aceita.

---

## 👩🏽‍💻 Autora

<img src="blog-front/public/fotoAutora.jpeg" alt="Fabyola Campos" width="110" align="left" style="border-radius:50%; margin-right:16px"/>

**Fabyola Campos**

Apaixonada por tecnologia, livros e café. Sempre em busca de aprender algo novo a cada página.

[LinkedIn](https://www.linkedin.com/in/fabyola-campos/) · [GitHub](https://github.com/fabyolafc) · [Portfólio](https://fabyola.netlify.app) · [Instagram](https://www.instagram.com/fabyolacampos/)

<br clear="left"/>

---

<p align="center">Feito com ☕ e páginas viradas.</p>
