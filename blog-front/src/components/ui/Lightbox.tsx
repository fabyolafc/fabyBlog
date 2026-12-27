import React, { useEffect, useRef } from 'react';
import CloseIcon from '@mui/icons-material/Close';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import './Lightbox.css';

export interface Foto {
    url: string;
    descricao: string;
    legenda?: string | null;
}

interface LightboxProps {
    fotos: Foto[];
    atual: number;
    onMudar: (indice: number) => void;
    onFechar: () => void;
}

/** Foto ampliada sobre a página. Esc fecha; as setas trocam de foto. */
function Lightbox({ fotos, atual, onMudar, onFechar }: LightboxProps) {
    const fecharRef = useRef<HTMLButtonElement>(null);
    const foto = fotos[atual];
    const varias = fotos.length > 1;
    const anterior = () => onMudar((atual - 1 + fotos.length) % fotos.length);
    const proxima = () => onMudar((atual + 1) % fotos.length);

    // foco no botão de fechar ao abrir; volta para a miniatura ao sair
    useEffect(() => {
        const origem = document.activeElement as HTMLElement | null;
        fecharRef.current?.focus();
        document.body.style.overflow = 'hidden';
        return () => {
            document.body.style.overflow = '';
            origem?.focus();
        };
    }, []);

    useEffect(() => {
        const teclas = (e: KeyboardEvent) => {
            if (e.key === 'Escape') onFechar();
            if (varias && e.key === 'ArrowLeft') anterior();
            if (varias && e.key === 'ArrowRight') proxima();
        };
        document.addEventListener('keydown', teclas);
        return () => document.removeEventListener('keydown', teclas);
    });

    return (
        <div className="lightbox" role="dialog" aria-modal="true" aria-label="Foto ampliada" onClick={onFechar}>
            <figure onClick={(e) => e.stopPropagation()}>
                <img src={foto.url} alt={foto.descricao} />
                {(foto.legenda || varias) && (
                    <figcaption>
                        {foto.legenda}
                        {varias && <span>{atual + 1} de {fotos.length}</span>}
                    </figcaption>
                )}
            </figure>
            {/* cliques nos botões não chegam ao fundo, que fecha */}
            <div onClick={(e) => e.stopPropagation()}>
                <button ref={fecharRef} type="button" className="lightbox-fechar" onClick={onFechar} aria-label="Fechar">
                    <CloseIcon />
                </button>
                {varias && (
                    <>
                        <button type="button" className="lightbox-anterior" onClick={anterior} aria-label="Foto anterior">
                            <ChevronLeftIcon />
                        </button>
                        <button type="button" className="lightbox-proxima" onClick={proxima} aria-label="Próxima foto">
                            <ChevronRightIcon />
                        </button>
                    </>
                )}
            </div>
        </div>
    );
}

export default Lightbox;
