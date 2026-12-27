import React, { useState } from 'react';
import Midia from '../../../models/Midia';
import { ehVideo, urlMidia } from '../../../utils/midia';
import Lightbox from '../../ui/Lightbox';
import './Galeria.css';

interface GaleriaProps {
    midias?: Midia[] | null;
    titulo: string;
}

/** Fotos e vídeos na página de leitura */
function Galeria({ midias, titulo }: GaleriaProps) {
    const [aberta, setAberta] = useState<number | null>(null);

    if (!midias || midias.length === 0) return null;

    const fotos = midias
        .filter((m) => !ehVideo(m.tipo))
        .map((m, i) => ({
            id: m.id,
            url: urlMidia(m),
            legenda: m.legenda,
            descricao: m.legenda || `Foto ${i + 1} da postagem ${titulo}`,
        }));

    return (
        <>
            <div className={`galeria ${midias.length === 1 ? 'galeria-unica' : ''}`}>
                {midias.map((midia) => {
                    const indice = fotos.findIndex((f) => f.id === midia.id);
                    return (
                        <figure key={midia.id}>
                            {indice < 0 ? (
                                <video
                                    src={urlMidia(midia)}
                                    controls
                                    playsInline
                                    preload="metadata"
                                    aria-label={midia.legenda || `Vídeo da postagem ${titulo}`}
                                />
                            ) : (
                                <button type="button" onClick={() => setAberta(indice)} title="Ampliar foto">
                                    <img src={fotos[indice].url} alt={fotos[indice].descricao} />
                                </button>
                            )}
                            {midia.legenda && <figcaption>{midia.legenda}</figcaption>}
                        </figure>
                    );
                })}
            </div>
            {aberta !== null && (
                <Lightbox fotos={fotos} atual={aberta} onMudar={setAberta} onFechar={() => setAberta(null)} />
            )}
        </>
    );
}

export default Galeria;
