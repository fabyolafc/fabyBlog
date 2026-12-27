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
  <a href="https://github.com/fabyolafc/fabyBlog/actions/workflows/testes.yml"><img src="https://github.com/fabyolafc/fabyBlog/actions/workflows/testes.yml/badge.svg?branch=main" alt="Testes"/></a>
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

| Leitura | Notificações |
| :---: | :---: |
| <img src="docs/postagem.png" alt="Postagem com foto e texto formatado" width="440"/> | <img src="docs/notificacoes.png" alt="Notificações de curtidas e comentários" width="440"/> |

<p align="center">
  <img src="docs/perfil.png" alt="Perfil" width="700"/>
</p>

---

## 📚 Sobre o projeto

O **Faby Blog** é um blog pessoal onde é possível se cadastrar, entrar, escrever postagens e organizá-las por temas.
O visual foi pensado como um **caderno de anotações**: folhas pautadas com margem e espiral, fita adesiva,
post-its em um mural de cortiça, letra manuscrita e uma paleta inspirada em livros — vinho, creme e verde-sálvia.

### Funcionalidades

- 🌍 **Leitura aberta**: qualquer visitante lê o blog; login só para escrever, curtir e comentar
- 🔐 **Cadastro e login** com token JWT, válido por 7 dias e cancelado ao trocar a senha
- ❤️ **Curtidas e comentários** — quem escreveu pode editar ou apagar o comentário, e a autora do post pode apagar
- 🔑 **Redefinição de senha** com código de 6 dígitos enviado por e-mail, válido por 15 minutos
- 🖼️ **Foto de perfil** escolhida da galeria
- ⏳ **Sessão expirada**: logout automático com aviso
- ✍️ **Postagens**: criar, listar, editar e apagar — editar/apagar aparecem só para a autora do post
- 📷 **Fotos e vídeos** opcionais nas postagens: até 4 por post, com fotos reduzidas antes do envio e vídeos de até 25 MB
- 🔤 **Texto formatado**: negrito, itálico, subtítulos, listas, citações e links, com prévia e até 20.000 caracteres
- 🔍 **Fotos ampliadas** na própria página, com legenda
- 📖 **Página de leitura** do post completo, com letra capitular e tempo estimado de leitura
- 🔎 **Busca** por título ou texto (ignora acentos) + **filtro por tema**, com postagens carregadas em páginas
- 📝 **Rascunho automático** e **contador de caracteres** ao escrever
- 🏷️ **Temas**: CRUD completo exibido como post-its em um mural — só quem criou altera, e temas com postagens não podem ser apagados
- 🛡️ **Moderação**: a administradora pode apagar postagens e comentários e alterar qualquer tema
- 🚦 **Limites** de tentativas de login e de comentários por minuto
- 👤 **Perfil**: dados do usuário, edição de perfil e lista das próprias postagens
- 🪪 **Perfil público** de cada autora, sem mostrar o e-mail
- 🔔 **Notificações** quando alguém curte ou comenta a sua postagem
- 🔗 **Compartilhamento** pelo WhatsApp, LinkedIn ou link copiado, com prévia de título, resumo e foto
- 🗑️ **Exclusão da própria conta**, com postagens, fotos, comentários e curtidas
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
                    1
                    └──── N Midia 1 ──── N MidiaParte
```

| Entidade | Atributos |
|---|---|
| **Usuario** | id, nome, usuario (e-mail), senha, foto |
| **Postagem** | id, titulo, texto, data, editadaEm, tema, usuario, midias |
| **Comentario** | id, texto, data, editadoEm, usuario, postagem |
| **Curtida** | usuario, postagem (uma por pessoa) |
| **Midia** | id, tipo, legenda, tamanho, ordem — o arquivo fica no banco, em partes de 1 MB (**MidiaParte**) |
| **Tema** | id, descricao, usuario |

---

## 🔌 Endpoints da API

A leitura (`GET`), o cadastro, o login e a redefinição de senha são públicos, exceto `/usuarios/all` e `/usuarios/eu`. As demais rotas exigem o
cabeçalho `Authorization` com o token retornado no login (`Bearer ...`).

| Recurso | Rotas |
|---|---|
| **Usuários** `/usuarios` | `POST /cadastrar` · `POST /logar` · `POST /esqueci-senha` · `POST /redefinir-senha` · `GET /eu` · `GET /all` · `GET /{id}` · `PUT /atualizar` |
| **Postagens** `/postagens` | `GET /?pagina=&tamanho=&tema=&autor=&busca=` · `GET /{id}` · `GET /titulo/{titulo}` · `POST /` · `PUT /` · `DELETE /{id}` |
| **Curtidas** `/postagens/{id}/curtida` | `PUT` · `DELETE` |
| **Comentários** | `GET /postagens/{id}/comentarios` · `POST /postagens/{id}/comentarios` · `PUT /comentarios/{id}` · `DELETE /comentarios/{id}` |
| **Mídias** `/midias` | `POST /` (multipart, campo `arquivo`) · `GET /{id}` |
| **Temas** `/temas` | `GET /` (`?comPostagens=true`) · `GET /{id}` · `GET /descricao/{descricao}` · `POST /` · `PUT /` · `DELETE /{id}` |

---

## 🔑 Token de login

A API assina os tokens com a variável `JWT_SECRET` (mínimo de 32 caracteres aleatórios). Sem ela, usa uma chave temporária e
todas as sessões caem a cada reinício.

---

## 🛡️ Administração

A conta cujo e-mail for igual ao da variável `ADMIN_EMAIL` administra o blog. Como o cadastro não confirma o e-mail, crie essa conta
**antes** de definir a variável. Depois, saia e entre de novo para os botões aparecerem.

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
