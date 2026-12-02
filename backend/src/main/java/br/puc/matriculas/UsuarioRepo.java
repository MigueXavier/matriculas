package br.puc.matriculas;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsuarioRepo extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByLogin(String login);
}
