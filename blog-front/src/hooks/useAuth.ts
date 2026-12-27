import { useEffect } from 'react';
import { useSelector } from 'react-redux';
import { useLocation, useNavigate } from 'react-router-dom';
import { TokenState } from '../store/tokens/tokensReducer';
import { consumirSessaoExpirada, notify } from '../utils/notify';

/**
 * Retorna o token e o id do usuário logado.
 * Se não houver token (e redirect = true), redireciona para o login, que depois volta para cá.
 */
export function useAuth(redirect: boolean = true) {
    const navigate = useNavigate();
    const { pathname } = useLocation();
    const token = useSelector<TokenState, TokenState['tokens']>((state) => state.tokens);
    const userId = useSelector<TokenState, TokenState['id']>((state) => state.id);

    useEffect(() => {
        if (redirect && token === '') {
            // se a sessão expirou, o aviso já apareceu
            if (!consumirSessaoExpirada()) notify.error('Você precisa estar logado(a)');
            navigate('/login', { state: { de: pathname } });
        }
    }, [token, navigate, redirect, pathname]);

    return { token, userId, header: token ? { headers: { Authorization: token } } : {} };
}
