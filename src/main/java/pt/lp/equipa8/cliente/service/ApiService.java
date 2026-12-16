package pt.lp.equipa8.cliente.service;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import pt.lp.equipa8.cliente.dto.CriarUtilizadorRequest;
import pt.lp.equipa8.cliente.dto.SessaoDTO;

public class ApiService {

    private static volatile ApiService atual;

    private SessaoDTO perfil;

    private String csrf;

    private ApiService() {
    }

    private final HttpClient CLIENTE = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private final String base = System.getProperty(
            "perdidos.api",
            "http://localhost:8080/api"
    ).replaceAll("/+$", "");

    /**
     * Obtém a sessão atual.
     * @return serviço da conta autenticada
     */
    public static ApiService atual() {

        return Objects.requireNonNull(
                atual,
                "Inicia sessão primeiro."
        );
    }

    /**
     * Consulta o perfil autenticado.
     * @return perfil da conta
     */
    public SessaoDTO perfil() {

        return perfil;
    }

    /**
     * Atualiza automaticamente o token CSRF.
     */
    private void renovarToken() {

        csrf = get("/csrf", JsonNode.class)
                .get("token")
                .asText();
    }

    /**
     * Realiza o login de uma conta.
     * @param login email ou código de funcionário
     * @param senha palavra-passe
     * @return sessão iniciada
     */
    public static SessaoDTO entrar(
            String login,
            String senha) {

        ApiService api = new ApiService();

        api.renovarToken();

        String form = "username="
                + URLEncoder.encode(
                        login.strip(),
                        StandardCharsets.UTF_8)

                + "&password="

                + URLEncoder.encode(
                        senha,
                        StandardCharsets.UTF_8);

        api.post("/login", form, Void.class);

        api.renovarToken();

        api.perfil = api.get(
                "/sessao",
                SessaoDTO.class
        );

        atual = api;

        return api.perfil;
    }

    /**
     * Regista uma nova conta de utilizador.
     * @param nome nome do utilizador
     * @param email email do utilizador
     * @param senha palavra-passe
     */
    public static void registar(
            String nome,
            String email,
            String senha) {

        ApiService api = new ApiService();

        api.renovarToken();

        api.post(
                "/utilizadores",
                new CriarUtilizadorRequest(
                        nome,
                        email,
                        senha
                ),
                Void.class
        );
    }

    /**
     * Termina a sessão atual.
     */
    public void sair() {

        try {

            post("/logout", null, Void.class);

        } finally {

            if (atual == this) {

                atual = null;
            }
        }
    }

    /**
     * Realiza um pedido GET.
     * @param rota endereço do recurso
     * @param tipo tipo de resposta
     * @return objeto recebido
     */
    public <T> T get(String rota, Class<T> tipo) {

        return enviar(
                "GET",
                rota,
                null,
                json.constructType(tipo)
        );
    }

    /**
     * Obtém uma lista de objetos.
     * @param rota endereço do recurso
     * @param tipo tipo dos elementos
     * @return lista recebida
     */
    public <T> List<T> listar(
            String rota,
            Class<T> tipo) {

        return enviar(
                "GET",
                rota,
                null,
                json.getTypeFactory()
                        .constructCollectionType(
                                List.class,
                                tipo
                        )
        );
    }

    /**
     * Realiza um pedido POST.
     * @param rota endereço do recurso
     * @param dados dados enviados
     * @param tipo tipo de resposta
     * @return resposta da API
     */
    public <T> T post(
            String rota,
            Object dados,
            Class<T> tipo) {

        return enviar(
                "POST",
                rota,
                dados,
                json.constructType(tipo)
        );
    }

    /**
     * Realiza um pedido PUT.
     * @param rota endereço do recurso
     * @param dados novos dados
     * @param tipo tipo de resposta
     * @return resposta da API
     */
    public <T> T put(
            String rota,
            Object dados,
            Class<T> tipo) {

        return enviar(
                "PUT",
                rota,
                dados,
                json.constructType(tipo)
        );
    }

    /**
     * Realiza um pedido DELETE.
     * @param rota endereço do recurso
     */
    public void delete(String rota) {

        enviar(
                "DELETE",
                rota,
                null,
                json.constructType(Void.class)
        );
    }

    /**
     * Envia o pedido HTTP para a API.
     * @param metodo método HTTP
     * @param rota endereço do recurso
     * @param dados dados enviados
     * @param tipo tipo da resposta
     * @return resposta convertida
     */
    private <T> T enviar(
            String metodo,
            String rota,
            Object dados,
            JavaType tipo) {

        try {

            HttpRequest.Builder pedido =
                    HttpRequest.newBuilder(

                            URI.create(
                                    base + "/"
                                    + rota.replaceFirst("^/+", "")
                            )
                    )
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json");

            HttpRequest.BodyPublisher corpo =
                    HttpRequest.BodyPublishers.noBody();

            if (!metodo.equals("GET")) {

                pedido.header("X-CSRF-TOKEN", csrf);
            }

            if (rota.equals("/login")) {

                pedido.header(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                );

                corpo = HttpRequest.BodyPublishers
                        .ofString((String) dados);

            } else if (dados != null) {

                pedido.header(
                        "Content-Type",
                        "application/json"
                );

                corpo = HttpRequest.BodyPublishers
                        .ofString(json.writeValueAsString(dados));
            }

            HttpResponse<String> resposta = CLIENTE.send(

                    pedido.method(metodo, corpo).build(),

                    HttpResponse.BodyHandlers.ofString()
            );

            int codigo = resposta.statusCode();

            if (codigo < 200 || codigo >= 300) {

                throw new IllegalStateException(
                        "HTTP " + codigo + " - "
                        + erro(codigo, resposta.body())
                );
            }

            if (tipo.hasRawClass(Void.class)) {

                return null;
            }

            T resultado = json.readValue(
                    resposta.body(),
                    tipo
            );

            if (resultado == null) {

                throw new IllegalStateException(
                        "A API devolveu uma resposta vazia."
                );
            }

            return resultado;

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {

            throw new IllegalStateException(
                    "JSON incompatível com o formato esperado.",
                    e
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Erro de ligação à API. Verifica o Spring Boot.",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Pedido interrompido.",
                    e
            );
        }
    }

    /**
     * Identifica o erro devolvido pela API.
     * @param codigo código HTTP
     * @param corpo conteúdo da resposta
     * @return mensagem de erro
     */
    private String erro(int codigo, String corpo) {

        try {

            JsonNode no = json.readTree(corpo);

            if (no != null) {

                for (String campo :
                        List.of("detail", "message")) {

                    String texto = no.path(campo).asText("");

                    if (!texto.isBlank()) {

                        return texto;
                    }
                }
            }

        } catch (IOException ignorada) {

        }

        return switch (codigo) {

            case 400 -> "Dados introduzidos inválidos.";

            case 401 -> "Credenciais incorretas ou sessão expirada.";

            case 403 -> "Operação não autorizada.";

            case 404 -> "Recurso inexistente.";

            case 409 -> "Dados duplicados ou elemento ainda em uso.";

            case 500 -> "Erro interno do servidor.";

            default -> "Erro na comunicação com a API.";
        };
    }
}