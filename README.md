# LP2627_E8_C3 · Cliente JavaFX

Projeto da equipa 8 para a Componente 3 de Laboratório de Programação, no ano letivo 2026/2027.

O objetivo é desenvolver uma aplicação de ambiente de trabalho em JavaFX que permita consultar, criar, editar e eliminar dados através da API REST desenvolvida pela equipa na Componente 2. Para testar estas operações na interface, a API tem de estar em execução.

## Equipa n.º 8

| Nome | N.º de estudante |
| --- | --- |
| Arthur Carvalho | 53987 |
| Afonso Pinto | 54290 |
| Diana Santos | 53267 |
| Tomás Santos | 54379 |
| João Lima | 53779 |

## Estrutura do projeto

| Caminho | Conteúdo |
| --- | --- |
| `src/main/java/` | Código Java do cliente. |
| `src/main/resources/` | Recursos da interface, como ficheiros FXML, folhas de estilo e imagens. |
| `pom.xml` | Configuração do projeto Maven e das suas dependências. |
| `.gitignore` | Regras para excluir ficheiros locais e resultados da compilação, como `target/`. |

## Abrir o projeto no Eclipse

1. Na página do repositório no GitHub, selecionar **Code → HTTPS** e copiar o endereço.
2. No Eclipse, abrir **Window → Show View → Other… → Git → Git Repositories**.
3. Selecionar **Clone a Git repository**, colar o endereço e escolher a branch `main`.
4. Escolher a pasta local onde guardar o projeto e clicar em **Finish**.
5. Abrir **File → Import… → Maven → Existing Maven Projects**.
6. Em **Root Directory**, selecionar a pasta clonada. Confirmar que o `pom.xml` aparece selecionado e clicar em **Finish**.