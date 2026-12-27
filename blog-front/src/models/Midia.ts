/** Foto ou vídeo de uma postagem */
interface Midia {
    id: string;
    /** ex.: image/jpeg, video/mp4 */
    tipo: string;
    legenda?: string | null;
}

export default Midia;
