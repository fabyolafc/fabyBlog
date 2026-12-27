import React, { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import FavoriteIcon from '@mui/icons-material/Favorite';
import FavoriteBorderIcon from '@mui/icons-material/FavoriteBorder';
import Postagem from '../../../models/Postagem';
import { curtir } from '../../../services/Service';
import { useAuth } from '../../../hooks/useAuth';
import { notify } from '../../../utils/notify';
import './Interacoes.css';

function Curtir({ post }: { post: Postagem }) {
    const { token, header } = useAuth(false);
    const navigate = useNavigate();
    const location = useLocation();
    const [curtiu, setCurtiu] = useState(Boolean(post.curtiu));
    const [total, setTotal] = useState(post.curtidas || 0);
    const [enviando, setEnviando] = useState(false);

    useEffect(() => {
        setCurtiu(Boolean(post.curtiu));
        setTotal(post.curtidas || 0);
    }, [post.id, post.curtiu, post.curtidas]);

    async function alternar() {
        if (token === '') {
            notify.info('Entre para curtir as postagens.');
            navigate('/login', { state: { de: location.pathname } });
            return;
        }
        const novo = !curtiu;
        setEnviando(true);
        setCurtiu(novo);
        setTotal((t) => t + (novo ? 1 : -1));
        try {
            await curtir(post.id, novo, header);
        } catch (e) {
            setCurtiu(!novo);
            setTotal((t) => t + (novo ? -1 : 1));
            notify.error('Não foi possível registrar a curtida.');
        } finally {
            setEnviando(false);
        }
    }

    return (
        <button
            type="button"
            className={`curtir ${curtiu ? 'curtiu' : ''}`}
            onClick={alternar}
            disabled={enviando}
            aria-pressed={curtiu}
            aria-label={`Curtir (${total} ${total === 1 ? 'curtida' : 'curtidas'})`}
        >
            {curtiu ? <FavoriteIcon /> : <FavoriteBorderIcon />} {total}
        </button>
    );
}

export default Curtir;
