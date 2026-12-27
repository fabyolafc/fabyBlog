import React, { ChangeEvent, FormEvent, useEffect, useState } from 'react';
import { useDispatch } from 'react-redux';
import { addToken } from '../../store/tokens/actions';
import { buscaId, put } from '../../services/Service';
import { useAuth } from '../../hooks/useAuth';
import { notify } from '../../utils/notify';
import FotoPicker from '../../components/ui/FotoPicker';
import User from '../../models/User';

interface AtualizaUsuarioProps {
    onSaved?: (user: User) => void;
    onCancel?: () => void;
}

function AtualizaUsuario({ onSaved, onCancel }: AtualizaUsuarioProps) {
    const dispatch = useDispatch();
    const { token, userId, header } = useAuth(false);
    const [senhaAtual, setSenhaAtual] = useState('');
    const [confirmarSenha, setConfirmarSenha] = useState('');
    const [salvando, setSalvando] = useState(false);
    const [user, setUser] = useState<User>({ id: 0, nome: '', usuario: '', senha: '', foto: '' });

    useEffect(() => {
        if (!userId || token === '') return;
        buscaId('/usuarios/eu', (dados: User) => setUser({ ...dados, senha: '' }), header).catch(() =>
            notify.error('Não foi possível carregar seus dados.')
        );
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [userId, token]);

    function updatedModel(e: ChangeEvent<HTMLInputElement>) {
        setUser({ ...user, [e.target.name]: e.target.value });
    }

    async function onSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        const trocaSenha = user.senha !== '';
        if (trocaSenha && user.senha.length < 8) {
            notify.warn('A senha precisa ter no mínimo 8 caracteres.');
            return;
        }
        if (confirmarSenha !== user.senha) {
            notify.warn('As senhas devem ser iguais.');
            return;
        }

        if (trocaSenha && !senhaAtual) {
            notify.warn('Para trocar a senha, digite também a atual.');
            return;
        }

        setSalvando(true);
        try {
            const dados = {
                id: user.id,
                nome: user.nome,
                usuario: user.usuario,
                foto: user.foto,
                senha: trocaSenha ? user.senha : null,
                senhaAtual: trocaSenha ? senhaAtual : null,
            };
            let salvo: User = user;
            await put('/usuarios/atualizar', dados, (r: User & { token: string }) => {
                const { token: novoToken, ...pessoa } = r;
                salvo = pessoa;
                // se a senha mudou, o token anterior deixou de valer
                dispatch(addToken(novoToken));
            }, header);
            notify.success('Perfil atualizado!');
            setConfirmarSenha('');
            setSenhaAtual('');
            setUser({ ...salvo, senha: '' });
            if (onSaved) onSaved(salvo);
        } catch (error) {
            const status = (error as any)?.response?.status;
            if (status === 409) notify.error('A senha atual está incorreta.');
            else if (status === 429) notify.error('Muitas tentativas. Espere 15 minutos.');
            else notify.error('Não foi possível atualizar o perfil.');
        } finally {
            setSalvando(false);
        }
    }

    return (
        <form onSubmit={onSubmit}>
            <span className="eyebrow">atualizando a ficha</span>
            <h2 className="post-form-title">Editar perfil</h2>

            <div className="field">
                <label htmlFor="nome">Nome</label>
                <input id="nome" name="nome" value={user.nome} onChange={updatedModel} required />
            </div>
            <div className="field">
                <label htmlFor="email">E-mail</label>
                <input id="email" value={user.usuario} disabled />
                <span className="hint">O e-mail não pode ser alterado.</span>
            </div>
            <FotoPicker foto={user.foto || ''} onChange={(foto) => setUser((atual) => ({ ...atual, foto }))} />
            <div className="field">
                <label htmlFor="senhaAtual">Senha atual</label>
                <input id="senhaAtual" type="password" autoComplete="current-password" value={senhaAtual} onChange={(e) => setSenhaAtual(e.target.value)} />
                <span className="hint">Só para trocar a senha. Para mudar nome ou foto, deixe os três campos em branco.</span>
            </div>
            <div className="field-row">
                <div className="field">
                    <label htmlFor="senha">Nova senha</label>
                    <input id="senha" name="senha" type="password" placeholder="mín. 8 caracteres" autoComplete="new-password" value={user.senha} onChange={updatedModel} />
                </div>
                <div className="field">
                    <label htmlFor="confirmarSenha">Confirmar senha</label>
                    <input id="confirmarSenha" type="password" autoComplete="new-password" value={confirmarSenha} onChange={(e) => setConfirmarSenha(e.target.value)} />
                </div>
            </div>

            <div className="form-actions">
                {onCancel && (
                    <button type="button" className="btn btn-ghost" onClick={onCancel}>Cancelar</button>
                )}
                <button type="submit" className="btn btn-primary" disabled={salvando}>
                    {salvando ? <span className="loading-dots">Salvando</span> : 'Salvar alterações'}
                </button>
            </div>
        </form>
    );
}

export default AtualizaUsuario;
