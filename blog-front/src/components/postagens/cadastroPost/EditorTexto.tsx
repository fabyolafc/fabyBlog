import React, { useRef, useState } from 'react';
import FormatBoldIcon from '@mui/icons-material/FormatBold';
import FormatItalicIcon from '@mui/icons-material/FormatItalic';
import FormatListBulletedIcon from '@mui/icons-material/FormatListBulleted';
import FormatQuoteIcon from '@mui/icons-material/FormatQuote';
import LinkIcon from '@mui/icons-material/Link';
import TitleIcon from '@mui/icons-material/Title';
import { TextoFormatado } from '../../../utils/formatacao';
import '../../../paginas/postagem/PostagemDetalhe.css';

interface EditorTextoProps {
    valor: string;
    onChange: (valor: string) => void;
    maximo: number;
}

/** Campo de texto com botões de formatação e prévia */
function EditorTexto({ valor, onChange, maximo }: EditorTextoProps) {
    const ref = useRef<HTMLTextAreaElement>(null);
    const [previa, setPrevia] = useState(false);

    /** Troca o trecho [inicio, fim) e deixa selecionada a parte que a pessoa deve escrever */
    function trocar(inicio: number, fim: number, novo: string, selecao: [number, number]) {
        const texto = valor.slice(0, inicio) + novo + valor.slice(fim);
        if (texto.length > maximo) return;
        onChange(texto);
        setTimeout(() => {
            ref.current?.focus();
            ref.current?.setSelectionRange(inicio + selecao[0], inicio + selecao[1]);
        });
    }

    function envolver(antes: string, depois: string, exemplo: string) {
        const campo = ref.current;
        if (!campo) return;
        const trecho = valor.slice(campo.selectionStart, campo.selectionEnd) || exemplo;
        trocar(campo.selectionStart, campo.selectionEnd, antes + trecho + depois, [antes.length, antes.length + trecho.length]);
    }

    function link() {
        const campo = ref.current;
        if (!campo) return;
        const trecho = valor.slice(campo.selectionStart, campo.selectionEnd) || 'texto do link';
        const antes = `[${trecho}](`;
        trocar(campo.selectionStart, campo.selectionEnd, `${antes}https://)`, [antes.length, antes.length + 8]);
    }

    /** Põe a marca no começo de cada linha selecionada */
    function linhas(marca: string) {
        const campo = ref.current;
        if (!campo) return;
        const inicio = valor.lastIndexOf('\n', campo.selectionStart - 1) + 1;
        const novo = valor.slice(inicio, campo.selectionEnd).split('\n').map((l) => marca + l).join('\n');
        trocar(inicio, campo.selectionEnd, novo, [novo.length, novo.length]);
    }

    const botoes = [
        { nome: 'Negrito', icone: <FormatBoldIcon />, acao: () => envolver('**', '**', 'negrito') },
        { nome: 'Itálico', icone: <FormatItalicIcon />, acao: () => envolver('*', '*', 'itálico') },
        { nome: 'Subtítulo', icone: <TitleIcon />, acao: () => linhas('## ') },
        { nome: 'Lista', icone: <FormatListBulletedIcon />, acao: () => linhas('- ') },
        { nome: 'Citação', icone: <FormatQuoteIcon />, acao: () => linhas('> ') },
        { nome: 'Link', icone: <LinkIcon />, acao: link },
    ];

    return (
        <>
            <div className="editor-barra" role="toolbar" aria-label="Formatação do texto">
                {botoes.map((b) => (
                    <button key={b.nome} type="button" onClick={b.acao} disabled={previa} aria-label={b.nome} title={b.nome}>
                        {b.icone}
                    </button>
                ))}
                <button type="button" className="editor-previa-btn" onClick={() => setPrevia(!previa)} aria-pressed={previa}>
                    {previa ? 'Continuar escrevendo' : 'Ver como fica'}
                </button>
            </div>
            {previa ? (
                <div className="editor-previa leitura-texto">
                    {valor.trim() ? <TextoFormatado texto={valor} /> : <p>Nada escrito ainda.</p>}
                </div>
            ) : (
                <textarea
                    ref={ref}
                    id="texto"
                    name="texto"
                    placeholder="Escreva aqui o que está pensando..."
                    value={valor}
                    maxLength={maximo}
                    onChange={(e) => onChange(e.target.value)}
                />
            )}
        </>
    );
}

export default EditorTexto;
