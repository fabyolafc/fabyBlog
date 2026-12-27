import axios from 'axios';
import store from '../store/store';
import { addId, addToken } from '../store/tokens/actions';
import Midia from '../models/Midia';
import Pagina from '../models/Pagina';
import Postagem from '../models/Postagem';
import { marcarSessaoExpirada } from '../utils/notify';

export const api = axios.create({
    baseURL: process.env.REACT_APP_API_URL || 'https://fabyblogg.onrender.com'
})

// Se o token expirar ou for recusado (401 numa requisição autenticada), encerra a sessão
api.interceptors.response.use(
    (resposta) => resposta,
    (erro) => {
        const status = erro?.response?.status;
        const autenticada = Boolean(erro?.config?.headers?.Authorization);
        if (autenticada && status === 401 && store.getState().tokens !== '') {
            marcarSessaoExpirada();
            store.dispatch(addToken(''));
            store.dispatch(addId(''));
        }
        return Promise.reject(erro);
    }
)

export const cadastroUsuario = async (url: any, dados: any, setDado: any) => {
    const resposta = await api.post(url, dados)
    setDado(resposta.data)
}

export const login = async (url: any, dados: any, setDado: any) => {
    const resposta = await api.post(url, dados)
    setDado(resposta.data)
}

export const solicitarCodigoSenha = async (usuario: string) => {
    await api.post('/usuarios/esqueci-senha', { usuario })
}

export const redefinirSenha = async (usuario: string, codigo: string, senha: string) => {
    await api.post('/usuarios/redefinir-senha', { usuario, codigo, senha })
}

export const busca = async (url: any, setDado: any, header: any) => {
    const resposta = await api.get(url, header)
    setDado(resposta.data)
}

export const buscaPostagens = async (
    filtros: { pagina?: number; tema?: number; autor?: string; busca?: string },
    header: any
): Promise<Pagina<Postagem>> => {
    const resposta = await api.get('/postagens', { ...header, params: filtros })
    return resposta.data
}

export const curtir = async (postId: number, curtiu: boolean, header: any) => {
    const url = `/postagens/${postId}/curtida`
    if (curtiu) await api.put(url, null, header)
    else await api.delete(url, header)
}

export const buscaId = async (url: any, setDado: any, header: any) => {
    const resposta = await api.get(url, header)
    setDado(resposta.data)
}

export const post = async (url: any, dados: any, setDado: any, header: any) => {
    const resposta = await api.post(url, dados, header)
    setDado(resposta.data)
}

/** Envia uma foto ou vídeo; onProgresso recebe de 0 a 1 */
export const enviarMidia = async (arquivo: Blob, header: any, onProgresso: (fracao: number) => void): Promise<Midia> => {
    const form = new FormData()
    form.append('arquivo', arquivo, 'arquivo')
    const resposta = await api.post('/midias', form, {
        ...header,
        onUploadProgress: (e: ProgressEvent) => e.total && onProgresso(e.loaded / e.total),
    })
    return resposta.data
}

export const put = async (url: any, dados: any, setDado: any, header: any) => {
    const resposta = await api.put(url, dados, header)
    setDado(resposta.data)
}

export const deleteId = async (url: any, header: any) => {
    await api.delete(url, header)
}