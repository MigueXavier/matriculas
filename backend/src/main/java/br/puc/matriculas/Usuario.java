package br.puc.matriculas;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
public class Usuario {
    @Id public String id;
    public String nome;
    public String login;
    public String senha; // hash BCrypt
    public Perfil perfil;
}
