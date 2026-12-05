# Cidade em Rede

**Sua cidade melhor, começa com a sua participação.**

O Cidade em Rede é uma plataforma web desenvolvida para aproximar cidadãos e administração pública por meio do registro, acompanhamento e gestão de ocorrências urbanas.

A aplicação permite que cidadãos registrem problemas encontrados nos seus bairros, informando a categoria, descrição e localização geográfica. Funcionários podem acompanhar as solicitações e atualizar seus respectivos status, mantendo um histórico das alterações.

## Objetivo do projeto

Desenvolver uma solução digital que facilite a comunicação entre a população e os responsáveis pela manutenção urbana, contribuindo para uma cidade mais organizada, acessível e bem cuidada.

## Funcionalidades

### Cidadão
- Cadastro e autenticação de usuários.
- Registro de ocorrências urbanas.
- Seleção da categoria do problema.
- Descrição detalhada da ocorrência.
- Registro de latitude e longitude.
- Captura da localização atual pelo navegador.
- Consulta e acompanhamento das ocorrências.
- Visualização do status e histórico das solicitações.

### Funcionário
- Acesso a painel administrativo restrito.
- Visualização das ocorrências registradas.
- Consulta e filtragem de ocorrências.
- Atualização do status das solicitações.
- Acompanhamento do histórico de alterações.

### Segurança e integridade
- Autenticação e autorização com Spring Security.
- Controle de acesso por perfil: `CIDADAO` e `FUNCIONARIO`.
- Criptografia de senhas com BCrypt.
- Proteção CSRF nas páginas web.
- Validação dos dados recebidos.
- Proteção contra exclusão física de ocorrências que possuem histórico.

## Modelagem do Sistema

### Diagrama de Casos de Uso
O diagrama abaixo ilustra as interações entre os atores (**Cidadão** e **Funcionário**) e as principais funcionalidades da plataforma:

![Diagrama de Casos de Uso](docs/uml/diagrama-caso-de-uso.svg)

## Tecnologias utilizadas

### Backend
- Java 21
- Spring Boot 4.1.2
- Spring Security
- Spring MVC
- Spring Data JPA
- Hibernate
- Jakarta Validation
- Maven

### Frontend
- HTML5
- CSS3
- JavaScript
- Thymeleaf

### Banco de dados
- PostgreSQL 18.4

### Ferramentas de desenvolvimento
- IntelliJ IDEA
- pgAdmin
- Postman
- Git e GitHub

## Arquitetura do projeto

O projeto utiliza uma arquitetura em camadas, separando as responsabilidades da aplicação.

| Camada | Responsabilidade |
|---|---|
| Controller | Receber requisições e controlar as respostas |
| Service | Implementar regras de negócio |
| Repository | Realizar operações de persistência |
| Entity | Representar as entidades do banco de dados |
| DTO | Transportar e validar dados |
| Config | Centralizar configurações, incluindo segurança |
| Exception | Tratar exceções da aplicação |

A aplicação também possui Controllers voltados à API REST e à interface web, utilizando Thymeleaf para renderização das páginas.

## Categorias de ocorrências

Atualmente, o sistema trabalha com as seguintes categorias:

- `ILUMINACAO_PUBLICA`
- `BURACOS_E_PAVIMENTACAO`
- `DESCARTE_DE_RESIDUOS`
- `ALAGAMENTOS`
- `ACESSIBILIDADE`

## Status das ocorrências

O fluxo de acompanhamento utiliza os seguintes status:

- `RECEBIDO`
- `EM_ANALISE`
- `ENCAMINHADO`
- `EM_ATENDIMENTO`
- `RESOLVIDO`
- `ENCERRADO`

Cada alteração de status gera um registro no histórico da ocorrência.

## Como executar o projeto

### Pré-requisitos

Antes de iniciar, é necessário possuir:

- JDK 21 instalado.
- PostgreSQL instalado e em execução.
- Maven ou Maven Wrapper.
- IntelliJ IDEA ou outra IDE compatível.

### 1. Clonar o repositório

```bash
git clone https://github.com/Marcoswms/cidade_em_rede.git
```

Entre na pasta:

```bash
cd cidade_em_rede
```

### 2. Criar o banco de dados

No PostgreSQL, crie o banco:

```sql
CREATE DATABASE cidade_em_rede;
```

### 3. Configurar as variáveis de ambiente

O arquivo `application.properties` utiliza a variável `DB_PASSWORD` para obter a senha do PostgreSQL.

Configure a variável de ambiente:

```text
DB_PASSWORD=sua_senha_do_postgresql
```

No IntelliJ IDEA, ela pode ser configurada em:

`Run → Edit Configurations → Environment variables`

### 4. Executar a aplicação

Pelo terminal, utilize:

(Linux/Mac)
```bash
mvn spring-boot:run 
```
(Windows)

```bash
mvnw.cmd spring-boot:run
```
Ou execute a classe principal `CidadeEmRedeApplication` pela IDE.

A aplicação estará disponível em:

```text
http://localhost:8080
```

## API REST

A API disponibiliza operações para gerenciamento de ocorrências.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/ocorrencias` | Registrar ocorrência |
| GET | `/ocorrencias` | Listar ocorrências |
| GET | `/ocorrencias/{id}` | Consultar por ID |
| GET | `/ocorrencias/protocolo/{protocolo}` | Consultar por protocolo |
| PUT | `/ocorrencias/{id}` | Atualizar ocorrência |
| PATCH | `/ocorrencias/{id}/status` | Atualizar status |
| DELETE | `/ocorrencias/{id}` | Solicitar exclusão |
| GET | `/ocorrencias/paginadas` | Listar com paginação |

Também existem endpoints para filtros por categoria e status.

As operações protegidas exigem autenticação e autorização compatíveis com o perfil do usuário.

## Regras de negócio importantes

- Toda ocorrência recebe um protocolo de identificação.
- O status inicial é `RECEBIDO`.
- A data de criação é registrada automaticamente.
- As alterações de status são armazenadas em histórico.
- Ocorrências com histórico não podem ser excluídas fisicamente.
- Somente funcionários possuem autorização para atualizar o status das ocorrências.

## Funcionalidades futuras

- Implementação do envio e armazenamento de fotografias das ocorrências.
- Evolução dos recursos de geolocalização e visualização em mapa.
- Melhorias e expansão das funcionalidades administrativas.

## Testes

Durante o desenvolvimento, foram utilizados testes manuais no Postman para validar:

- Cadastro e autenticação.
- Consulta e registro de ocorrências.
- Atualização de status.
- Paginação e filtros.
- Validação de dados.
- Controle de acesso por perfil.
- Proteção contra exclusão indevida.
- Respostas HTTP para operações não autorizadas e recursos inexistentes.

## Desenvolvedores

Projeto desenvolvido de forma colaborativa, com integração entre backend e frontend.

 - Marcos Willian M.da Silveira - Modelagem UML / Backend e Integração (Backend + Frontend).
 - Jhulio Amancio Fernandes da Silva - Frontend.
 - Camila Eduarda Jacinto - Slides, documentação, ideia central do projeto e material para apresentação.
 - Gean Rodrigues da Cruz Melo - Documentação auxiliar.
 - David de Souza Viana - Apresentação do projeto.

## Considerações finais

O Cidade em Rede foi desenvolvido como um projeto de aplicação prática de conhecimentos em desenvolvimento web, Java, Spring Boot, banco de dados relacional, segurança e integração entre frontend e backend.