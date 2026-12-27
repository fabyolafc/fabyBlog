import React, { ChangeEvent, useRef, useState } from 'react';
import AddPhotoAlternateIcon from '@mui/icons-material/AddPhotoAlternate';
import CloseIcon from '@mui/icons-material/Close';
import { notify } from '../../utils/notify';
import { ehVideo, MAX_MIDIAS, MAX_VIDEO_MB, prepararArquivo } from '../../utils/midia';
import './MidiaPicker.css';

/** Mídia no formulário: já publicada (id) ou escolhida agora (arquivo) */
export interface MidiaItem {
    chave: string;
    tipo: string;
    url: string;
    legenda?: string | null;
    id?: string;
    arquivo?: Blob;
}

interface MidiaPickerProps {
    itens: MidiaItem[];
    onAdicionar: (novos: MidiaItem[]) => void;
    onRemover: (item: MidiaItem) => void;
    onLegenda: (item: MidiaItem, legenda: string) => void;
    desabilitado?: boolean;
}

function MidiaPicker({ itens, onAdicionar, onRemover, onLegenda, desabilitado = false }: MidiaPickerProps) {
    const inputRef = useRef<HTMLInputElement>(null);
    const [preparando, setPreparando] = useState(false);
    const vagas = MAX_MIDIAS - itens.length;

    async function selecionar(e: ChangeEvent<HTMLInputElement>) {
        const arquivos = Array.from(e.target.files || []);
        e.target.value = ''; // permite escolher o mesmo arquivo de novo
        if (arquivos.length === 0) return;

        if (arquivos.length > vagas) {
            notify.warn(`Cada postagem aceita até ${MAX_MIDIAS} fotos ou vídeos.`);
        }

        setPreparando(true);
        const novos: MidiaItem[] = [];
        for (const arquivo of arquivos.slice(0, vagas)) {
            try {
                const pronto = await prepararArquivo(arquivo);
                const url = URL.createObjectURL(pronto);
                novos.push({ chave: url, url, tipo: pronto.type, arquivo: pronto });
            } catch (error) {
                notify.error((error as Error).message);
            }
        }
        setPreparando(false);
        if (novos.length) onAdicionar(novos);
    }

    return (
        <div className="field">
            <label htmlFor="midias">Fotos e vídeos (opcional)</label>
            {itens.length > 0 && (
                <ul className="midia-lista">
                    {itens.map((item, i) => (
                        <li key={item.chave}>
                            <div className="midia-previa">
                                {ehVideo(item.tipo) ? (
                                    <video src={item.url} controls muted playsInline preload="metadata" />
                                ) : (
                                    <img src={item.url} alt={`Prévia da foto ${i + 1}`} />
                                )}
                                <button
                                    type="button"
                                    className="midia-remover"
                                    onClick={() => onRemover(item)}
                                    disabled={desabilitado}
                                    aria-label={`Remover ${ehVideo(item.tipo) ? 'vídeo' : 'foto'} ${i + 1}`}
                                >
                                    <CloseIcon />
                                </button>
                            </div>
                            <input
                                type="text"
                                className="midia-legenda"
                                placeholder="Legenda (opcional)"
                                aria-label={`Legenda ${ehVideo(item.tipo) ? 'do vídeo' : 'da foto'} ${i + 1}`}
                                maxLength={150}
                                value={item.legenda || ''}
                                onChange={(e) => onLegenda(item, e.target.value)}
                                disabled={desabilitado}
                            />
                        </li>
                    ))}
                </ul>
            )}
            <input
                ref={inputRef}
                id="midias"
                type="file"
                accept="image/*,video/*"
                multiple
                onChange={selecionar}
                disabled={desabilitado || preparando || vagas <= 0}
                hidden
            />
            <button
                type="button"
                className="btn btn-ghost btn-sm midia-adicionar"
                onClick={() => inputRef.current?.click()}
                disabled={desabilitado || preparando || vagas <= 0}
            >
                <AddPhotoAlternateIcon />
                {preparando ? <span className="loading-dots">Preparando</span> : 'Adicionar fotos ou vídeos'}
            </button>
            <span className="hint">
                {itens.length} de {MAX_MIDIAS} · vídeos de até {MAX_VIDEO_MB} MB
            </span>
        </div>
    );
}

export default MidiaPicker;
