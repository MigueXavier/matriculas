package br.puc.matriculas;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepo extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdAndSemestre(String alunoId, String semestre);
    List<Matricula> findByDisciplinaIdAndSemestre(String disciplinaId, String semestre);
    long countByDisciplinaIdAndSemestre(String disciplinaId, String semestre);
    long countByAlunoIdAndOptativaAndSemestre(String alunoId, boolean optativa, String semestre);
    boolean existsByAlunoIdAndDisciplinaIdAndSemestre(String alunoId, String disciplinaId, String semestre);
    void deleteByDisciplinaIdAndSemestre(String disciplinaId, String semestre);
}
