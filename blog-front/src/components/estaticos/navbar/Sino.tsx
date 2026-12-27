import React, { useEffect, useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import NotificationsNoneIcon from '@mui/icons-material/NotificationsNone';
import { busca } from '../../../services/Service';
import { useAuth } from '../../../hooks/useAuth';

const INTERVALO = 2 * 60 * 1000;

/** Atalho para as notificações, com o número de não lidas */
function Sino() {
    const { token, header } = useAuth(false);
    const { pathname } = useLocation();
    const [total, setTotal] = useState(0);

    // confere ao trocar de página e, com a aba visível, a cada 2 minutos
    useEffect(() => {
        if (token === '') return;
        let ativo = true;
        const conferir = () => {
            if (document.hidden) return;
            busca('/notificacoes/nao-lidas', (r: { total: number }) => ativo && setTotal(r.total), header).catch(() => undefined);
        };
        // a página de notificações marca tudo como lido
        if (pathname === '/notificacoes') setTotal(0);
        else conferir();
        const relogio = setInterval(conferir, INTERVALO);
        return () => {
            ativo = false;
            clearInterval(relogio);
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [token, pathname]);

    return (
        <NavLink
            to="/notificacoes"
            className="sino"
            title="Notificações"
            aria-label={total ? `Notificações, ${total} não lidas` : 'Notificações'}
        >
            <NotificationsNoneIcon />
            {total > 0 && <span className="sino-total" aria-hidden="true">{total > 9 ? '9+' : total}</span>}
        </NavLink>
    );
}

export default Sino;
