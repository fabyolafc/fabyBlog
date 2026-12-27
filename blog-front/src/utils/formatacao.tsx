import React from 'react';

/*
 * Markdown simples: ## subtítulo, **negrito**, *itálico*, [link](https://...), listas e > citação.
 * Monta elementos React, nunca HTML, então o texto de uma postagem não consegue injetar código.
 */

const INLINE =
    /\*\*(.+?)\*\*|\*(\S(?:.*?\S)?)\*|\[([^\]\n]+)\]\((https?:\/\/[^\s)]+|mailto:[^\s)]+)\)|(https?:\/\/[^\s]*[^\s.,;:!?)"'])/;

const LINHAS: { tipo: Tipo; regra: RegExp }[] = [
    { tipo: 'h2', regra: /^#{1,3}\s+/ },
    { tipo: 'ul', regra: /^[-*]\s+/ },
    { tipo: 'ol', regra: /^\d+[.)]\s+/ },
    { tipo: 'blockquote', regra: /^>\s?/ },
];

type Tipo = 'p' | 'h2' | 'ul' | 'ol' | 'blockquote';

function inline(texto: string): React.ReactNode[] {
    const partes: React.ReactNode[] = [];
    let resto = texto;
    let achado = INLINE.exec(resto);
    while (achado) {
        const [tudo, negrito, italico, rotulo, destino, url] = achado;
        if (achado.index > 0) partes.push(resto.slice(0, achado.index));
        const key = partes.length;
        if (negrito) partes.push(<strong key={key}>{inline(negrito)}</strong>);
        else if (italico) partes.push(<em key={key}>{inline(italico)}</em>);
        else {
            partes.push(
                <a key={key} href={destino || url} target="_blank" rel="noopener noreferrer nofollow">
                    {rotulo || url}
                </a>
            );
        }
        resto = resto.slice(achado.index + tudo.length);
        achado = INLINE.exec(resto);
    }
    if (resto) partes.push(resto);
    return partes;
}

function separarBlocos(texto: string) {
    const blocos: { tipo: Tipo; linhas: string[] }[] = [];
    let continua = false;
    for (const linha of texto.replace(/\r\n/g, '\n').split('\n')) {
        if (!linha.trim()) {
            continua = false;
            continue;
        }
        const marca = LINHAS.find((l) => l.regra.test(linha));
        const tipo: Tipo = marca ? marca.tipo : 'p';
        const conteudo = marca ? linha.replace(marca.regra, '') : linha;
        const ultimo = blocos[blocos.length - 1];
        if (continua && ultimo.tipo === tipo && tipo !== 'h2') ultimo.linhas.push(conteudo);
        else blocos.push({ tipo, linhas: [conteudo] });
        continua = true;
    }
    return blocos;
}

export function TextoFormatado({ texto }: { texto: string }) {
    return (
        <>
            {separarBlocos(texto).map(({ tipo, linhas }, i) => {
                if (tipo === 'ul' || tipo === 'ol') {
                    const Lista = tipo;
                    return (
                        <Lista key={i}>
                            {linhas.map((linha, j) => (
                                <li key={j}>{inline(linha)}</li>
                            ))}
                        </Lista>
                    );
                }
                const Bloco = tipo;
                return (
                    <Bloco key={i}>
                        {linhas.map((linha, j) => (
                            <React.Fragment key={j}>
                                {j > 0 && <br />}
                                {inline(linha)}
                            </React.Fragment>
                        ))}
                    </Bloco>
                );
            })}
        </>
    );
}

/** O mesmo texto sem as marcas, para os resumos dos cartões */
export function textoPuro(texto: string) {
    return texto
        .replace(/^(#{1,3}|[-*]|>)\s+/gm, '')
        .replace(/\*\*(.+?)\*\*/g, '$1')
        .replace(/\*(\S(?:.*?\S)?)\*/g, '$1')
        .replace(/\[([^\]\n]+)\]\([^\s)]+\)/g, '$1');
}
