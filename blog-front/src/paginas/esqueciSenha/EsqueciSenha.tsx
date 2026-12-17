import React, { FormEvent, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { redefinirSenha, solicitarCodigoSenha } from '../../services/Service';
import { notify } from '../../utils/notify';
import AuthCover from '../login/AuthCover';
import '../login/Login.css';

function EsqueciSenha() {
    const navigate = useNavigate();
    const [codigoEnviado, setCodigoEnviado] = useState(false);
    const [carregando, setCarregando] = useState(false);
    const [usuario, setUsuario] = useState('');
    const [codigo, setCodigo] = useState('');
    const [senha, setSenha] = useState('');
    const [confirmarSenha, setConfirmarSenha] = useState('');

    async function pedirCodigo(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setCarregando(true);
        try {
            await solicitarCodigoSenha(usuario);
            setCodigoEnviado(true);
        } catch (error) {
            notify.error('Não foi possível enviar o código. Tente novamente.');
        } finally {
            setCarregando(false);
        }
    }

    async function salvarSenha(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        if (senha.length < 8) {
            notify.error('A senha precisa ter no mínimo 8 caracteres.');
            return;
        }
        if (confirmarSenha !== senha) {
            notify.error('As senhas não conferem.');
            return;
        }

        setCarregando(true);
        try {
            await redefinirSenha(usuario, codigo, senha);
            notify.success('Senha redefinida! Agora é só entrar.');
            navigate('/login');
        } catch (error: any) {
            notify.error(
                error?.response?.status === 400
                    ? 'Código inválido ou expirado.'
                    : 'Não foi possível redefinir a senha. Tente novamente.'
            );
        } finally {
            setCarregando(false);
        }
    }

    function voltarParaEmail() {
        setCodigo('');
        setCodigoEnviado(false);
    }

    return (
        <div className="auth">
            <AuthCover />

            <section className="auth-form-side">
                <div className="auth-card notebook spiral">
                    <span className="eyebrow">virando a página</span>
                    <h1>Redefinir senha</h1>

                    {!codigoEnviado ? (
                        <>
                            <p className="auth-sub">Enviaremos um código para o seu e-mail.</p>
                            <form key="email" onSubmit={pedirCodigo}>
                                <div className="field">
                                    <label htmlFor="usuario">E-mail</label>
                                    <input id="usuario" type="email" placeholder="voce@email.com" autoComplete="email" value={usuario} onChange={(e) => setUsuario(e.target.value)} required />
                                </div>
                                <button className="btn btn-primary btn-block" type="submit" disabled={carregando}>
                                    {carregando ? <span className="loading-dots">Enviando</span> : 'Enviar código'}
                                </button>
                                {carregando && (
                                    <p className="auth-wait">O servidor pode levar até 1 minuto para acordar ☕</p>
                                )}
                            </form>
                        </>
                    ) : (
                        <>
                            <p className="auth-sub">
                                Se <b>{usuario}</b> tiver cadastro, o código chega em instantes e vale por 15 minutos.
                                Confira também o spam.
                            </p>
                            <form key="codigo" onSubmit={salvarSenha}>
                                <div className="field">
                                    <label htmlFor="codigo">Código</label>
                                    <input id="codigo" inputMode="numeric" pattern="[0-9]{6}" maxLength={6} title="Os 6 números enviados por e-mail" placeholder="000000" autoComplete="one-time-code" value={codigo} onChange={(e) => setCodigo(e.target.value)} required autoFocus />
                                </div>
                                <div className="field-row">
                                    <div className="field">
                                        <label htmlFor="senha">Nova senha</label>
                                        <input id="senha" type="password" placeholder="mín. 8 caracteres" autoComplete="new-password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
                                    </div>
                                    <div className="field">
                                        <label htmlFor="confirmarSenha">Confirmar senha</label>
                                        <input id="confirmarSenha" type="password" placeholder="repita a senha" autoComplete="new-password" value={confirmarSenha} onChange={(e) => setConfirmarSenha(e.target.value)} required />
                                    </div>
                                </div>
                                <div className="form-actions">
                                    <button type="button" className="btn btn-ghost" onClick={voltarParaEmail}>Voltar</button>
                                    <button className="btn btn-primary" type="submit" disabled={carregando}>
                                        {carregando ? <span className="loading-dots">Salvando</span> : 'Salvar senha'}
                                    </button>
                                </div>
                            </form>
                        </>
                    )}

                    <p className="auth-switch">
                        Lembrou a senha? <Link to="/login">Entrar</Link>
                    </p>
                </div>
            </section>
        </div>
    );
}

export default EsqueciSenha;
