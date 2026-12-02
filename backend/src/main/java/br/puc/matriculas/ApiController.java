package br.puc.matriculas;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ApiController {
    private final UsuarioRepo usuarios;
    private final CursoRepo cursos;
    private final DisciplinaRepo disciplinas;
    private final MatriculaRepo matriculas;
    private final MatriculaService service;
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder();

    public ApiController(UsuarioRepo u, CursoRepo c, DisciplinaRepo d, MatriculaRepo m, MatriculaService s) {
        this.usuarios = u; this.cursos = c; this.disciplinas = d; this.matriculas = m; this.service = s;
    }

    public record DisciplinaInfo(String id, String nome, String cursoId, String professorId, String status, long inscritos) {}

    /** Autenticação simples: o front envia o id do usuário logado no header X-User-Id. */
    private Usuario auth(String id, Perfil... permitidos) {
        Usuario u = id == null ? null : usuarios.findById(id).orElse(null);
        if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login.");
        if (permitidos.length > 0 && !List.of(permitidos).contains(u.perfil))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão.");
        return u;
    }

    private Usuario semSenha(Usuario u) {
        Usuario c = new Usuario();
        c.id = u.id; c.nome = u.nome; c.login = u.login; c.perfil = u.perfil;
        return c;
    }

    // ---------- Login ----------
    @PostMapping("/login")
    public Usuario login(@RequestBody Map<String, String> body) {
        Usuario u = usuarios.findByLogin(body.get("login")).orElse(null);
        if (u == null || !enc.matches(body.getOrDefault("senha", ""), u.senha))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos.");
        return semSenha(u);
    }

    // ---------- Secretaria ----------
    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios(@RequestHeader("X-User-Id") String uid) {
        auth(uid, Perfil.SECRETARIA);
        return usuarios.findAll().stream().map(this::semSenha).toList();
    }

    @PostMapping("/usuarios")
    public Usuario criarUsuario(@RequestHeader("X-User-Id") String uid, @RequestBody Usuario u) {
        auth(uid, Perfil.SECRETARIA);
        u.id = null;
        u.senha = enc.encode(u.senha);
        return semSenha(usuarios.save(u));
    }

    @GetMapping("/cursos")
    public List<Curso> listarCursos(@RequestHeader("X-User-Id") String uid) {
        auth(uid);
        return cursos.findAll();
    }

    @PostMapping("/cursos")
    public Curso criarCurso(@RequestHeader("X-User-Id") String uid, @RequestBody Curso c) {
        auth(uid, Perfil.SECRETARIA);
        c.id = null;
        return cursos.save(c);
    }

    @PostMapping("/disciplinas")
    public Disciplina criarDisciplina(@RequestHeader("X-User-Id") String uid, @RequestBody Disciplina d) {
        auth(uid, Perfil.SECRETARIA);
        d.id = null;
        d.status = "PENDENTE";
        return disciplinas.save(d);
    }

    @GetMapping("/periodo")
    public Periodo periodo(@RequestHeader("X-User-Id") String uid) {
        auth(uid);
        return service.periodoAtual();
    }

    @PostMapping("/periodo/abrir")
    public void abrir(@RequestHeader("X-User-Id") String uid, @RequestBody Map<String, String> body) {
        auth(uid, Perfil.SECRETARIA);
        service.abrirPeriodo(body.get("semestre"));
    }

    @PostMapping("/periodo/encerrar")
    public void encerrar(@RequestHeader("X-User-Id") String uid) {
        auth(uid, Perfil.SECRETARIA);
        service.encerrarPeriodo();
    }

    // ---------- Todos ----------
    @GetMapping("/disciplinas")
    public List<DisciplinaInfo> listarDisciplinas(@RequestHeader("X-User-Id") String uid) {
        auth(uid);
        String sem = service.periodoAtual().semestre;
        return disciplinas.findAll().stream()
                .map(d -> new DisciplinaInfo(d.id, d.nome, d.cursoId, d.professorId, d.status,
                        matriculas.countByDisciplinaIdAndSemestre(d.id, sem)))
                .toList();
    }

    // ---------- Aluno ----------
    @GetMapping("/matriculas/minhas")
    public List<Matricula> minhas(@RequestHeader("X-User-Id") String uid) {
        Usuario u = auth(uid, Perfil.ALUNO);
        return matriculas.findByAlunoIdAndSemestre(u.id, service.periodoAtual().semestre);
    }

    @PostMapping("/matriculas")
    public Matricula matricular(@RequestHeader("X-User-Id") String uid, @RequestBody Map<String, Object> body) {
        Usuario u = auth(uid, Perfil.ALUNO);
        return service.matricular(u.id, (String) body.get("disciplinaId"), Boolean.TRUE.equals(body.get("optativa")));
    }

    @DeleteMapping("/matriculas/{id}")
    public void cancelar(@RequestHeader("X-User-Id") String uid, @PathVariable String id) {
        Usuario u = auth(uid, Perfil.ALUNO);
        service.cancelar(u.id, id);
    }

    // ---------- Professor ----------
    @GetMapping("/disciplinas/{id}/alunos")
    public List<Usuario> alunos(@RequestHeader("X-User-Id") String uid, @PathVariable String id) {
        auth(uid, Perfil.PROFESSOR, Perfil.SECRETARIA);
        String sem = service.periodoAtual().semestre;
        return matriculas.findByDisciplinaIdAndSemestre(id, sem).stream()
                .map(m -> usuarios.findById(m.alunoId).orElse(null))
                .filter(a -> a != null)
                .map(this::semSenha)
                .toList();
    }
}
