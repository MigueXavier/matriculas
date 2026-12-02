import { useState, useEffect } from "react";

const API = "http://localhost:8080/api";

async function api(user, path, method = "GET", body) {
  const r = await fetch(API + path, {
    method,
    headers: { "Content-Type": "application/json", "X-User-Id": user?.id || "" },
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = await r.json().catch(() => null);
  if (!r.ok) throw new Error(data?.message || "Erro inesperado");
  return data;
}

export default function App() {
  const [user, setUser] = useState(null);
  if (!user) return <Login onLogin={setUser} />;
  return (
    <div style={{ maxWidth: 800, margin: "20px auto", fontFamily: "sans-serif" }}>
      <p>
        {user.nome} ({user.perfil}) <button onClick={() => setUser(null)}>Sair</button>
      </p>
      {user.perfil === "ALUNO" && <Aluno user={user} />}
      {user.perfil === "PROFESSOR" && <Professor user={user} />}
      {user.perfil === "SECRETARIA" && <Secretaria user={user} />}
    </div>
  );
}

function Login({ onLogin }) {
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");

  async function entrar(e) {
    e.preventDefault();
    try {
      onLogin(await api(null, "/login", "POST", { login, senha }));
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <form onSubmit={entrar} style={{ maxWidth: 300, margin: "80px auto", fontFamily: "sans-serif" }}>
      <h2>Sistema de Matrículas</h2>
      <input placeholder="Usuário" value={login} onChange={(e) => setLogin(e.target.value)} /><br />
      <input placeholder="Senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} /><br />
      <button>Entrar</button>
      <p style={{ color: "red" }}>{erro}</p>
    </form>
  );
}

function Aluno({ user }) {
  const [periodo, setPeriodo] = useState({});
  const [disciplinas, setDisciplinas] = useState([]);
  const [minhas, setMinhas] = useState([]);
  const [msg, setMsg] = useState("");

  async function carregar() {
    setPeriodo(await api(user, "/periodo"));
    setDisciplinas(await api(user, "/disciplinas"));
    setMinhas(await api(user, "/matriculas/minhas"));
  }
  useEffect(() => { carregar(); }, []);

  async function acao(fn) {
    try { await fn(); setMsg(""); } catch (e) { setMsg(e.message); }
    carregar();
  }

  const matriculadas = minhas.map((m) => m.disciplinaId);
  const nome = (id) => disciplinas.find((d) => d.id === id)?.nome;

  return (
    <div>
      <h2>Matrículas {periodo.semestre} — {periodo.aberto ? "ABERTO" : "FECHADO"}</h2>
      <p style={{ color: "red" }}>{msg}</p>

      <h3>Minhas matrículas</h3>
      <ul>
        {minhas.map((m) => (
          <li key={m.id}>
            {nome(m.disciplinaId)} ({m.optativa ? "optativa" : "obrigatória"}){" "}
            <button onClick={() => acao(() => api(user, "/matriculas/" + m.id, "DELETE"))}>Cancelar</button>
          </li>
        ))}
      </ul>

      <h3>Disciplinas</h3>
      <table border="1" cellPadding="4">
        <thead><tr><th>Nome</th><th>Status</th><th>Inscritos</th><th></th></tr></thead>
        <tbody>
          {disciplinas.map((d) => (
            <tr key={d.id}>
              <td>{d.nome}</td><td>{d.status}</td><td>{d.inscritos}/60</td>
              <td>
                {!matriculadas.includes(d.id) && (
                  <>
                    <button onClick={() => acao(() => api(user, "/matriculas", "POST", { disciplinaId: d.id, optativa: false }))}>Obrigatória</button>{" "}
                    <button onClick={() => acao(() => api(user, "/matriculas", "POST", { disciplinaId: d.id, optativa: true }))}>Optativa</button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Professor({ user }) {
  const [disciplinas, setDisciplinas] = useState([]);
  const [alunos, setAlunos] = useState([]);
  const [sel, setSel] = useState("");

  useEffect(() => {
    api(user, "/disciplinas").then((ds) => setDisciplinas(ds.filter((d) => d.professorId === user.id)));
  }, []);

  async function ver(d) {
    setSel(d.nome);
    setAlunos(await api(user, `/disciplinas/${d.id}/alunos`));
  }

  return (
    <div>
      <h2>Minhas disciplinas</h2>
      <ul>
        {disciplinas.map((d) => (
          <li key={d.id}>{d.nome} ({d.status}, {d.inscritos} inscritos) <button onClick={() => ver(d)}>Ver alunos</button></li>
        ))}
      </ul>
      {sel && <h3>Alunos de {sel}</h3>}
      <ul>{alunos.map((a) => <li key={a.id}>{a.nome}</li>)}</ul>
    </div>
  );
}

function Secretaria({ user }) {
  const [periodo, setPeriodo] = useState({});
  const [semestre, setSemestre] = useState("2026/2");
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [curso, setCurso] = useState({ nome: "", creditos: 0 });
  const [disc, setDisc] = useState({ nome: "", cursoId: "", professorId: "" });
  const [usu, setUsu] = useState({ nome: "", login: "", senha: "", perfil: "ALUNO" });
  const [msg, setMsg] = useState("");

  async function carregar() {
    setPeriodo(await api(user, "/periodo"));
    setCursos(await api(user, "/cursos"));
    setDisciplinas(await api(user, "/disciplinas"));
    setUsuarios(await api(user, "/usuarios"));
  }
  useEffect(() => { carregar(); }, []);

  async function acao(fn) {
    try { await fn(); setMsg(""); } catch (e) { setMsg(e.message); }
    carregar();
  }

  return (
    <div>
      <p style={{ color: "red" }}>{msg}</p>

      <h2>Período: {periodo.semestre} — {periodo.aberto ? "ABERTO" : "FECHADO"}</h2>
      <input value={semestre} onChange={(e) => setSemestre(e.target.value)} />{" "}
      <button onClick={() => acao(() => api(user, "/periodo/abrir", "POST", { semestre }))}>Abrir período</button>{" "}
      <button onClick={() => acao(() => api(user, "/periodo/encerrar", "POST"))}>Encerrar período</button>

      <h3>Disciplinas</h3>
      <ul>{disciplinas.map((d) => <li key={d.id}>{d.nome} — {d.status} — {d.inscritos} inscritos</li>)}</ul>
      <input placeholder="Nome" value={disc.nome} onChange={(e) => setDisc({ ...disc, nome: e.target.value })} />{" "}
      <select value={disc.cursoId} onChange={(e) => setDisc({ ...disc, cursoId: e.target.value })}>
        <option value="">Curso</option>
        {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
      </select>{" "}
      <select value={disc.professorId} onChange={(e) => setDisc({ ...disc, professorId: e.target.value })}>
        <option value="">Professor</option>
        {usuarios.filter((u) => u.perfil === "PROFESSOR").map((u) => <option key={u.id} value={u.id}>{u.nome}</option>)}
      </select>{" "}
      <button onClick={() => acao(() => api(user, "/disciplinas", "POST", disc))}>Criar disciplina</button>

      <h3>Cursos</h3>
      <ul>{cursos.map((c) => <li key={c.id}>{c.nome} ({c.creditos} créditos)</li>)}</ul>
      <input placeholder="Nome" value={curso.nome} onChange={(e) => setCurso({ ...curso, nome: e.target.value })} />{" "}
      <input placeholder="Créditos" type="number" value={curso.creditos} onChange={(e) => setCurso({ ...curso, creditos: +e.target.value })} />{" "}
      <button onClick={() => acao(() => api(user, "/cursos", "POST", curso))}>Criar curso</button>

      <h3>Usuários</h3>
      <ul>{usuarios.map((u) => <li key={u.id}>{u.nome} ({u.login}, {u.perfil})</li>)}</ul>
      <input placeholder="Nome" value={usu.nome} onChange={(e) => setUsu({ ...usu, nome: e.target.value })} />{" "}
      <input placeholder="Login" value={usu.login} onChange={(e) => setUsu({ ...usu, login: e.target.value })} />{" "}
      <input placeholder="Senha" type="password" value={usu.senha} onChange={(e) => setUsu({ ...usu, senha: e.target.value })} />{" "}
      <select value={usu.perfil} onChange={(e) => setUsu({ ...usu, perfil: e.target.value })}>
        <option>ALUNO</option><option>PROFESSOR</option><option>SECRETARIA</option>
      </select>{" "}
      <button onClick={() => acao(() => api(user, "/usuarios", "POST", usu))}>Criar usuário</button>
    </div>
  );
}
