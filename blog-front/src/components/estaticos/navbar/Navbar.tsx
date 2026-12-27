import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import MenuIcon from '@mui/icons-material/Menu';
import CloseIcon from '@mui/icons-material/Close';
import LoginIcon from '@mui/icons-material/Login';
import LogoutIcon from '@mui/icons-material/Logout';
import AutoStoriesIcon from '@mui/icons-material/AutoStories';
import { addId, addToken } from '../../../store/tokens/actions';
import { TokenState } from '../../../store/tokens/tokensReducer';
import { notify } from '../../../utils/notify';
import Sino from './Sino';
import ThemeToggle from '../../ui/ThemeToggle';
import './Navbar.css';

const links = [
    { to: '/home', label: 'Início' },
    { to: '/posts', label: 'Postagens' },
    { to: '/temas', label: 'Temas' },
];

const linksLogado = [
    { to: '/perfil', label: 'Perfil' },
    { to: '/config', label: 'Configurações' },
];

// telas de entrada têm layout próprio, sem menu
const semMenu = ['/login', '/cadastrousuario', '/esqueci-senha'];

function Navbar() {
    const token = useSelector<TokenState, TokenState['tokens']>((state) => state.tokens);
    const navigate = useNavigate();
    const location = useLocation();
    const dispatch = useDispatch();
    const [open, setOpen] = useState(false);

    // fecha o menu mobile ao trocar de página
    useEffect(() => {
        setOpen(false);
    }, [location.pathname]);

    function goLogout() {
        dispatch(addToken(''));
        dispatch(addId(''));
        notify.info('Até logo! Você saiu da sua conta.');
        navigate('/login');
    }

    const logado = token !== '';
    if (!logado && semMenu.includes(location.pathname)) return null;

    return (
        <header className="navbar">
            <div className="container navbar-inner">
                <Link to="/home" className="brand" aria-label="Faby Blog - início">
                    <span className="brand-icon"><AutoStoriesIcon /></span>
                    <span className="brand-name">Faby</span>
                    <span className="brand-hand">blog</span>
                </Link>

                <nav className={`navbar-links ${open ? 'is-open' : ''}`}>
                    {(logado ? [...links, ...linksLogado] : links).map((l) => (
                        <NavLink
                            key={l.to}
                            to={l.to}
                            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                        >
                            {l.label}
                        </NavLink>
                    ))}
                    {logado ? (
                        <button className="btn btn-outline btn-sm nav-logout" onClick={goLogout}>
                            <LogoutIcon /> Sair
                        </button>
                    ) : (
                        <Link to="/login" state={{ de: location.pathname }} className="btn btn-outline btn-sm nav-logout">
                            <LoginIcon /> Entrar
                        </Link>
                    )}
                </nav>

                <div className="navbar-tools">
                    {logado && <Sino />}
                    <ThemeToggle />
                    <button
                        className="navbar-toggle"
                        onClick={() => setOpen(!open)}
                        aria-label={open ? 'Fechar menu' : 'Abrir menu'}
                        aria-expanded={open}
                    >
                        {open ? <CloseIcon /> : <MenuIcon />}
                    </button>

                </div>
            </div>
        </header>
    );
}

export default Navbar;
