package br.puc.matriculas;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoRepo extends MongoRepository<Periodo, String> {}
