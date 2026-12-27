import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Notificacao from '../../models/Notificacao';
import { busca, put } from '../../services/Service';
import { useAuth } from '../../hooks/useAuth';
import { formatDate, formatTime } from '../../utils/notify';
import Avatar from '../../components/ui/Avatar';
import './Notificacoes.css';

function Notificacoes() {
    const { token, header } = useAuth();
    const [lista, setLista] = useState<Notificacao[]>([]);
    const [estado, setEstado] = useState<'carregando' | 'ok' | 'erro'>('carregando');

    useEffect(() => {
        if (token === '') return;
        let ativo = true;
        busca('/notificacoes', (dados: Notificacao[]) => {
            if (!ativo) return;
            setLista(dados);
            setEstado('ok');
            // a lista na tela mantém o destaque das novas até a próxima visita
            if (dados.some((n) => !n.lida)) put('/notificacoes/lidas', null, () => undefined, header).catch(() => undefined);
        }, header).catch(() => ativo && setEstado('erro'));
        return () => {
            ativo = false;
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [token]);

    return (
        <section className="page">
            <div className="container notificacoes-wrap">
                <div className="page-header">
                    <div>
                        <span className="eyebrow">recados para você</span>
                        <h1>Notificações</h1>
                    </div>
                </div>

                {estado === 'carregando' && (
                    <div className="empty"><span className="hand loading-dots">Conferindo os recados</span></div>
                )}
                {estado === 'erro' && (
                    <div className="empty"><span className="hand">Não foi possível carregar os recados…</span></div>
                )}
                {estado === 'ok' && lista.length === 0 && (
                    <div className="empty">
                        <span className="hand">Nenhum recado por enquanto</span>
                        <p>Você será avisado(a) aqui quando alguém curtir ou comentar as suas postagens.</p>
                    </div>
                )}

                <ul className="notificacoes">
                    {lista.map((n) => (
                        <li key={n.id} className={n.lida ? '' : 'nova'}>
                            <Avatar nome={n.autor.nome} foto={n.autor.foto} />
                            <div>
                                <p>
                                    <Link to={`/autor/${n.autor.id}`}>{n.autor.nome}</Link>{' '}
                                    {n.tipo === 'CURTIDA' ? 'curtiu' : 'comentou em'}{' '}
                                    <Link to={`/postagem/${n.postagemId}`}>{n.postagemTitulo}</Link>
                                </p>
                                {n.comentario && <blockquote>{n.comentario}</blockquote>}
                                <time dateTime={n.data}>
                                    {!n.lida && <strong>nova · </strong>}
                                    {formatDate(n.data)} · {formatTime(n.data)}
                                </time>
                            </div>
                        </li>
                    ))}
                </ul>
            </div>
        </section>
    );
}

export default Notificacoes;
