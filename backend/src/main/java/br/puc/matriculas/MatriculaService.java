package br.puc.matriculas;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MatriculaService {
    private final MatriculaRepo matriculas;
    private final DisciplinaRepo disciplinas;
    private final PeriodoRepo periodos;

    public MatriculaService(MatriculaRepo m, DisciplinaRepo d, PeriodoRepo p) {
        this.matriculas = m; this.disciplinas = d; this.periodos = p;
    }

    public Periodo periodoAtual() {
        return periodos.findAll().stream().findFirst().orElseGet(() -> {
            Periodo p = new Periodo();
            p.semestre = "2026/2";
            p.aberto = false;
            return periodos.save(p);
        });
    }

    private ResponseStatusException erro(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    public Matricula matricular(String alunoId, String disciplinaId, boolean optativa) {
        Periodo p = periodoAtual();
        if (!p.aberto) throw erro("O período de matrículas está fechado.");

        Disciplina d = disciplinas.findById(disciplinaId).orElseThrow(() -> erro("Disciplina não encontrada."));
        if (d.status.equals("CANCELADA")) throw erro("Disciplina cancelada.");
        if (matriculas.existsByAlunoIdAndDisciplinaIdAndSemestre(alunoId, disciplinaId, p.semestre))
            throw erro("Você já está matriculado nesta disciplina.");
        if (matriculas.countByDisciplinaIdAndSemestre(disciplinaId, p.semestre) >= Disciplina.MAX_ALUNOS)
            throw erro("Disciplina lotada (máximo de " + Disciplina.MAX_ALUNOS + " alunos).");

        int limite = optativa ? 2 : 4;
        if (matriculas.countByAlunoIdAndOptativaAndSemestre(alunoId, optativa, p.semestre) >= limite)
            throw erro("Limite de " + limite + (optativa ? " optativas" : " obrigatórias") + " atingido.");

        Matricula m = new Matricula();
        m.alunoId = alunoId;
        m.disciplinaId = disciplinaId;
        m.optativa = optativa;
        m.semestre = p.semestre;
        m = matriculas.save(m);
        notificarCobranca(alunoId, p.semestre);
        return m;
    }

    public void cancelar(String alunoId, String matriculaId) {
        if (!periodoAtual().aberto) throw erro("O período de matrículas está fechado.");
        Matricula m = matriculas.findById(matriculaId).orElseThrow(() -> erro("Matrícula não encontrada."));
        if (!m.alunoId.equals(alunoId)) throw erro("Esta matrícula não é sua.");
        matriculas.delete(m);
    }

    /** Fecha o período: disciplinas com menos de 3 alunos são canceladas, as demais ficam ativas. */
    public void encerrarPeriodo() {
        Periodo p = periodoAtual();
        p.aberto = false;
        periodos.save(p);
        for (Disciplina d : disciplinas.findAll()) {
            long n = matriculas.countByDisciplinaIdAndSemestre(d.id, p.semestre);
            if (n >= Disciplina.MIN_ALUNOS) {
                d.status = "ATIVA";
            } else {
                d.status = "CANCELADA";
                matriculas.deleteByDisciplinaIdAndSemestre(d.id, p.semestre);
            }
            disciplinas.save(d);
        }
    }

    public void abrirPeriodo(String semestre) {
        Periodo p = periodoAtual();
        p.semestre = semestre;
        p.aberto = true;
        periodos.save(p);
        for (Disciplina d : disciplinas.findAll()) {
            d.status = "PENDENTE";
            disciplinas.save(d);
        }
    }

    /** Stub: aqui o sistema de cobranças seria notificado. */
    private void notificarCobranca(String alunoId, String semestre) {
        System.out.println("[COBRANÇA] Aluno " + alunoId + " matriculado no semestre " + semestre);
    }
}
