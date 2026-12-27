import React, { ChangeEvent, FormEvent, useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Tema from '../../../models/Tema';
import Postagem from '../../../models/Postagem';
import Midia from '../../../models/Midia';
import { busca, buscaId, enviarMidia, post, put } from '../../../services/Service';
import { useAuth } from '../../../hooks/useAuth';
import { notify } from '../../../utils/notify';
import { urlMidia } from '../../../utils/midia';
import MidiaPicker, { MidiaItem } from '../../ui/MidiaPicker';
import EditorTexto from './EditorTexto';
import './CadastroPost.css';

function lerRascunho(chave: string): Partial<Postagem> | null {
    try {
        const salvo = localStorage.getItem(chave);
        if (!salvo) return null;
        const { titulo = '', texto = '', tema = null } = JSON.parse(salvo);
        return titulo || texto ? { titulo, texto, tema } : null;
    } catch (e) {
        return null;
    }
}

const MIN_TITULO = 5;
const MIN_TEXTO = 10;
const MAX_TITULO = 100;
const MAX_TEXTO = 20000;

function Contador({ valor, minimo }: { valor: string; minimo: number }) {
    const n = valor.trim().length;
    const ok = n >= minimo;
    return (
        <span className={`hint contador ${ok ? 'ok' : ''}`}>
            {n} caracteres {ok ? '✓' : `· mínimo ${minimo}`}
        </span>
    );
}

interface CadastroPostProps {
    /** quando usado dentro do modal: fecha o modal ao terminar */
    onDone?: () => void;
}

function CadastroPost({ onDone }: CadastroPostProps) {
    const navigate = useNavigate();
    const { id } = useParams<{ id: string }>();
    const { token, userId, header } = useAuth(!onDone);
    const [temas, setTemas] = useState<Tema[]>([]);
    const [salvando, setSalvando] = useState(false);
    const [midias, setMidias] = useState<MidiaItem[]>([]);
    const [progresso, setProgresso] = useState('');
    // ao editar: não deixa salvar antes de carregar, para não apagar as mídias existentes
    const [carregada, setCarregada] = useState(false);
    const editando = id !== undefined && !onDone;

    const chaveRascunho = `fabyblog:rascunho:${userId}`;
    const [postagem, setPostagem] = useState<Postagem>(() => {
        const base: Postagem = { id: 0, titulo: '', texto: '', data: '', tema: null, usuario: null };
        return editando ? base : { ...base, ...lerRascunho(chaveRascunho) };
    });
    const [temRascunho, setTemRascunho] = useState(() => !editando && lerRascunho(chaveRascunho) !== null);

    // libera as prévias da memória ao sair da tela
    const previas = useRef<string[]>([]);
    useEffect(() => {
        const urls = previas.current;
        return () => urls.forEach((url) => URL.revokeObjectURL(url));
    }, []);

    function adicionarMidias(novas: MidiaItem[]) {
        previas.current.push(...novas.map((m) => m.url));
        setMidias((atuais) => [...atuais, ...novas]);
    }

    function removerMidia(item: MidiaItem) {
        setMidias((atuais) => atuais.filter((m) => m.chave !== item.chave));
    }

    function mudarLegenda(item: MidiaItem, legenda: string) {
        setMidias((atuais) => atuais.map((m) => (m.chave === item.chave ? { ...m, legenda } : m)));
    }

    /** Envia os arquivos novos e devolve todas as mídias, na ordem da tela */
    async function enviarMidias(): Promise<Midia[]> {
        const prontas: Midia[] = [];
        const total = midias.filter((m) => !m.id).length;
        let atual = 0;
        for (const item of midias) {
            if (item.id) {
                prontas.push({ id: item.id, tipo: item.tipo, legenda: item.legenda });
                continue;
            }
            atual++;
            const rotulo = `Enviando ${atual} de ${total}`;
            setProgresso(rotulo);
            const salva = await enviarMidia(item.arquivo as Blob, header, (f) =>
                setProgresso(`${rotulo} (${Math.round(f * 100)}%)`)
            );
            prontas.push({ ...salva, legenda: item.legenda });
            // se algo falhar depois, uma nova tentativa não reenvia este arquivo
            setMidias((atuais) => atuais.map((m) => (m.chave === item.chave ? { ...m, id: salva.id, tipo: salva.tipo } : m)));
        }
        setProgresso('');
        return prontas;
    }

    // rascunho automático (apenas para postagens novas)
    useEffect(() => {
        if (editando) return;
        const { titulo, texto, tema } = postagem;
        try {
            if (titulo || texto) {
                localStorage.setItem(chaveRascunho, JSON.stringify({ titulo, texto, tema }));
                setTemRascunho(true);
            } else {
                localStorage.removeItem(chaveRascunho);
                setTemRascunho(false);
            }
        } catch (e) {
            // sem localStorage: segue sem rascunho
        }
    }, [postagem, editando, chaveRascunho]);

    function descartarRascunho() {
        setPostagem({ ...postagem, titulo: '', texto: '', tema: null });
    }

    useEffect(() => {
        if (token === '') return;
        busca('/temas', (lista: Tema[]) => {
            setTemas(lista);
            // tema do rascunho pode ter sido apagado
            setPostagem((atual) =>
                atual.tema && !lista.some((t) => t.id === atual.tema?.id) ? { ...atual, tema: null } : atual
            );
        }, header).catch(() => setTemas([]));
        if (editando) {
            buscaId(`/postagens/${id}`, (dados: Postagem) => {
                setPostagem(dados);
                setMidias((dados.midias || []).map((m) => ({ ...m, chave: m.id, url: urlMidia(m) })));
                setCarregada(true);
            }, header).catch(() =>
                notify.error('Não foi possível carregar a postagem.')
            );
        }
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [id, token]);

    function updated(e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) {
        setPostagem({ ...postagem, [e.target.name]: e.target.value });
    }

    function selecionarTema(e: ChangeEvent<HTMLSelectElement>) {
        const tema = temas.find((t) => t.id === Number(e.target.value)) || null;
        setPostagem({ ...postagem, tema });
    }

    async function onSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();

        if (postagem.titulo.trim().length < MIN_TITULO) {
            notify.warn(`O título precisa ter pelo menos ${MIN_TITULO} caracteres.`);
            return;
        }
        if (postagem.texto.trim().length < MIN_TEXTO) {
            notify.warn(`O texto precisa ter pelo menos ${MIN_TEXTO} caracteres.`);
            return;
        }
        if (!postagem.tema) {
            notify.warn('Escolha um tema para a postagem.');
            return;
        }

        setSalvando(true);
        try {
            const dados: Postagem = {
                ...postagem,
                usuario: { id: +userId, nome: '', usuario: '', senha: '', foto: '' },
                midias: await enviarMidias(),
            };
            if (editando) {
                await put('/postagens', dados, setPostagem, header);
                notify.success('Postagem atualizada!');
            } else {
                await post('/postagens', dados, () => undefined, header);
                try {
                    localStorage.removeItem(chaveRascunho);
                } catch (e) {
                    // ignora
                }
                notify.success('Nova página escrita com sucesso!');
            }
            if (onDone) onDone();
            navigate('/posts');
        } catch (error) {
            const status = (error as any)?.response?.status;
            if (status === 413) notify.error('Um dos arquivos é grande demais.');
            else if (status === 415) notify.error('Um dos arquivos não é uma foto ou vídeo aceito.');
            else if (status === 507) notify.error('Você atingiu o limite de 100 MB em fotos e vídeos. Apague alguma postagem antiga.');
            else notify.error('Não foi possível salvar a postagem.');
        } finally {
            setProgresso('');
            setSalvando(false);
        }
    }

    const formulario = (
        <form onSubmit={onSubmit} className="post-form">
            <span className="eyebrow">{editando ? 'reescrevendo uma página' : 'página em branco'}</span>
            <h2 className="post-form-title">{editando ? 'Editar postagem' : 'Nova postagem'}</h2>

            {temRascunho && (
                <div className="rascunho">
                    <span>📝 Rascunho do texto salvo automaticamente neste navegador.</span>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={descartarRascunho}>
                        Descartar
                    </button>
                </div>
            )}

            <div className="field">
                <label htmlFor="titulo">Título</label>
                <input id="titulo" name="titulo" maxLength={MAX_TITULO} placeholder="Dê um nome à sua ideia" value={postagem.titulo} onChange={updated} />
                <Contador valor={postagem.titulo} minimo={MIN_TITULO} />
            </div>

            <div className="field">
                <label htmlFor="texto">Texto</label>
                <EditorTexto
                    valor={postagem.texto}
                    onChange={(texto) => setPostagem((atual) => ({ ...atual, texto }))}
                    maximo={MAX_TEXTO}
                />
                <Contador valor={postagem.texto} minimo={MIN_TEXTO} />
            </div>

            <MidiaPicker itens={midias} onAdicionar={adicionarMidias} onRemover={removerMidia} onLegenda={mudarLegenda} desabilitado={salvando} />

            <div className="field">
                <label htmlFor="tema">Tema</label>
                <select id="tema" value={postagem.tema?.id ?? ''} onChange={selecionarTema}>
                    <option value="" disabled>
                        {temas.length ? 'Escolha um tema' : 'Nenhum tema cadastrado'}
                    </option>
                    {temas.map((t) => (
                        <option key={t.id} value={t.id}>
                            {t.descricao}
                        </option>
                    ))}
                </select>
                {temas.length === 0 && (
                    <span className="hint">
                        Crie um tema primeiro em <Link to="/formularioTema" onClick={onDone}>Novo tema</Link>.
                    </span>
                )}
            </div>

            <div className="form-actions">
                {onDone ? (
                    <button type="button" className="btn btn-ghost" onClick={onDone}>Cancelar</button>
                ) : (
                    <Link to="/posts" className="btn btn-ghost">Cancelar</Link>
                )}
                <button type="submit" className="btn btn-primary" disabled={salvando || (editando && !carregada)}>
                    {salvando ? <span className="loading-dots">{progresso || 'Salvando'}</span> : editando ? 'Salvar alterações' : 'Publicar'}
                </button>
            </div>
        </form>
    );

    if (onDone) return formulario;

    return (
        <section className="page">
            <div className="container form-page">
                <div className="notebook spiral">
                    <span className="tape" aria-hidden="true" />
                    {formulario}
                </div>
            </div>
        </section>
    );
}

export default CadastroPost;
