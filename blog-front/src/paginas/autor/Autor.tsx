import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import User from '../../models/User';
import { buscaId } from '../../services/Service';
import ListaPostagem from '../../components/postagens/listapostagem/ListaPostagem';
import '../perfil/Perfil.css';

/** Perfil público: nome, foto e postagens de uma pessoa */
function Autor() {
    const { id } = useParams<{ id: string }>();
    const [autor, setAutor] = useState<Pick<User, 'id' | 'nome' | 'foto'> | null>(null);
    const [erro, setErro] = useState(false);

    useEffect(() => {
        let atual = true;
        setAutor(null);
        setErro(false);
        buscaId(`/usuarios/${id}`, (dados: User) => atual && setAutor(dados), {}).catch(() => atual && setErro(true));
        return () => {
            atual = false;
        };
    }, [id]);

    if (erro) {
        return (
            <section className="page">
                <div className="container empty">
                    <span className="hand">Não encontramos essa pessoa…</span>
                    <Link to="/posts" className="btn btn-primary">Ver todas as postagens</Link>
                </div>
            </section>
        );
    }

    return (
        <section className="page">
            <div className="container">
                <div className="profile-card notebook">
                    <span className="tape" aria-hidden="true" />
                    <div className="profile-avatar">
                        {autor?.foto ? <img src={autor.foto} alt="" /> : <span>{(autor?.nome || '?').charAt(0).toUpperCase()}</span>}
                    </div>
                    <div className="profile-info">
                        <span className="eyebrow">páginas escritas por</span>
                        <h1>{autor?.nome || <span className="loading-dots">Carregando</span>}</h1>
                    </div>
                </div>
                <ListaPostagem
                    embedded
                    autorId={id}
                    vazio={<div className="empty"><span className="hand">Este caderno ainda está em branco</span></div>}
                />
            </div>
        </section>
    );
}

export default Autor;
