package pt.lp.equipa8.cliente.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ApiService {

	private static final HttpClient CLIENTE = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private final ObjectMapper json =new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS).disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private final String base = System.getProperty("perdidos.api","http://localhost:8080/api").replaceAll("/+$", "");
	
    /**
     * Realiza um pedido GET.
     *
     * @param rota endereço do recurso
     * @param tipo classe da resposta
     * @return objeto devolvido pela API
     */
    
    public <T> T get(String rota, Class<T> tipo) {

        return enviar("GET",rota,null,json.constructType(tipo));

    }
    
    /**
     * Realiza um pedido GET para obter uma lista.
     *
     * @param rota endereço do recurso
     * @param tipo classe dos elementos
     * @return lista de objetos
     */
    
    public <T> List<T> listar(String rota, Class<T> tipo) {

        return enviar("GET",rota,null,json.getTypeFactory().constructCollectionType(List.class, tipo));

    }
    
    /**
     * Realiza um pedido POST.
     *
     * @param rota endereço do recurso
     * @param dados dados a enviar
     * @param tipo classe da resposta
     * @return objeto criado
     */
    
    public <T> T post(String rota, Object dados, Class<T> tipo) {

        return enviar("POST",rota,dados,json.constructType(tipo));

    }
    
    /**
     * Realiza um pedido PUT.
     *
     * @param rota endereço do recurso
     * @param dados dados atualizados
     * @param tipo classe da resposta
     * @return objeto atualizado
     */
    
    public <T> T put(String rota, Object dados, Class<T> tipo) {

        return enviar("PUT",rota,dados,json.constructType(tipo));

    }
    
    /**
     * Realiza um pedido DELETE.
     *
     * @param rota endereço do recurso
     */
    
    public void delete(String rota) {

        enviar("DELETE",rota,null,json.constructType(Void.class));

    }
    
    /**
     * Cria e envia o pedido HTTP para a API.
     *
     * @param metodo método HTTP
     * @param rota endereço do recurso
     * @param dados dados a enviar
     * @param tipo tipo de resposta esperado
     * @return resposta convertida para um objeto Java
     */
    
    private <T> T enviar(String metodo,String rota,Object dados,JavaType tipo) {
    	
    	try {

    		HttpRequest.Builder pedido = HttpRequest.newBuilder(
    		URI.create(base + "/" + rota.replaceFirst("^/+", "")))
    		.timeout(Duration.ofSeconds(15))
    		.header("Accept", "application/json");

    		HttpRequest.BodyPublisher corpo =HttpRequest.BodyPublishers.noBody();

    		if (dados != null) {

    			pedido.header("Content-Type", "application/json");

    			corpo = HttpRequest.BodyPublishers.ofString(json.writeValueAsString(dados));

    		}

    		HttpResponse<String> resposta = CLIENTE.send(pedido.method(metodo, corpo).build(),
    		HttpResponse.BodyHandlers.ofString());

    		int codigo = resposta.statusCode();

    		if (codigo < 200 || codigo >= 300) {

    			throw new IllegalStateException("HTTP " + codigo + " - "+ erro(codigo, resposta.body()));

    		}

    		if (tipo.hasRawClass(Void.class)) {

    			return null;

    		}

    		T resultado = json.readValue(resposta.body(),tipo);

    		if (resultado == null) {

    			throw new IllegalStateException("A API devolveu uma resposta vazia.");

    		}

    		return resultado;

    		} catch (com.fasterxml.jackson.core.JsonProcessingException e) {

    			throw new IllegalStateException("JSON incompatível com o formato esperado.",e);

    		} catch (IOException e) {

    			throw new IllegalStateException("Erro de ligação à API. Verifica o Spring Boot.",e);

    		} catch (InterruptedException e) {

    			Thread.currentThread().interrupt();

    			throw new IllegalStateException("Pedido interrompido.",e);

    		}

    		}
    
    private String erro(int codigo, String corpo) {

        try {

            JsonNode no = json.readTree(corpo);

            for (String campo : List.of("detail", "message")) {

                String texto = no.path(campo).asText("");

                if (!texto.isBlank()) {

                    return texto;

                }

            }

        } 
        
        catch (IOException ignorada) {

        }

        return switch (codigo) {

            case 400 -> "Dados introduzidos inválidos.";

            case 403 -> "Operação não autorizada.";

            case 404 -> "Recurso inexistente.";

            case 409 -> "Já existe um registo com esses dados.";

            case 500 -> "Erro interno do servidor.";

            default -> "Erro na comunicação com a API.";

        };

    }
    
}

