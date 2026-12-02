package br.puc.matriculas;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplinaRepo extends MongoRepository<Disciplina, String> {}
