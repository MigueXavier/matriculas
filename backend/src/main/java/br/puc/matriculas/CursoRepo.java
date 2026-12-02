package br.puc.matriculas;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepo extends MongoRepository<Curso, String> {}
