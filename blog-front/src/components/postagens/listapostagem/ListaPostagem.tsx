import React, { ReactNode, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AddIcon from '@mui/icons-material/Add';
import SearchIcon from '@mui/icons-material/Search';
import Pagina from '../../../models/Pagina';
import Postagem from '../../../models/Postagem';
import Tema from '../../../models/Tema';
import { busca, buscaPostagens } from '../../../services/Service';
import { useAuth } from '../../../hooks/useAuth';
import { notify } from '../../../utils/notify';
import PostCard from '../postCard/PostCard';
import '../postCard/PostCard.css';

interface ListaPostagemProps {
  /** quando true, mostra só a grade (usado dentro de outras páginas) */
  embedded?: boolean;
  /** mostra só as postagens desta pessoa, sem busca nem filtros */
  autorId?: string;
  /** o que mostrar quando a pessoa ainda não escreveu nada */
  vazio?: ReactNode;
}

function ListaPostagem({ embedded = false, autorId, vazio }: ListaPostagemProps) {
  const { token, header } = useAuth(false);
  const [resultado, setResultado] = useState<Pagina<Postagem> | null>(null);
  const [estado, setEstado] = useState<'carregando' | 'ok' | 'erro'>('carregando');
  const [carregandoMais, setCarregandoMais] = useState(false);
  const [temas, setTemas] = useState<Tema[]>([]);
  const [tema, setTema] = useState<number | undefined>();
  const [digitado, setDigitado] = useState('');
  const [termo, setTermo] = useState('');

  // espera a pessoa parar de digitar antes de buscar
  useEffect(() => {
    const espera = setTimeout(() => setTermo(digitado.trim()), 400);
    return () => clearTimeout(espera);
  }, [digitado]);

  useEffect(() => {
    if (autorId) return;
    busca('/temas?comPostagens=true', setTemas, {}).catch(() => setTemas([]));
  }, [autorId]);

  useEffect(() => {
    let atual = true; // ignora respostas de filtros antigos
    setEstado('carregando');
    buscaPostagens({ tema, autor: autorId, busca: termo || undefined }, header)
      .then((dados) => {
        if (!atual) return;
        setResultado(dados);
        setEstado('ok');
      })
      .catch(() => atual && setEstado('erro'));
    return () => {
      atual = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [token, tema, termo, autorId]);

  async function carregarMais() {
    if (!resultado) return;
    const base = resultado;
    setCarregandoMais(true);
    try {
      const proxima = await buscaPostagens(
        { tema, autor: autorId, busca: termo || undefined, pagina: base.pagina + 1 },
        header
      );
      setResultado((atual) => {
        if (atual !== base) return atual; // o filtro mudou enquanto carregava
        const vistos = new Set(base.itens.map((p) => p.id));
        return { ...proxima, itens: [...base.itens, ...proxima.itens.filter((p) => !vistos.has(p.id))] };
      });
    } catch (e) {
      notify.error('Não foi possível carregar mais postagens.');
    } finally {
      setCarregandoMais(false);
    }
  }

  const posts = resultado?.itens || [];
  const filtrando = tema !== undefined || termo !== '';

  function grade() {
    if (estado === 'carregando') {
      return (
        <div className="empty">
          <span className="hand loading-dots">Folheando o caderno</span>
          {!resultado && <p>O servidor pode levar até 1 minuto para acordar ☕</p>}
        </div>
      );
    }
    if (estado === 'erro') {
      return (
        <div className="empty">
          <span className="hand">Não foi possível abrir o caderno…</span>
          <p>Atualize a página para tentar de novo.</p>
        </div>
      );
    }
    if (posts.length === 0 && filtrando) {
      return (
        <div className="empty">
          <span className="hand">Nenhuma página encontrada…</span>
          <p>Tente outra palavra ou outro tema.</p>
          <button className="btn btn-outline" onClick={() => { setDigitado(''); setTermo(''); setTema(undefined); }}>
            Limpar filtros
          </button>
        </div>
      );
    }
    if (posts.length === 0) {
      return vazio ? <>{vazio}</> : (
        <div className="empty">
          <span className="hand">Nenhuma página escrita ainda…</span>
          <p>Que tal começar a primeira?</p>
          <Link to="/formularioPostagem" className="btn btn-primary">
            <AddIcon /> Escrever postagem
          </Link>
        </div>
      );
    }
    return (
      <>
        <div className="post-grid">
          {posts.map((post, i) => (
            <PostCard key={post.id} post={post} index={i} />
          ))}
        </div>
        {resultado && !resultado.ultima && (
          <div className="carregar-mais">
            <button className="btn btn-outline" onClick={carregarMais} disabled={carregandoMais}>
              {carregandoMais ? <span className="loading-dots">Virando a página</span> : 'Carregar mais'}
            </button>
            <span>{posts.length} de {resultado.total}</span>
          </div>
        )}
      </>
    );
  }

  const conteudo = (
    <>
      {!autorId && temas.length > 0 && (
        <>
          <div className="search">
            <SearchIcon />
            <input
              type="search"
              placeholder="Buscar por título ou texto..."
              aria-label="Buscar postagens"
              value={digitado}
              onChange={(e) => setDigitado(e.target.value)}
            />
          </div>
          <div className="chips" role="group" aria-label="Filtrar por tema">
            <button className={`chip ${tema === undefined ? 'active' : ''}`} onClick={() => setTema(undefined)}>
              Todos
            </button>
            {temas.map((t) => (
              <button key={t.id} className={`chip ${tema === t.id ? 'active' : ''}`} onClick={() => setTema(t.id)}>
                #{t.descricao}
              </button>
            ))}
          </div>
        </>
      )}
      {grade()}
    </>
  );

  if (embedded) return conteudo;

  return (
    <section className="page">
      <div className="container">
        <div className="page-header">
          <div>
            <span className="eyebrow">todas as páginas</span>
            <h1>Postagens</h1>
          </div>
          {token !== '' && (
            <Link to="/formularioPostagem" className="btn btn-primary">
              <AddIcon /> Nova postagem
            </Link>
          )}
        </div>
        {conteudo}
      </div>
    </section>
  );
}

export default ListaPostagem;
