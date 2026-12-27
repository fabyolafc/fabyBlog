import Midia from '../models/Midia';
import { api } from '../services/Service';

// Os mesmos limites do MidiaService, no back-end
export const MAX_MIDIAS = 4;
const MB = 1024 * 1024;
const MAX_IMAGEM = 5 * MB;
export const MAX_VIDEO_MB = 25;

const LADO_MAXIMO = 1600;

export const urlMidia = (midia: Midia) => `${api.defaults.baseURL}/midias/${midia.id}`;

export const ehVideo = (tipo: string) => tipo.startsWith('video/');

/** Reduz a foto mantendo a proporção, para carregar rápido e ocupar pouco espaço */
function reduzirFoto(arquivo: File): Promise<Blob> {
    return new Promise((resolve, reject) => {
        const url = URL.createObjectURL(arquivo);
        const img = new Image();
        img.onload = () => {
            URL.revokeObjectURL(url);
            const escala = Math.min(1, LADO_MAXIMO / Math.max(img.naturalWidth, img.naturalHeight));
            const canvas = document.createElement('canvas');
            canvas.width = Math.max(1, Math.round(img.naturalWidth * escala));
            canvas.height = Math.max(1, Math.round(img.naturalHeight * escala));
            const ctx = canvas.getContext('2d');
            if (!ctx) {
                reject(new Error('canvas indisponível'));
                return;
            }
            // JPEG não tem transparência: evita fundo preto em PNGs
            ctx.fillStyle = '#fff';
            ctx.fillRect(0, 0, canvas.width, canvas.height);
            ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
            canvas.toBlob((blob) => (blob ? resolve(blob) : reject(new Error('falha ao reduzir'))), 'image/jpeg', 0.82);
        };
        img.onerror = () => {
            URL.revokeObjectURL(url);
            reject(new Error('imagem inválida'));
        };
        img.src = url;
    });
}

/** Confirma que o navegador consegue mostrar o vídeo antes de enviá-lo */
function conferirVideo(arquivo: File): Promise<void> {
    return new Promise((resolve, reject) => {
        const url = URL.createObjectURL(arquivo);
        const video = document.createElement('video');
        const fim = (ok: boolean) => {
            URL.revokeObjectURL(url);
            if (ok) resolve();
            else reject(new Error('vídeo inválido'));
        };
        video.preload = 'metadata';
        video.muted = true;
        // sem largura = só o áudio foi reconhecido
        video.onloadedmetadata = () => fim(video.videoWidth > 0);
        video.onerror = () => fim(false);
        video.src = url;
    });
}

/** Valida e prepara o arquivo escolhido. Em caso de problema, lança um Error com a mensagem para a tela. */
export async function prepararArquivo(arquivo: File): Promise<Blob> {
    if (ehVideo(arquivo.type)) {
        if (arquivo.size > MAX_VIDEO_MB * MB) {
            throw new Error(`O vídeo "${arquivo.name}" passa de ${MAX_VIDEO_MB} MB. Tente um trecho menor.`);
        }
        try {
            await conferirVideo(arquivo);
        } catch (e) {
            throw new Error(`Não foi possível abrir "${arquivo.name}". Tente um vídeo MP4.`);
        }
        return arquivo;
    }

    // GIF vai como está, para não perder a animação
    if (arquivo.type === 'image/gif') {
        if (arquivo.size > MAX_IMAGEM) throw new Error(`O GIF "${arquivo.name}" passa de 5 MB.`);
        return arquivo;
    }

    try {
        return await reduzirFoto(arquivo);
    } catch (e) {
        throw new Error(`Não foi possível abrir "${arquivo.name}". Tente uma foto JPG ou PNG.`);
    }
}
