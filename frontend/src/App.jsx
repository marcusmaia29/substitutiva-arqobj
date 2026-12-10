import React, { useEffect, useState } from 'react';
import { useAuth0 } from '@auth0/auth0-react';

const API = (import.meta.env.VITE_API_URL || '/api').replace(/\/$/, '');

export default function App() {
  const { isLoading, isAuthenticated, user, error, loginWithRedirect, logout, getAccessTokenSilently } = useAuth0();
  const [itens, setItens] = useState([]);
  const [admin, setAdmin] = useState(false);
  const [nome, setNome] = useState('');
  const [descricao, setDescricao] = useState('');
  const [editando, setEditando] = useState(null);
  const [erro, setErro] = useState('');
  const [ocupado, setOcupado] = useState(false);

  async function chamar(path, method = 'GET', body) {
    const token = await getAccessTokenSilently();
    // A tela usa a role apenas para exibição. A API valida a permissão real.
    const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const claims = JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(part.padEnd(Math.ceil(part.length / 4) * 4, '=')), c => c.charCodeAt(0))));
    setAdmin(Array.isArray(claims['https://social-insper.com/roles']) && claims['https://social-insper.com/roles'].includes('ADMIN'));
    const response = await fetch(API + path, {
      method,
      headers: { Authorization: `Bearer ${token}`, ...(body ? { 'Content-Type': 'application/json' } : {}) },
      body: body ? JSON.stringify(body) : undefined,
      cache: 'no-store',
    });
    if (!response.ok) throw new Error(response.status === 403 ? 'Ação permitida apenas para ADMIN.' : response.status === 401 ? 'Sessão inválida. Saia e entre novamente.' : response.status === 400 ? 'Confira o nome e os limites dos campos.' : `Não foi possível concluir: HTTP ${response.status}.`);
    return response.status === 204 ? null : response.json();
  }

  async function listar() {
    setErro(''); setOcupado(true);
    try { setItens(await chamar('/itens')); }
    catch (failure) { setErro(failure.message); }
    finally { setOcupado(false); }
  }

  async function salvar(event) {
    event.preventDefault(); setErro(''); setOcupado(true);
    try {
      await chamar(editando === null ? '/itens' : `/itens/${editando}`, editando === null ? 'POST' : 'PUT', { nome: nome.trim(), descricao: descricao.trim() });
      setNome(''); setDescricao(''); setEditando(null);
      setItens(await chamar('/itens'));
    } catch (failure) { setErro(failure.message); }
    finally { setOcupado(false); }
  }

  async function excluir(id) {
    if (!window.confirm('Excluir este evento?')) return;
    setErro(''); setOcupado(true);
    try {
      await chamar(`/itens/${id}`, 'DELETE');
      setItens(current => current.filter(evento => evento.id !== id));
      if (editando === id) { setEditando(null); setNome(''); setDescricao(''); }
    } catch (failure) { setErro(failure.message); }
    finally { setOcupado(false); }
  }

  useEffect(() => { if (isAuthenticated) listar(); }, [isAuthenticated]);
  if (isLoading) return <main className="container"><p>Carregando…</p></main>;
  return <main className="container"><header><div><small>ARQUITETURA DE OBJETOS</small><h1>Substitutiva</h1><p>Exemplo mínimo de API para adaptar ao enunciado.</p></div>{isAuthenticated && <button onClick={() => logout({ logoutParams: { returnTo: window.location.origin } })}>Sair</button>}</header>{!isAuthenticated ? <button onClick={() => loginWithRedirect({ authorizationParams: { prompt: 'login' } }).catch(failure => setErro(failure.message))}>Entrar com Auth0</button> : <><p>{user?.email} · {admin ? 'Administrador' : 'Usuário'}</p><section aria-labelledby="lista"><div className="linha"><h2 id="lista">Itens</h2><button disabled={ocupado} onClick={listar}>Atualizar</button></div>{ocupado && <p role="status">Aguarde…</p>}{!itens.length && !ocupado && <p>Nenhum evento cadastrado.</p>}<ul>{itens.map(evento => <li key={evento.id}><div><strong>{evento.nome}</strong><p className="descricao">{evento.descricao}</p></div>{admin && <div className="acoes"><button disabled={ocupado} onClick={() => { setEditando(evento.id); setNome(evento.nome); setDescricao(evento.descricao || ''); }}>Editar</button><button className="perigo" disabled={ocupado} onClick={() => excluir(evento.id)}>Excluir</button></div>}</li>)}</ul></section>{admin ? <section><h2>{editando === null ? 'Novo evento' : 'Editar evento'}</h2><form onSubmit={salvar}><label htmlFor="nome">Nome</label><input id="nome" required maxLength={200} value={nome} onChange={e => setNome(e.target.value)} /><label htmlFor="descricao">Descrição</label><textarea id="descricao" maxLength={2000} rows={4} value={descricao} onChange={e => setDescricao(e.target.value)} /><div className="acoes"><button disabled={ocupado || !nome.trim()} type="submit">Salvar</button>{editando !== null && <button type="button" onClick={() => { setEditando(null); setNome(''); setDescricao(''); }}>Cancelar</button>}</div></form></section> : <p>Usuários consultam. Administradores cadastram, editam e excluem.</p>}</>}{(erro || error) && <p className="erro" role="alert">{erro || error.message}</p>}</main>;
}
