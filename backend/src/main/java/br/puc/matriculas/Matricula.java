package br.puc.matriculas;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("matriculas")
public class Matricula {
    @Id public String id;
    public String alunoId;
    public String disciplinaId;
    public boolean optativa;
    public String semestre;
}
