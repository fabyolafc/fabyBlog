import React, { FormEvent, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import EditIcon from '@mui/icons-material/Edit';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import Comentario from '../../../models/Comentario';
import { busca, deleteId, post, put } from '../../../services/Service';
import { useAuth } from '../../../hooks/useAuth';
import { formatDate, formatTime, notify } from '../../../utils/notify';
import Avatar from '../../ui/Avatar';
import './Interacoes.css';

const MAXIMO = 500;

interface ComentariosProps {
    postId: number;
    /** quem escreveu a postagem pode apagar qualquer comentário dela */
    autoraId?: number;
}

function Comentarios({ postId, autoraId }: ComentariosProps) {
    const { token, userId, admin, header } = useAuth(false);
    const [lista, setLista] = useState<Comentario[]>([]);
    const [estado, setEstado] = useState<'carregando' | 'ok' | 'erro'>('carregando');
    const [texto, setTexto] = useState('');
    const [enviando, setEnviando] = useState(false);
    const [edicao, setEdicao] = useState<{ id: number; texto: string } | null>(null);
    const [salvando, setSalvando] = useState(false);
    const url = `/postagens/${postId}/comentarios`;

    useEffect(() => {
        let ativo = true;
        busca(url, (dados: Comentario[]) => {
            if (!ativo) return;
            setLista(dados);
            setEstado('ok');
        }, {}).catch(() => ativo && setEstado('erro'));
        return () => {
            ativo = false;
        };
    }, [url]);

    async function comentar(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        if (!texto.trim()) return;
        setEnviando(true);
        try {
            await post(url, { texto: texto.trim() }, (novo: Comentario) => setLista((atual) => [...atual, novo]), header);
            setTexto('');
        } catch (error) {
            if ((error as any)?.response?.status === 429) {
                notify.warn('Calma, muitos recados de uma vez! Espere um minutinho.');
            } else {
                notify.error('Não foi possível enviar o comentário.');
            }
        } finally {
            setEnviando(false);
        }
    }

    async function salvarEdicao(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        if (!edicao || !edicao.texto.trim()) return;
        setSalvando(true);
        try {
            await put(
                `/comentarios/${edicao.id}`,
                { texto: edicao.texto.trim() },
                (salvo: Comentario) => setLista((atual) => atual.map((c) => (c.id === salvo.id ? salvo : c))),
                header
            );
            setEdicao(null);
        } catch (error) {
            notify.error('Não foi possível editar o comentário.');
        } finally {
            setSalvando(false);
        }
    }

    async function apagar(comentario: Comentario) {
        if (!window.confirm('Apagar este comentário?')) return;
        try {
            await deleteId(`/comentarios/${comentario.id}`, header);
            setLista((atual) => atual.filter((c) => c.id !== comentario.id));
        } catch (error) {
            notify.error('Não foi possível apagar o comentário.');
        }
    }

    return (
        <section className="comentarios" aria-labelledby="titulo-comentarios">
            <h2 id="titulo-comentarios">
                Comentários {lista.length > 0 && <span className="comentarios-total">{lista.length}</span>}
            </h2>

            {estado === 'carregando' && <p className="hand loading-dots">Lendo os recados</p>}
            {estado === 'erro' && <p>Não foi possível carregar os comentários.</p>}
            {estado === 'ok' && lista.length === 0 && <p className="comentarios-vazio">Nenhum recado por aqui ainda.</p>}

            <ul className="comentarios-lista">
                {lista.map((c) => (
                    <li key={c.id}>
                        <Avatar nome={c.usuario.nome} foto={c.usuario.foto} />
                        <div className="comentario-corpo">
                            <div className="comentario-topo">
                                <Link to={`/autor/${c.usuario.id}`}>{c.usuario.nome}</Link>
                                <time dateTime={c.data}>
                                    {formatDate(c.data)} · {formatTime(c.data)}
                                    {c.editadoEm && ' · editado'}
                                </time>
                            </div>
                            {edicao?.id === c.id ? (
                                <form onSubmit={salvarEdicao} className="field comentario-edicao">
                                    <textarea
                                        aria-label="Editar comentário"
                                        value={edicao.texto}
                                        onChange={(e) => setEdicao({ id: c.id, texto: e.target.value })}
                                        onKeyDown={(e) => e.key === 'Escape' && !salvando && setEdicao(null)}
                                        maxLength={MAXIMO}
                                        disabled={salvando}
                                        autoFocus
                                    />
                                    <div className="comentario-enviar">
                                        <span className="hint">{edicao.texto.length} de {MAXIMO}</span>
                                        <div>
                                            <button
                                                type="button"
                                                className="btn btn-ghost btn-sm"
                                                onClick={() => setEdicao(null)}
                                                disabled={salvando}
                                            >
                                                Cancelar
                                            </button>
                                            <button
                                                type="submit"
                                                className="btn btn-primary btn-sm"
                                                disabled={salvando || !edicao.texto.trim()}
                                            >
                                                {salvando ? <span className="loading-dots">Salvando</span> : 'Salvar'}
                                            </button>
                                        </div>
                                    </div>
                                </form>
                            ) : (
                                <p>{c.texto}</p>
                            )}
                        </div>
                        {token !== '' && String(c.usuario.id) === userId && edicao?.id !== c.id && (
                            <button
                                type="button"
                                className="icon-btn"
                                onClick={() => setEdicao({ id: c.id, texto: c.texto })}
                                disabled={salvando}
                                aria-label="Editar meu comentário"
                                title="Editar"
                            >
                                <EditIcon />
                            </button>
                        )}
                        {token !== '' && edicao?.id !== c.id && (admin || String(c.usuario.id) === userId || String(autoraId) === userId) && (
                            <button
                                type="button"
                                className="icon-btn icon-btn-danger"
                                onClick={() => apagar(c)}
                                aria-label={`Apagar comentário de ${c.usuario.nome}`}
                                title="Apagar"
                            >
                                <DeleteOutlineIcon />
                            </button>
                        )}
                    </li>
                ))}
            </ul>

            {token === '' ? (
                <p>
                    <Link to="/login" state={{ de: `/postagem/${postId}` }}>Entre na sua conta</Link> para comentar.
                </p>
            ) : (
                <form onSubmit={comentar} className="field">
                    <label htmlFor="comentario">Deixe um recado</label>
                    <textarea
                        id="comentario"
                        value={texto}
                        onChange={(e) => setTexto(e.target.value)}
                        maxLength={MAXIMO}
                        placeholder="O que achou desta página?"
                    />
                    <div className="comentario-enviar">
                        <span className="hint">{texto.length} de {MAXIMO}</span>
                        <button type="submit" className="btn btn-primary btn-sm" disabled={enviando || !texto.trim()}>
                            {enviando ? <span className="loading-dots">Enviando</span> : 'Comentar'}
                        </button>
                    </div>
                </form>
            )}
        </section>
    );
}

export default Comentarios;
