import { aplicarPrevia, ehRobo } from '../previa.mjs';

const API_PADRAO = 'https://fabyblogg.onrender.com';
const ESPERA_MAXIMA = 8000;

/** Só interfere quando quem pede é um robô de prévia; as pessoas recebem o site direto. */
export default async function previa(request, context) {
    const pagina = await context.next();
    const id = new URL(request.url).pathname.match(/^\/postagem\/(\d+)\/?$/)?.[1];

    if (!id || !ehRobo(request.headers.get('user-agent'))) return pagina;

    const api = globalThis.Netlify?.env.get('REACT_APP_API_URL') || API_PADRAO;
    let postagem;
    try {
        const resposta = await fetch(`${api}/postagens/${id}`, { signal: AbortSignal.timeout(ESPERA_MAXIMA) });
        if (!resposta.ok) return pagina;
        postagem = await resposta.json();
    } catch (e) {
        return pagina; // API dormindo ou fora do ar: vai a prévia geral do blog
    }

    const cabecalhos = new Headers(pagina.headers);
    cabecalhos.delete('content-length');
    cabecalhos.delete('content-encoding');
    cabecalhos.delete('etag');
    return new Response(aplicarPrevia(await pagina.text(), postagem, { url: request.url, api }), {
        status: pagina.status,
        headers: cabecalhos,
    });
}

export const config = { path: '/postagem/*' };
