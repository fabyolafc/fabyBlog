import Midia from './Midia';
import Tema from './Tema';
import User from './User';

interface Postagem {
    id: number;
    titulo: string;
    texto: string;
    data: string;
    tema?: Tema | null
    usuario?: User | null
    midias?: Midia[] | null
    /** vazia enquanto a postagem nunca foi editada */
    editadaEm?: string | null
    curtidas?: number
    comentarios?: number
    /** se quem está logado(a) curtiu */
    curtiu?: boolean
}

export default Postagem;