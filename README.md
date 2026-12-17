<div align="center">

# 📍 Perdidos e Achados

### 🖥️ 3.ª Componente — Aplicação Cliente JavaFX

**Universidade Portucalense**  
Laboratório de Programação  
Equipa 8 | Ano Letivo 2026/2027

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-blue)
![Maven](https://img.shields.io/badge/Maven-Build-red?logo=apachemaven)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-API-green?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue?logo=mysql)
![REST](https://img.shields.io/badge/REST-API-purple)

</div>

---

## 📖 Descrição do Projeto

O projeto **Perdidos e Achados** foi desenvolvido no âmbito da unidade
curricular de Laboratório de Programação, da Universidade Portucalense.

A aplicação tem como finalidade facilitar o registo, a pesquisa e a
recuperação de objetos perdidos e encontrados, permitindo uma gestão
centralizada das informações através de uma aplicação gráfica.

Na segunda componente foi desenvolvido um serviço web através de uma
API REST, utilizando Spring Boot e MySQL.

Na terceira componente foi desenvolvida uma aplicação cliente em JavaFX,
responsável pela comunicação com a API REST e pela interação com os
utilizadores.

A aplicação permite distinguir dois tipos de contas, com funcionalidades
e permissões específicas.

- 👤 Utilizador
- 🛡️ Administrador

---

## 🎯 Objetivos

Os principais objetivos desta componente são:

- Desenvolver uma aplicação gráfica utilizando JavaFX.
- Estabelecer comunicação com a API REST da segunda componente.
- Implementar um sistema de autenticação.
- Diferenciar as permissões dos utilizadores e administradores.
- Permitir o registo de objetos perdidos e encontrados.
- Disponibilizar funcionalidades de pesquisa e filtragem.
- Permitir a consulta do histórico de registos.
- Possibilitar a confirmação da recuperação de objetos.
- Garantir a validação dos dados introduzidos.
- Desenvolver uma interface intuitiva e organizada.
- Implementar tratamentos de erros e mensagens informativas.

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Finalidade |
|------------|------------|
| ☕ Java 21 | Linguagem de programação |
| 🖥️ JavaFX 21.0.5 | Desenvolvimento da interface gráfica |
| 📄 FXML | Estrutura das interfaces |
| 🎨 CSS | Personalização visual da aplicação |
| 📦 Maven | Gestão de dependências e compilação |
| 🌐 Java HttpClient | Comunicação HTTP com a API REST |
| 🔄 Jackson | Conversão de dados JSON para objetos Java e vice-versa |
| 🍃 Spring Boot | Desenvolvimento da API REST da C2 |
| 🔒 Spring Security | Autenticação e controlo de acessos na C2 |
| 🗄️ MySQL | Armazenamento dos dados |
| 🧪 Postman | Testes dos pedidos HTTP |
| 💻 Eclipse | Ambiente de desenvolvimento |
| 🐙 GitHub | Controlo de versões e trabalho colaborativo |

---

## 🏗️ Arquitetura do Projeto

A aplicação encontra-se dividida em diferentes componentes, permitindo
uma melhor organização do código e separação de responsabilidades.

```mermaid
flowchart TD
    A[Utilizador ou Administrador] --> B[Aplicação JavaFX]
    B --> C[Controllers]
    C --> D[Services]
    D --> E[ApiService]
    E -->|HTTP e JSON| F[API REST - Spring Boot]
    F --> G[Base de Dados MySQL]
```

### 🖥️ Componente 3 — Cliente

Responsável pela interação com o utilizador, apresentação dos dados,
validação dos formulários e envio de pedidos HTTP.

### ⚙️ Componente 2 — Servidor

Responsável pela autenticação, controlo das permissões, processamento
dos pedidos e aplicação das regras de negócio.

### 🗄️ Base de Dados

Responsável pelo armazenamento persistente dos dados da aplicação,
incluindo utilizadores, administradores, registos, categorias,
subcategorias e marcas.

A aplicação JavaFX comunica com a base de dados através da API REST.

---

## 🔐 Sistema de Autenticação

Foi implementado um sistema de autenticação que permite identificar
a conta que está a utilizar a aplicação e disponibilizar as respetivas
funcionalidades.

### 👤 Utilizador

O utilizador pode criar uma conta através da aplicação, indicando:

- Nome;
- Email;
- Palavra-passe.

Para iniciar sessão, deve introduzir o seu email e a respetiva
palavra-passe.

### 🛡️ Administrador

O administrador inicia sessão através do seu código de funcionário
e da respetiva palavra-passe.

A conta de administrador deve existir previamente na API REST.

### 🔑 Funcionamento do Login

1. O utilizador introduz as suas credenciais.
2. A aplicação obtém o token de proteção CSRF.
3. Os dados são enviados para a API REST.
4. O servidor verifica as credenciais introduzidas.
5. Caso sejam válidas, é criada uma sessão autenticada.
6. A aplicação consulta os dados da conta autenticada.
7. O utilizador é encaminhado para o respetivo menu.
8. As funcionalidades são disponibilizadas de acordo com o seu perfil.

### 🔒 Segurança

- Armazenamento das palavras-passe através de BCrypt na API.
- Gestão automática de cookies de sessão.
- Proteção contra pedidos CSRF.
- Validação das credenciais introduzidas.
- Controlo de acesso de acordo com o perfil autenticado.
- Possibilidade de terminar a sessão.
- Restrição do acesso aos registos pessoais.

A gestão da sessão é realizada automaticamente pela aplicação através
do CookieManager, sem necessidade de introduzir tokens manualmente.

> [!IMPORTANT]
> As palavras-passe e as credenciais da base de dados devem permanecer
> fora do repositório GitHub.

---

## 👤 Funcionalidades do Utilizador

Após iniciar sessão, o utilizador tem acesso às funcionalidades
associadas à sua conta.

### ➕ Novo Registo

Permite registar um objeto perdido ou encontrado através do preenchimento
de um formulário.

Os dados associados ao registo incluem:

- Estado do objeto;
- Título;
- Descrição;
- Categoria;
- Subcategoria;
- Marca;
- Local;
- Data;
- Hora.

A marca é opcional, sendo possível selecionar a opção **Sem Marca**.

### 📋 O Meu Histórico

Permite ao utilizador:

- Consultar os seus próprios registos;
- Editar os registos permitidos;
- Consultar o estado dos objetos;
- Pesquisar registos;
- Aplicar filtros;
- Consultar estatísticas pessoais;
- Marcar objetos como recuperados.

### 🔎 Objetos Encontrados

Permite consultar os objetos encontrados e registados por outros
utilizadores, facilitando a identificação de objetos perdidos.

O utilizador pode consultar os objetos disponíveis, respeitando
a privacidade dos restantes utilizadores.

### 🎯 Pesquisa e Filtros

A aplicação permite pesquisar e filtrar os registos através de:

- 🔢 Identificador;
- 📝 Título;
- 📄 Descrição;
- 📍 Local;
- 📁 Categoria;
- 🗂️ Subcategoria;
- 🏷️ Marca;
- 📌 Estado.

### ✅ Marcar como Recuperado

Permite ao autor de um registo confirmar que:

- Recuperou um objeto que tinha perdido;
- Devolveu um objeto encontrado ao respetivo proprietário.

Após a confirmação, o estado do registo é atualizado para
`RECUPERADO`.

### 👤 Informação da Conta

Na área inferior do menu são apresentados os dados da conta autenticada.

- Nome do utilizador;
- Email;
- Estado da sessão;
- Opção de terminar sessão.

---

## 🛡️ Funcionalidades do Administrador

O administrador possui funcionalidades adicionais de gestão da aplicação.

| Funcionalidade | Descrição |
|----------------|-----------|
| 📋 Registos | Consultar e gerir os registos existentes |
| 📜 Histórico | Consultar o histórico global de registos |
| 📁 Categorias | Gerir categorias |
| 🗂️ Subcategorias | Gerir subcategorias |
| 🏷️ Marcas | Gerir marcas |
| 👥 Utilizadores | Consultar e gerir utilizadores |
| 🗑️ Eliminar registos | Eliminar registos de acordo com as permissões |
| 🚪 Terminar sessão | Encerrar a sessão autenticada |

---

## 📦 Estados dos Registos

Cada registo possui um estado que representa a situação atual do objeto.

| Estado | Descrição |
|--------|-----------|
| 🟠 PERDIDO | Objeto perdido pelo respetivo proprietário |
| 🔵 ENCONTRADO | Objeto encontrado e ainda não devolvido |
| 🟢 RECUPERADO | Objeto recuperado ou devolvido ao proprietário |

### 🔄 Alteração dos Estados

```mermaid
flowchart LR
    A[PERDIDO] -->|Objeto recuperado| C[RECUPERADO]
    B[ENCONTRADO] -->|Objeto devolvido| C
```

Quando um objeto é marcado como recuperado:

- O estado é atualizado na base de dados;
- O registo permanece no histórico;
- As estatísticas são atualizadas;
- O objeto deixa de aparecer na listagem de encontrados disponíveis;
- O identificador original do registo é mantido.

---

## 📊 Estatísticas

A aplicação disponibiliza indicadores que permitem ao utilizador
acompanhar a evolução dos seus registos.

| 📋 Total de Registos | 🟠 Perdidos | 🔵 Encontrados | 🟢 Recuperados |
|:--------------------:|:-----------:|:--------------:|:--------------:|
| 12 | 5 | 3 | 4 |

*Exemplo ilustrativo das estatísticas apresentadas.*

Os indicadores são calculados com base nos registos da conta autenticada.

---

## ⚙️ Configuração do Projeto

### 📌 Pré-requisitos

Antes de executar a aplicação, é necessário ter instalado:

- Java Development Kit (JDK) 21;
- Apache Maven;
- MySQL Server;
- Eclipse IDE ou outro ambiente compatível;
- API REST desenvolvida na segunda componente.

As dependências JavaFX e Jackson são obtidas automaticamente pelo Maven
através do ficheiro `pom.xml`.

### 1️⃣ Clonar o Repositório

```bash
git clone https://github.com/Afonso97-spec/LP2627_E8_C3.git
```

Entrar na pasta do projeto.

```bash
cd LP2627_E8_C3
```

### 2️⃣ Verificar a instalação do Java

```bash
java -version
```

Deve estar instalada a versão 21 do Java.

### 3️⃣ Verificar a instalação do Maven

```bash
mvn -version
```

Confirmar que o Maven está a utilizar o JDK 21.

### 4️⃣ Configurar a Base de Dados da C2

A configuração da base de dados é realizada na segunda componente.

As seguintes variáveis de ambiente podem ser utilizadas para configurar
a ligação local ao MySQL.

| Variável | Descrição |
|----------|-----------|
| `SPRING_DATASOURCE_URL` | Endereço JDBC da base de dados |
| `SPRING_DATASOURCE_USERNAME` | Nome de utilizador do MySQL |
| `SPRING_DATASOURCE_PASSWORD` | Palavra-passe do MySQL |

Exemplo de endereço JDBC:

```properties
jdbc:mysql://localhost:3306/perdidosapi_perfis
```

> [!WARNING]
> As credenciais reais devem ser configuradas localmente e nunca
> publicadas no repositório.

### 5️⃣ Configurar a Ligação à API

A aplicação utiliza, por predefinição, o seguinte endereço:

```text
http://localhost:8080/api
```

O endereço encontra-se definido na classe `ApiService.java`.

```java
private final String base = System.getProperty(
        "perdidos.api",
        "http://localhost:8080/api"
).replaceAll("/+$", "");
```

Caso seja necessário utilizar outro endereço, pode ser definida a
propriedade de sistema `perdidos.api` na JVM da aplicação JavaFX.

```text
-Dperdidos.api=http://localhost:8081/api
```

---

## 🚀 Execução da Aplicação

A execução deve ser realizada pela seguinte ordem.

### 1️⃣ Iniciar o MySQL

Confirmar que o serviço MySQL se encontra em execução e que a base
de dados da segunda componente está disponível.

### 2️⃣ Executar a Segunda Componente

Abrir o projeto da API REST e executar a classe principal:

```java
PerdidosapiApplication.java
```

Em alternativa, executar o seguinte comando na pasta da C2:

```bash
mvn spring-boot:run
```

O servidor deverá ficar disponível em:

```text
http://localhost:8080
```

Para confirmar que a API está disponível, pode ser utilizado o seguinte
endereço:

```text
http://localhost:8080/api/csrf
```

### 3️⃣ Executar a Terceira Componente

Com a API em execução, abrir um segundo terminal na pasta da C3.

```bash
mvn clean javafx:run
```

A aplicação deverá apresentar a janela de autenticação.

### 💻 Executar através do Eclipse

1. Abrir o Eclipse.
2. Selecionar `File`.
3. Selecionar `Import`.
4. Escolher `Maven`.
5. Selecionar `Existing Maven Projects`.
6. Escolher a pasta que contém o ficheiro `pom.xml`.
7. Clicar em `Finish`.
8. Clicar com o botão direito sobre o projeto.
9. Selecionar `Run As`.
10. Selecionar `Maven build...`.
11. No campo `Goals`, introduzir:

```text
clean javafx:run
```

12. Confirmar que está selecionado o JDK 21.
13. Clicar em `Run`.

> [!IMPORTANT]
> A segunda componente deve permanecer em execução durante a utilização
> da terceira componente.

---

## 📂 Estrutura do Projeto

```text
LP2627_E8_C3/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── pt/lp/equipa8/cliente/
│       │       │
│       │       ├── controller/
│       │       ├── dto/
│       │       ├── model/
│       │       ├── service/
│       │       └── App.java
│       │
│       └── resources/
│           ├── login.fxml
│           ├── menu.fxml
│           ├── registos.fxml
│           ├── historico.fxml
│           ├── categorias.fxml
│           ├── subcategorias.fxml
│           ├── marcas.fxml
│           ├── utilizadores.fxml
│           ├── administradores.fxml
│           ├── formularioRegisto.fxml
│           ├── formularioMarca.fxml
│           ├── styles.css
│           ├── registos.css
│           ├── menu.css
│           └── marcas.css
│
├── pom.xml
└── README.md
```

### 📁 Organização dos Packages

| Package | Responsabilidade |
|---------|------------------|
| `controller` | Controlo das interfaces e eventos |
| `dto` | Transferência de dados entre cliente e servidor |
| `model` | Representação dos modelos da aplicação |
| `service` | Comunicação com a API REST |
| `resources` | Armazenamento dos ficheiros FXML e CSS |

### 📌 Principais Classes

| Classe | Responsabilidade |
|--------|------------------|
| `App.java` | Inicialização da aplicação JavaFX |
| `ApiService.java` | Comunicação HTTP e gestão da sessão |
| `RegistoService.java` | Gestão dos pedidos relacionados com registos |
| `LoginController.java` | Gestão da autenticação e criação de contas |
| `RegistosController.java` | Gestão da apresentação e filtragem dos registos |

---

## 🌐 Comunicação com a API REST

A aplicação utiliza o Java HttpClient para comunicar com a API REST
desenvolvida na segunda componente.

Os dados dos registos são enviados e recebidos em formato JSON,
utilizando a biblioteca Jackson.

### 📡 Métodos HTTP Utilizados

| Método | Finalidade |
|--------|------------|
| 🟢 GET | Consultar dados |
| 🟡 POST | Criar dados e realizar autenticação |
| 🔵 PUT | Atualizar dados |
| 🔴 DELETE | Eliminar dados |

### 🔐 Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/csrf` | Obter token CSRF |
| POST | `/api/login` | Iniciar sessão |
| GET | `/api/sessao` | Consultar sessão atual |
| POST | `/api/logout` | Terminar sessão |

### 📋 Registos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/registos` | Listar registos |
| GET | `/api/registos/{id}` | Consultar registo |
| POST | `/api/registos` | Criar registo |
| PUT | `/api/registos/{id}` | Atualizar registo |
| DELETE | `/api/registos/{id}` | Eliminar registo |
| GET | `/api/registos/historico` | Consultar histórico global |
| GET | `/api/registos/encontrados` | Consultar objetos encontrados |
| PUT | `/api/registos/{id}/recuperado` | Marcar como recuperado |

### 🗂️ Classificação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/categorias` | Listar categorias |
| GET | `/api/subcategorias` | Listar subcategorias |
| GET | `/api/subcategorias/categoria/{id}` | Consultar subcategorias de uma categoria |
| GET | `/api/marcas` | Listar marcas |

---

## 🧪 Testes

Para verificar o correto funcionamento da aplicação, podem ser
realizados os seguintes testes funcionais.

### 🔐 Autenticação

- [ ] Criar uma conta de utilizador.
- [ ] Iniciar sessão com credenciais válidas.
- [ ] Tentar iniciar sessão com credenciais inválidas.
- [ ] Iniciar sessão como administrador.
- [ ] Terminar sessão.
- [ ] Verificar as permissões de cada perfil.

### 📋 Gestão de Registos

- [ ] Criar um registo de objeto perdido.
- [ ] Criar um registo de objeto encontrado.
- [ ] Criar um registo sem marca.
- [ ] Editar um registo.
- [ ] Consultar o histórico pessoal.
- [ ] Marcar um objeto perdido como recuperado.
- [ ] Marcar um objeto encontrado como devolvido.
- [ ] Verificar a atualização das estatísticas.

### 🔎 Pesquisa e Filtragem

- [ ] Pesquisar um objeto pelo título.
- [ ] Filtrar por categoria.
- [ ] Filtrar por subcategoria.
- [ ] Filtrar por marca.
- [ ] Filtrar por estado.
- [ ] Combinar diferentes filtros.

### 🛡️ Administração

- [ ] Consultar o histórico global.
- [ ] Consultar utilizadores.
- [ ] Gerir categorias.
- [ ] Gerir subcategorias.
- [ ] Gerir marcas.
- [ ] Eliminar um registo de teste.

### 🔄 Exemplo de Teste de Recuperação

| Passo | Ação | Resultado esperado |
|-------|------|--------------------|
| 1 | Utilizador A regista um casaco encontrado | Registo criado |
| 2 | Utilizador B consulta os encontrados | Casaco apresentado |
| 3 | Utilizador B tenta alterar o registo de A | Operação impedida |
| 4 | Utilizador A confirma a devolução | Estado atualizado |
| 5 | Utilizador B consulta novamente os encontrados | Casaco deixa de aparecer |
| 6 | Utilizador A consulta o histórico | Casaco apresentado como recuperado |

---

## ⚠️ Tratamento de Erros

A aplicação deve apresentar mensagens informativas sempre que ocorrer
uma situação que impeça a realização de uma operação.

### 📌 Validações

- Preenchimento dos campos obrigatórios.
- Validação das credenciais.
- Validação da palavra-passe.
- Validação dos dados dos registos.
- Verificação das permissões de acesso.
- Tratamento de falhas de comunicação com o servidor.
- Verificação da existência dos registos.

### 🌐 Códigos de Resposta HTTP

| Código | Significado |
|--------|-------------|
| 🟢 200 | Pedido realizado com sucesso |
| 🟢 201 | Recurso criado com sucesso |
| 🟢 204 | Operação realizada sem conteúdo de resposta |
| 🟠 400 | Dados inválidos |
| 🔴 401 | Autenticação necessária ou inválida |
| 🔴 403 | Acesso proibido |
| 🔴 404 | Recurso não encontrado |
| 🔴 409 | Conflito de dados |
| 🔴 500 | Erro interno do servidor |

### 🔧 Problemas Frequentes

| Problema | Possível solução |
|----------|------------------|
| Não é possível ligar ao servidor | Verificar se a C2 está em execução |
| Erro de autenticação | Confirmar as credenciais |
| Erro de ligação à base de dados | Verificar o MySQL e a configuração da C2 |
| Ficheiro FXML não encontrado | Verificar a pasta resources |
| CSS não aplicado | Confirmar o caminho dos ficheiros CSS |
| Dependências em falta | Atualizar o projeto Maven |
| Versão Java incompatível | Configurar o JDK 21 |
| Porta 8080 ocupada | Verificar os processos em execução |

---

## 🔄 Evolução da Segunda para a Terceira Componente

| Segunda Componente | Terceira Componente |
|--------------------|---------------------|
| API REST | Aplicação cliente JavaFX |
| Pedidos manuais através do Postman | Pedidos realizados pela aplicação |
| Respostas em JSON | Apresentação gráfica dos dados |
| Gestão dos dados no servidor | Interação direta com o utilizador |
| Testes dos endpoints | Testes das funcionalidades integradas |
| Regras de negócio | Formulários, pesquisa e filtragem |
| Autenticação no servidor | Login integrado na aplicação |
| Consulta através de pedidos HTTP | Histórico e estatísticas pessoais |

---

## 👥 Equipa de Desenvolvimento

### Equipa 8

| Nome | Número de Aluno |
|------|:---------------:|
| 👨‍💻 Afonso Pinto | 54290 |
| 👨‍💻 Arthur Carvalho | 53987 |
| 👩‍💻 Diana Santos | 53267 |
| 👨‍💻 João Lima | 53779 |
| 👨‍💻 Tomás Santos | 54379 |

---

## 🎓 Informação Académica

| Informação | Descrição |
|------------|-----------|
| 🏫 Instituição | Universidade Portucalense |
| 📚 Unidade Curricular | Laboratório de Programação |
| 📅 Ano Letivo | 2026/2027 |
| 👥 Equipa | 8 |
| 💻 Componente | 3.ª Componente |
| 📍 Projeto | Perdidos e Achados |

---

<div align="center">

### 📍 Perdidos e Achados

**Universidade Portucalense**

Laboratório de Programação • Equipa 8 • 2026/2027

</div>