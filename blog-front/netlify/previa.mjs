/*
 * Prévia de links: o WhatsApp, o LinkedIn e outros não executam JavaScript, então
 * recebem a página já com título, resumo e foto da postagem.
 */

const ROBOS =
    /whatsapp|facebookexternalhit|facebot|linkedinbot|twitterbot|telegrambot|slackbot|discordbot|pinterest|skypeuripreview|googlebot|bingbot/i;

export const ehRobo = (userAgent) => ROBOS.test(userAgent || '');

export const escapar = (texto) =>
    String(texto).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

/** Texto sem as marcas de formatação, em uma linha e com até 160 caracteres */
export function resumir(texto) {
    const limpo = String(texto || '')
        .replace(/^(#{1,3}|[-*]|>|\d+[.)])\s+/gm, '')
        .replace(/\[([^\]\n]+)\]\([^\s)]+\)/g, '$1')
        .replace(/\*+/g, '')
        .replace(/\s+/g, ' ')
        .trim();
    return limpo.length > 160 ? `${limpo.slice(0, 157).trimEnd()}...` : limpo;
}

/** Troca, no HTML do site, as informações gerais pelas da postagem */
export function aplicarPrevia(html, postagem, { url, api }) {
    const titulo = escapar(postagem.titulo);
    const resumo = escapar(resumir(postagem.texto));
    const foto = (postagem.midias || []).find((m) => m.tipo.startsWith('image/'));

    const tags = [
        '<meta property="og:type" content="article" />',
        `<meta property="og:title" content="${titulo}" />`,
        `<meta property="og:description" content="${resumo}" />`,
        `<meta property="og:url" content="${escapar(url)}" />`,
        `<meta name="description" content="${resumo}" />`,
    ];
    let pagina = html
        .replace(/<title>[\s\S]*?<\/title>/i, () => `<title>${titulo} · Faby Blog</title>`)
        .replace(/<meta[^>]+(?:property="og:(?:type|title|description|url)"|name="description")[^>]*>\s*/gi, '');

    if (foto) {
        pagina = pagina.replace(/<meta[^>]+property="og:image(?::[a-z]+)?"[^>]*>\s*/gi, '');
        tags.push(
            `<meta property="og:image" content="${escapar(`${api}/midias/${foto.id}`)}" />`,
            `<meta property="og:image:alt" content="${escapar(foto.legenda || postagem.titulo)}" />`
        );
    }
    return pagina.replace('</head>', () => `${tags.join('')}</head>`);
}
