import User from './User';

interface Comentario {
    id: number;
    texto: string;
    data: string;
    /** vazia enquanto o comentário nunca foi editado */
    editadoEm?: string | null;
    usuario: Pick<User, 'id' | 'nome' | 'foto'>;
}

export default Comentario;
