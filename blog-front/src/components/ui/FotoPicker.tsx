import React, { ChangeEvent, useRef, useState } from 'react';
import { notify } from '../../utils/notify';
import './FotoPicker.css';

const LADO = 256;

/** Recorta a imagem no centro e reduz para um quadrado pequeno, em data URL */
function reduzirImagem(arquivo: File): Promise<string> {
    return new Promise((resolve, reject) => {
        const url = URL.createObjectURL(arquivo);
        const img = new Image();
        img.onload = () => {
            URL.revokeObjectURL(url);
            const canvas = document.createElement('canvas');
            canvas.width = LADO;
            canvas.height = LADO;
            const ctx = canvas.getContext('2d');
            if (!ctx) {
                reject(new Error('canvas indisponível'));
                return;
            }
            const lado = Math.min(img.naturalWidth, img.naturalHeight);
            // JPEG não tem transparência: evita fundo preto em PNGs
            ctx.fillStyle = '#fff';
            ctx.fillRect(0, 0, LADO, LADO);
            ctx.drawImage(
                img,
                (img.naturalWidth - lado) / 2,
                (img.naturalHeight - lado) / 2,
                lado,
                lado,
                0,
                0,
                LADO,
                LADO
            );
            resolve(canvas.toDataURL('image/jpeg', 0.8));
        };
        img.onerror = () => {
            URL.revokeObjectURL(url);
            reject(new Error('imagem inválida'));
        };
        img.src = url;
    });
}

interface FotoPickerProps {
    foto: string;
    onChange: (foto: string) => void;
}

function FotoPicker({ foto, onChange }: FotoPickerProps) {
    const inputRef = useRef<HTMLInputElement>(null);
    const [processando, setProcessando] = useState(false);

    async function selecionar(e: ChangeEvent<HTMLInputElement>) {
        const arquivo = e.target.files?.[0];
        e.target.value = ''; // permite escolher o mesmo arquivo de novo
        if (!arquivo) return;

        setProcessando(true);
        try {
            onChange(await reduzirImagem(arquivo));
        } catch (error) {
            notify.error('Não foi possível abrir essa imagem. Tente um arquivo JPG ou PNG.');
        } finally {
            setProcessando(false);
        }
    }

    return (
        <div className="field">
            <label htmlFor="foto">Foto (opcional)</label>
            <div className="foto-picker">
                {foto && <img src={foto} alt="Prévia da foto de perfil" />}
                <input ref={inputRef} id="foto" type="file" accept="image/*" onChange={selecionar} hidden />
                <button
                    type="button"
                    className="btn btn-ghost btn-sm"
                    onClick={() => inputRef.current?.click()}
                    disabled={processando}
                >
                    {foto ? 'Trocar foto' : 'Escolher da galeria'}
                </button>
                {foto && (
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => onChange('')}>
                        Remover
                    </button>
                )}
            </div>
        </div>
    );
}

export default FotoPicker;
