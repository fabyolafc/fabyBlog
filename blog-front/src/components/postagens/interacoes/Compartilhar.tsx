import React, { useEffect, useRef, useState } from 'react';
import ShareIcon from '@mui/icons-material/Share';
import LinkIcon from '@mui/icons-material/Link';
import LinkedInIcon from '@mui/icons-material/LinkedIn';
import WhatsAppIcon from '@mui/icons-material/WhatsApp';
import Postagem from '../../../models/Postagem';
import { notify } from '../../../utils/notify';
import './Interacoes.css';

interface CompartilharProps {
    post: Postagem;
    /** Só o ícone, para os cartões */
    compacto?: boolean;
}

/** No celular abre a lista de aplicativos do aparelho; no computador, um menu próprio. */
function Compartilhar({ post, compacto }: CompartilharProps) {
    const [aberto, setAberto] = useState(false);
    const caixa = useRef<HTMLDivElement>(null);
    const url = `${window.location.origin}/postagem/${post.id}`;

    useEffect(() => {
        if (!aberto) return;
        const fora = (e: MouseEvent) => !caixa.current?.contains(e.target as Node) && setAberto(false);
        const esc = (e: KeyboardEvent) => e.key === 'Escape' && setAberto(false);
        document.addEventListener('mousedown', fora);
        document.addEventListener('keydown', esc);
        return () => {
            document.removeEventListener('mousedown', fora);
            document.removeEventListener('keydown', esc);
        };
    }, [aberto]);

    async function abrir() {
        const celular = window.matchMedia?.('(pointer: coarse)').matches;
        if (celular && typeof navigator.share === 'function') {
            try {
                await navigator.share({ title: post.titulo, text: post.titulo, url });
                return;
            } catch (e) {
                if ((e as Error).name === 'AbortError') return; // a pessoa desistiu
            }
        }
        setAberto((a) => !a);
    }

    async function copiar() {
        setAberto(false);
        try {
            await navigator.clipboard.writeText(url);
            notify.success('Link copiado!');
        } catch (e) {
            window.prompt('Copie o link da postagem:', url);
        }
    }

    const externo = { target: '_blank', rel: 'noopener noreferrer', onClick: () => setAberto(false) };

    return (
        <div className="compartilhar" ref={caixa}>
            <button
                type="button"
                className={compacto ? 'curtir' : 'btn btn-outline btn-sm'}
                onClick={abrir}
                aria-expanded={aberto}
                aria-label="Compartilhar"
                title="Compartilhar"
            >
                <ShareIcon /> {!compacto && 'Compartilhar'}
            </button>
            {aberto && (
                <div className="compartilhar-opcoes">
                    <a href={`https://wa.me/?text=${encodeURIComponent(`${post.titulo}\n${url}`)}`} {...externo}>
                        <WhatsAppIcon /> WhatsApp
                    </a>
                    <a href={`https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(url)}`} {...externo}>
                        <LinkedInIcon /> LinkedIn
                    </a>
                    <button type="button" onClick={copiar}>
                        <LinkIcon /> Copiar link
                    </button>
                </div>
            )}
        </div>
    );
}

export default Compartilhar;
