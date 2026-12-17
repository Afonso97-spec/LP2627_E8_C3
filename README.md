# LP2627_E8_C3 — Perdidos e Achados

**Engenharia Informática · Laboratório de Programação · 2026/2027**

Aplicação de ambiente de trabalho desenvolvida em JavaFX pela Equipa 8 para consultar e gerir objetos perdidos e encontrados. O cliente comunica com um serviço REST e apresenta funcionalidades diferentes conforme o perfil autenticado.

**Repositório:** [LP2627_E8_C3](https://github.com/Afonso97-spec/LP2627_E8_C3)

## Descrição

A aplicação permite que os utilizadores registem objetos perdidos, consultem e filtrem registos e acompanhem os seus próprios pedidos. Os administradores podem consultar o histórico e aceder às funcionalidades de gestão disponibilizadas pela interface.

O projeto inclui um ecrã de login, criação de conta, um menu lateral e páginas JavaFX desenvolvidas com FXML e CSS.

## Objetivo

Facilitar a comunicação e a consulta de ocorrências de objetos perdidos e encontrados na universidade, através de uma interface gráfica simples e adequada ao perfil de cada pessoa.

## Funcionalidades

| Área | Funcionalidades |
| --- | --- |
| Conta | Iniciar sessão como utilizador ou administrador. Criar uma conta de utilizador a partir do ecrã de login. |
| Registos | Criar, consultar, pesquisar e filtrar registos. O utilizador consulta os seus registos; o administrador pode consultar todos. |
| Histórico | Consultar os registos anteriores, com pesquisa na tabela. Disponível para o administrador. |
| Eliminação | Eliminar um registo após confirmação. Disponível para o administrador. |
| Marcas | Consultar e pesquisar marcas, ver registos associados e aceder às operações de gestão disponíveis ao administrador. |
| Utilizadores | Consultar a lista de utilizadores. Disponível para o administrador. |
| Categorias e subcategorias | O projeto contém um painel FXML com separadores para estas operações; a ligação desse painel ao menu ainda está pendente. |

## Perfis de acesso

| Perfil | Funcionalidades apresentadas |
| --- | --- |
| Utilizador | Criar uma conta, registar objetos perdidos, consultar e filtrar os seus registos, consultar objetos encontrados e editar os seus próprios registos. |
| Administrador | Consultar todos os registos e o histórico, eliminar registos, consultar utilizadores e aceder às funcionalidades de gestão disponíveis. |

A interface adapta o menu e os controlos ao perfil autenticado. A autorização das operações deve ser confirmada pelo serviço REST.

## Ecrãs

| Ecrã | Ficheiro | Descrição |
| --- | --- | --- |
| Login e criação de conta | `login.fxml` | Autenticação de utilizadores e administradores; permite alternar para a criação de uma conta de utilizador. |
| Menu principal | `menu.fxml` | Navegação lateral, identificação do perfil e opção para terminar sessão. |
| Registos | `registos.fxml` | Pesquisa, filtros e consulta dos registos. |
| Histórico | `historico.fxml` | Consulta e pesquisa do histórico pelo administrador. |
| Marcas | `marcas.fxml` | Consulta das marcas e dos respetivos registos. |
| Administração | `administradores.fxml` | Painel com separadores para registos, categorias e subcategorias. |
| Utilizadores | `utilizadores.fxml` | Consulta de utilizadores pelo administrador. |

## Tecnologias

- Java 21
- JavaFX 21
- Maven
- Jackson para conversão entre JSON e objetos Java
- `java.net.http.HttpClient` para pedidos HTTP
- FXML e CSS para a interface

## Executar a aplicação

Na raiz do projeto, onde se encontra o `pom.xml`, executa:

```bash
mvn clean javafx:run
````
## Estrutura do projeto

```text
src/
└── main/
    ├── java/pt/lp/equipa8/cliente/
    │   ├── controller/   # Controladores das vistas JavaFX
    │   ├── dto/          # Objetos de transferência de dados
    │   ├── model/        # Tipos do domínio usados pelo cliente
    │   ├── service/      # Comunicação HTTP e operações do cliente
    │   ├── App.java      # Entrada da aplicação
    │   └── ViewLoader.java
    └── resources/
        ├── *.fxml        # Vistas da aplicação
        └── *.css         # Estilos da interface
pom.xml                   # Dependências e configuração Maven
README.md                 # Documentação do projeto
