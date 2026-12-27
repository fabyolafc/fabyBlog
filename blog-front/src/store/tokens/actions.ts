export type Action =
    | { type: "ADD_TOKEN" | "ADD_ID"; payload: string }
    | { type: "SET_ADMIN"; payload: boolean }

export const addToken = (token: string): Action => ({
    type: "ADD_TOKEN",
    payload: token
})

export const addId = (id: string): Action => ({
    type: "ADD_ID",
    payload: id
})

/** Só decide quais botões aparecem; quem autoriza é a API */
export const setAdmin = (admin: boolean): Action => ({
    type: "SET_ADMIN",
    payload: admin
})
