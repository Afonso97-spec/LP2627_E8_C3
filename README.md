# LP2627_E8_C3 — Perdidos e Achados

Aplicação de ambiente de trabalho desenvolvida em JavaFX pela Equipa 8, no âmbito da Componente 3 de Laboratório de Programação, no ano letivo de 2026/2027.

O cliente permite criar uma conta, iniciar e terminar sessão e consultar ou gerir registos de objetos perdidos e encontrados. A interface adapta as opções disponíveis ao perfil autenticado e comunica com uma API REST.

**Repositório:** [LP2627_E8_C3](https://github.com/Afonso97-spec/LP2627_E8_C3)

## Funcionalidades

- Login de utilizadores por email e palavra-passe.
- Login de administradores por código de funcionário e palavra-passe.
- Criação de contas de utilizador a partir do ecrã de login.
- Criação, consulta, pesquisa e filtragem de registos.
- Consulta do histórico de registos pelo administrador.
- Eliminação de registos pelo administrador, após confirmação.
- Consulta e gestão de marcas, incluindo pesquisa e consulta dos registos associados.
- Listagem de utilizadores pelo administrador.
- Terminar sessão e regressar ao ecrã de login.

## Perfis de acesso

| Perfil | Funcionalidades disponíveis na interface |
| --- | --- |
| Utilizador | Criar registos, consultar os seus registos, pesquisar e filtrar registos, consultar objetos encontrados e editar os seus registos. |
| Administrador | Consultar todos os registos, consultar o histórico, eliminar registos, consultar utilizadores e gerir marcas. |

As opções de administração são apresentadas apenas ao perfil de administrador. A autorização efetiva das operações é responsabilidade do serviço REST.

## Ecrãs

| Ecrã | Descrição |
| --- | --- |
| Login | Autenticação de utilizadores e administradores; permite alternar para a criação de conta. |
| Registos | Pesquisa, filtros e consulta dos registos disponíveis para o perfil autenticado. |
| Histórico | Consulta dos registos pelo administrador. |
| Marcas | Consulta e gestão de marcas e dos registos associados. |
| Utilizadores | Consulta da lista de utilizadores pelo administrador. |
| Painel de administração | FXML com separadores para registos, categorias e subcategorias. |

> **Estado do painel de administração:** no estado atual do repositório, o menu aponta para `categorias.fxml` e `subcategorias.fxml`, mas esses ficheiros não estão incluídos. O `administradores.fxml` existe, mas ainda não está ligado a uma opção do menu.

## Tecnologias

- Java 21
- JavaFX 21
- Maven
- Jackson para conversão entre JSON e objetos Java
- `java.net.http.HttpClient` para comunicação HTTP

## Requisitos

- JDK 21 instalado.
- Maven instalado.
- API REST acessível pela aplicação.
- Uma conta de utilizador ou administrador criada no ambiente utilizado.

A aplicação não inclui credenciais de demonstração. As credenciais devem corresponder a contas disponíveis no serviço REST.

## Executar a aplicação

Na raiz do projeto, onde se encontra o `pom.xml`, executa:

```bash
mvn clean javafx:run
