import { createStore } from "redux"
import { tokenReducer, TokenState } from "./tokens/tokensReducer"

const CHAVE = 'fabyblog:sessao'

// Recupera a sessão salva para continuar logado(a) ao atualizar a página
function carregarSessao(): TokenState | undefined {
    try {
        const salvo = localStorage.getItem(CHAVE)
        if (!salvo) return undefined
        const dados = JSON.parse(salvo)
        // sessões antigas guardavam a senha no token (Basic): são descartadas
        if (String(dados.tokens).startsWith('Bearer ') && typeof dados.id === 'string') {
            return { tokens: dados.tokens, id: dados.id, admin: dados.admin === true }
        }
        localStorage.removeItem(CHAVE)
    } catch (e) {
        // navegador sem acesso ao localStorage: segue sem sessão salva
    }
    return undefined
}

const store = createStore(tokenReducer, carregarSessao())

store.subscribe(() => {
    try {
        const { tokens, id, admin } = store.getState()
        if (tokens) localStorage.setItem(CHAVE, JSON.stringify({ tokens, id, admin }))
        else localStorage.removeItem(CHAVE)
    } catch (e) {
        // ignora
    }
})

export default store
