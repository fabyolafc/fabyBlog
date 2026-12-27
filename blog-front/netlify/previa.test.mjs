import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { ehRobo, resumir } from './previa.mjs';

// o projeto não é "type": "module", então a função .js é carregada como texto
const codigo = readFileSync(new URL('./edge-functions/previa.js', import.meta.url), 'utf8').replace(
    '../previa.mjs',
    new URL('./previa.mjs', import.meta.url).href
);
const { default: previa } = await import(`data:text/javascript,${encodeURIComponent(codigo)}`);

const HTML = readFileSync(new URL('../public/index.html', import.meta.url), 'utf8');
const WHATSAPP = 'WhatsApp/2.23.20.0';
const POST = {
    titulo: 'Café & "livros" <script>',
    texto: '## Oi\n**Negrito** e [link](https://a.com) $& $1',
    midias: [{ id: 'v1', tipo: 'video/mp4' }, { id: 'f1', tipo: 'image/jpeg', legenda: 'Minha estante' }],
};

async function pedir(caminho, agente, api) {
    const original = globalThis.fetch;
    let chamadas = 0;
    globalThis.fetch = async (url) => {
        chamadas++;
        return api(url);
    };
    try {
        const resposta = await previa(new Request(`https://blog.test${caminho}`, { headers: { 'user-agent': agente } }), {
            next: async () => new Response(HTML, { headers: { 'content-type': 'text/html' } }),
        });
        return { html: await resposta.text(), chamadas };
    } finally {
        globalThis.fetch = original;
    }
}

const contar = (html, trecho) => html.split(trecho).length - 1;

test('robô recebe título, resumo e a primeira foto, com o texto escapado', async () => {
    const { html } = await pedir('/postagem/7', WHATSAPP, () => Response.json(POST));
    assert.match(html, /og:title" content="Café &amp; &quot;livros&quot; &lt;script&gt;"/);
    assert.match(html, /og:description" content="Oi Negrito e link \$&amp; \$1"/);
    assert.match(html, /og:image" content="https:\/\/fabyblogg\.onrender\.com\/midias\/f1"/);
    assert.match(html, /og:image:alt" content="Minha estante"/);
    for (const tag of ['og:title"', 'og:image"', 'og:url"', 'name="description"', '<title>']) assert.equal(contar(html, tag), 1, tag);
    assert.match(html, /<div id="root">/);
});

test('sem foto, mantém a imagem geral do blog', async () => {
    const { html } = await pedir('/postagem/7', WHATSAPP, () => Response.json({ ...POST, midias: [] }));
    assert.match(html, /og:image" content="[^"]+capa\.png"/);
    assert.equal(contar(html, 'og:image"'), 1);
});

test('pessoas e outras páginas recebem o site sem consultar a API', async () => {
    const pessoa = await pedir('/postagem/7', 'Mozilla/5.0 Chrome/120', () => Response.json(POST));
    assert.equal(pessoa.html, HTML);
    assert.equal(pessoa.chamadas, 0);
    assert.equal((await pedir('/postagem/abc', WHATSAPP, () => Response.json(POST))).chamadas, 0);
});

test('postagem inexistente ou API fora do ar: prévia geral', async () => {
    assert.equal((await pedir('/postagem/7', WHATSAPP, () => new Response('', { status: 404 }))).html, HTML);
    assert.equal((await pedir('/postagem/7', WHATSAPP, () => Promise.reject(new Error('caiu')))).html, HTML);
});

test('resumo curto e reconhecimento dos robôs', () => {
    assert.equal(resumir('a'.repeat(300)).length, 160);
    assert.ok(ehRobo('LinkedInBot/1.0'));
    assert.ok(!ehRobo(null));
});
