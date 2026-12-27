interface UserLogin {
    id: number;
    nome: string;
    usuario: string;
    foto: string;
    senha: string;
    token: string;
    admin?: boolean;
}

export default UserLogin;