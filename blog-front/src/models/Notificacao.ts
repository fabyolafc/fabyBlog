import User from './User';

interface Notificacao {
    id: number;
    tipo: 'CURTIDA' | 'COMENTARIO';
    autor: Pick<User, 'id' | 'nome' | 'foto'>;
    postagemId: number;
    postagemTitulo: string;
    comentario?: string | null;
    lida: boolean;
    data: string;
}

export default Notificacao;
