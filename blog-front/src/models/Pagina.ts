/** Uma página de resultados da API */
interface Pagina<T> {
    itens: T[];
    pagina: number;
    total: number;
    ultima: boolean;
}

export default Pagina;
