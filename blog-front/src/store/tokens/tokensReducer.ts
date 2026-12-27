import { Action } from './actions';

export interface TokenState {
    tokens: string,
    id: string,
    admin: boolean
}

const initialState = {
    tokens: '',
    id: '',
    admin: false
}

export const tokenReducer = (state: TokenState = initialState, action: Action) => {
    switch (action.type) {
        case "ADD_TOKEN": {
            // sair da conta também encerra a moderação
            return { ...state, tokens: action.payload, admin: action.payload !== '' && state.admin }
        }
        case "ADD_ID": {
            return { ...state, id: action.payload }
        }

        case "SET_ADMIN": {
            return { ...state, admin: action.payload }
        }

        default: return state
    }
}