package br.puc.matriculas;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("periodos")
public class Periodo {
    @Id public String id;
    public String semestre;
    public boolean aberto;
}
