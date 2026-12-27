import React, { FormEvent, useState } from 'react';
import { batch, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { post } from '../../services/Service';
import { useAuth } from '../../hooks/useAuth';
import { addId, addToken } from '../../store/tokens/actions';
import { notify } from '../../utils/notify';

function ExcluirConta() {
    const { userId, admin, header } = useAuth(false);
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const [aberto, setAberto] = useState(false);
    const [senha, setSenha] = useState('');
    const [excluindo, setExcluindo] = useState(false);

    async function excluir(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setExcluindo(true);
        try {
            await post('/usuarios/eu/excluir', { senha }, () => undefined, header);
        } catch (error) {
            const status = (error as any)?.response?.status;
            if (status === 409) notify.error('Senha incorreta.');
            else if (status === 429) notify.error('Muitas tentativas. Espere 15 minutos.');
            else notify.error('Não foi possível excluir a conta.');
            setExcluindo(false);
            return;
        }
        try {
            localStorage.removeItem(`fabyblog:rascunho:${userId}`);
        } catch (e) {
            // sem localStorage: não há rascunho
        }
        // tudo de uma vez: esta página exige login, e a próxima não pode usar o token antigo
        batch(() => {
            dispatch(addToken(''));
            dispatch(addId(''));
            navigate('/home');
        });
        notify.success('Sua conta foi excluída.');
    }

    return (
        <section className="excluir-conta" aria-labelledby="titulo-excluir">
            <h2 id="titulo-excluir">Excluir conta</h2>
            {admin ? (
                <p>A conta da administradora não pode ser excluída. Antes, troque a variável ADMIN_EMAIL no servidor.</p>
            ) : (
                <>
                    <p>
                        Apaga para sempre os seus dados, postagens, fotos, vídeos, comentários e curtidas. Os temas que você
                        criou continuam no mural, sem o seu nome.
                    </p>
                    {!aberto ? (
                        <button type="button" className="btn btn-ghost" onClick={() => setAberto(true)}>
                            Quero excluir a minha conta
                        </button>
                    ) : (
                        <form onSubmit={excluir}>
                            <div className="field">
                                <label htmlFor="senhaExcluir">Digite a sua senha para confirmar</label>
                                <input
                                    id="senhaExcluir"
                                    type="password"
                                    autoComplete="current-password"
                                    value={senha}
                                    onChange={(e) => setSenha(e.target.value)}
                                    required
                                    autoFocus
                                />
                            </div>
                            <div className="form-actions">
                                <button
                                    type="button"
                                    className="btn btn-ghost"
                                    onClick={() => { setAberto(false); setSenha(''); }}
                                    disabled={excluindo}
                                >
                                    Não, manter
                                </button>
                                <button type="submit" className="btn btn-danger" disabled={excluindo || !senha}>
                                    {excluindo ? <span className="loading-dots">Excluindo</span> : 'Excluir para sempre'}
                                </button>
                            </div>
                        </form>
                    )}
                </>
            )}
        </section>
    );
}

export default ExcluirConta;
