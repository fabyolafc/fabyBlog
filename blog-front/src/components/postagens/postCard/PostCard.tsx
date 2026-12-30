import React from 'react';
import { Link } from 'react-router-dom';
import { useSelector } from 'react-redux';
import EditIcon from '@mui/icons-material/Edit';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import ChatBubbleOutlineIcon from '@mui/icons-material/ChatBubbleOutline';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import Postagem from '../../../models/Postagem';
import { TokenState } from '../../../store/tokens/tokensReducer';
import { formatDataCurta, tempoLeitura } from '../../../utils/notify';
import { ehVideo, urlMidia } from '../../../utils/midia';
import { textoPuro } from '../../../utils/formatacao';
import Avatar from '../../ui/Avatar';
import Curtir from '../interacoes/Curtir';
import Compartilhar from '../interacoes/Compartilhar';
import './PostCard.css';

export const stickers = ['sticky-yellow', 'sticky-pink', 'sticky-green', 'sticky-blue'];

interface PostCardProps {
    post: Postagem;
    index?: number;
}

function PostCard({ post, index = 0 }: PostCardProps) {
    const userId = useSelector<TokenState, TokenState['id']>((state) => state.id);
    const nome = post.usuario?.nome || 'Anônimo';
    const sticker = stickers[(post.tema?.id ?? index) % stickers.length];
    const podeEditar = post.usuario?.id !== undefined && String(post.usuario.id) === userId;
    const admin = useSelector<TokenState, TokenState['admin']>((state) => state.admin);
    const midias = post.midias || [];
    const capa = midias[0];
    const link = `/postagem/${post.id}`;

    return (
        <article className={`post-card ${capa ? '' : 'post-card-texto'}`} style={{ ['--tilt' as any]: `${index % 2 === 0 ? -0.6 : 0.6}deg` }}>
            <span className="tape" aria-hidden="true" />

            <header className="post-card-head">
                {post.tema?.descricao && (
                    <span className={`post-tag ${sticker}`} title={post.tema.descricao}>#{post.tema.descricao}</span>
                )}
                <time className="post-date" dateTime={post.data}>
                    {formatDataCurta(post.data)}
                    {post.editadaEm && ' · editado'}
                </time>
            </header>

            {capa && (
                <Link to={link} className="post-capa" aria-label={`Abrir a postagem ${post.titulo}`}>
                    {ehVideo(capa.tipo) ? (
                        <>
                            {/* #t faz o celular mostrar um quadro do vídeo como capa */}
                            <video src={`${urlMidia(capa)}#t=0.1`} preload="metadata" muted playsInline />
                            <span className="post-capa-play"><PlayArrowIcon /></span>
                        </>
                    ) : (
                        <img src={urlMidia(capa)} alt={capa.legenda || ''} loading="lazy" />
                    )}
                    {midias.length > 1 && <span className="post-capa-mais">+{midias.length - 1}</span>}
                </Link>
            )}

            <h3 className="post-title">
                <Link to={link}>{post.titulo}</Link>
            </h3>
            <p className="post-text">{textoPuro(post.texto)}</p>
            <div className="post-rodape">
                <Link to={link} className="post-more">
                    Ler mais <span aria-hidden="true">→</span>
                </Link>
                <div className="post-reacoes">
                    <Curtir post={post} />
                    <Link
                        to={link}
                        className="contagem-comentarios"
                        aria-label={`${post.comentarios || 0} comentários`}
                    >
                        <ChatBubbleOutlineIcon /> {post.comentarios || 0}
                    </Link>
                    <Compartilhar post={post} compacto />
                </div>
            </div>

            <footer className="post-card-foot">
                <div className="post-author">
                    <Avatar nome={nome} foto={post.usuario?.foto} />
                    <div>
                        <strong>{post.usuario ? <Link to={`/autor/${post.usuario.id}`}>{nome}</Link> : nome}</strong>
                        <span>{tempoLeitura(post.texto)}</span>
                    </div>
                </div>

                {(podeEditar || admin) && (
                    <div className="post-actions">
                        {podeEditar && (
                            <Link to={`/formularioPostagem/${post.id}`} className="icon-btn" aria-label="Editar postagem" title="Editar">
                                <EditIcon />
                            </Link>
                        )}
                        <Link to={`/deletarPostagem/${post.id}`} className="icon-btn icon-btn-danger" aria-label="Apagar postagem" title="Apagar">
                            <DeleteOutlineIcon />
                        </Link>
                    </div>
                )}
            </footer>
        </article>
    );
}

export default PostCard;
