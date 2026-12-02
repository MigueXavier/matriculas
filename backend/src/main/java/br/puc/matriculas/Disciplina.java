package br.puc.matriculas;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("disciplinas")
public class Disciplina {
    public static final int MAX_ALUNOS = 60;
    public static final int MIN_ALUNOS = 3;

    @Id public String id;
    public String nome;
    public String cursoId;
    public String professorId;
    public String status = "PENDENTE"; // PENDENTE | ATIVA | CANCELADA
}
