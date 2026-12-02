# Sistema de Matrículas — DIAW Lab 03

Sistema de matrículas de uma universidade, com login para **alunos**, **professores** e **secretaria**.

**Stack:** Java 25 · Spring Boot 4.0.x · Maven · React + Vite · MongoDB Atlas

## Como rodar

**Back-end**
```bash
cd backend
export MONGODB_URI="mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas"
mvn spring-boot:run
```
**Front-end**
```bash
cd frontend
npm install
npm run dev   # http://localhost:5173
```
Na primeira execução o banco é populado com dados de teste. Senha de todos: `123`.
Logins: `secretaria`, `prof`, `aluno1`, `aluno2`, `aluno3`.

## Regras de negócio
- Aluno se matricula em até **4 obrigatórias** e **2 optativas**.
- Matrículas e cancelamentos só são possíveis com o **período aberto**.
- Máximo de **60 alunos** por disciplina (ao lotar, as inscrições se encerram).
- Ao **encerrar o período**, disciplina com menos de **3 alunos é cancelada**; as demais ficam **ativas**.
- Ao se matricular, o **sistema de cobranças é notificado** (stub no `MatriculaService`).
- Professor consulta os alunos matriculados em cada disciplina.
- Todos os usuários entram com login e senha (senha com hash BCrypt).

## Modelo de Análise

### Diagrama de Casos de Uso
```mermaid
flowchart LR
    Aluno([Aluno])
    Professor([Professor])
    Secretaria([Secretaria])
    Cobranca([Sistema de Cobranças])

    UC1(Fazer login)
    UC2(Matricular em disciplina)
    UC3(Cancelar matrícula)
    UC4(Consultar alunos da disciplina)
    UC5(Gerenciar cursos, disciplinas e usuários)
    UC6(Abrir período de matrículas)
    UC7(Encerrar período de matrículas)
    UC8(Notificar cobrança)

    Aluno --- UC1
    Professor --- UC1
    Secretaria --- UC1
    Aluno --- UC2
    Aluno --- UC3
    Professor --- UC4
    Secretaria --- UC5
    Secretaria --- UC6
    Secretaria --- UC7
    UC2 -. include .-> UC8
    UC8 --- Cobranca
```

### Histórias de Usuário
| # | Como... | Quero... | Para... |
|---|---------|----------|---------|
| US01 | usuário (aluno, professor ou secretaria) | fazer login com usuário e senha | acessar o sistema com segurança |
| US02 | aluno | me matricular em até 4 disciplinas obrigatórias e 2 optativas | montar meu semestre |
| US03 | aluno | cancelar uma matrícula durante o período de matrículas | desistir de uma disciplina |
| US04 | aluno | ver as disciplinas, seu status e o número de inscritos | escolher onde me matricular |
| US05 | professor | ver os alunos matriculados em cada uma das minhas disciplinas | acompanhar minhas turmas |
| US06 | secretaria | cadastrar cursos, disciplinas, professores e alunos | manter o currículo atualizado |
| US07 | secretaria | abrir o período de matrículas de um semestre | permitir que os alunos se matriculem |
| US08 | secretaria | encerrar o período de matrículas | cancelar disciplinas com menos de 3 alunos e ativar as demais |
| US09 | sistema | notificar o sistema de cobranças a cada matrícula | o aluno ser cobrado pelo semestre |
| US10 | sistema | bloquear matrículas em disciplinas com 60 alunos | respeitar o limite de vagas |

## Projeto Estrutural

### Diagrama de Classes
```mermaid
classDiagram
    class Usuario {
        +String id
        +String nome
        +String login
        +String senha
        +Perfil perfil
    }
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class Curso {
        +String id
        +String nome
        +int creditos
    }
    class Disciplina {
        +String id
        +String nome
        +String status
    }
    class Matricula {
        +String id
        +boolean optativa
        +String semestre
    }
    class Periodo {
        +String id
        +String semestre
        +boolean aberto
    }
    class MatriculaService {
        +matricular(alunoId, disciplinaId, optativa) Matricula
        +cancelar(alunoId, matriculaId) void
        +abrirPeriodo(semestre) void
        +encerrarPeriodo() void
        -notificarCobranca(alunoId, semestre) void
    }

    Usuario --> Perfil
    Curso "1" o-- "*" Disciplina
    Usuario "1" --> "*" Disciplina : professor ministra
    Usuario "1" --> "*" Matricula : aluno
    Disciplina "1" <-- "*" Matricula
    MatriculaService ..> Matricula
    MatriculaService ..> Disciplina
    MatriculaService ..> Periodo
```

### Arquitetura
`React + Vite` → (REST/JSON) → `Spring Boot (ApiController → MatriculaService → Repositories)` → `MongoDB Atlas`

### Endpoints principais
| Método | Rota | Perfil |
|--------|------|--------|
| POST | `/api/login` | todos |
| GET | `/api/disciplinas` | todos |
| POST | `/api/matriculas` · DELETE `/api/matriculas/{id}` · GET `/api/matriculas/minhas` | aluno |
| GET | `/api/disciplinas/{id}/alunos` | professor, secretaria |
| POST | `/api/cursos` · `/api/disciplinas` · `/api/usuarios` | secretaria |
| POST | `/api/periodo/abrir` · `/api/periodo/encerrar` | secretaria |


