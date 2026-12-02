package br.puc.matriculas;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    /** Dados iniciais (só roda com o banco vazio). Senha de todos: 123 */
    @Bean
    CommandLineRunner seed(UsuarioRepo usuarios, CursoRepo cursos, DisciplinaRepo disciplinas, MatriculaService service) {
        return args -> {
            service.periodoAtual();
            if (usuarios.count() > 0) return;
            var enc = new BCryptPasswordEncoder();

            usuarios.save(novo("Secretaria", "secretaria", Perfil.SECRETARIA, enc));
            Usuario prof = usuarios.save(novo("Professor Silva", "prof", Perfil.PROFESSOR, enc));
            usuarios.save(novo("Aluno Um", "aluno1", Perfil.ALUNO, enc));
            usuarios.save(novo("Aluno Dois", "aluno2", Perfil.ALUNO, enc));
            usuarios.save(novo("Aluno Três", "aluno3", Perfil.ALUNO, enc));

            Curso c = new Curso();
            c.nome = "Engenharia de Software";
            c.creditos = 240;
            c = cursos.save(c);

            for (String nome : new String[]{"DIAW", "Engenharia de Software", "Computabilidade",
                    "Matemática Discreta", "Banco de Dados", "Redes", "Inglês"}) {
                Disciplina d = new Disciplina();
                d.nome = nome;
                d.cursoId = c.id;
                d.professorId = prof.id;
                disciplinas.save(d);
            }
        };
    }

    private Usuario novo(String nome, String login, Perfil perfil, BCryptPasswordEncoder enc) {
        Usuario u = new Usuario();
        u.nome = nome;
        u.login = login;
        u.perfil = perfil;
        u.senha = enc.encode("123");
        return u;
    }
}
