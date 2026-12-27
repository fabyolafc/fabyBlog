interface Tema{
    id: number;
    descricao: string;
    /** quem criou; vazio nos temas antigos */
    autorId?: number | null;
}

export default Tema;