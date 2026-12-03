/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main.java.edu.poo.hotel.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.JavaType;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Gestiona la comunicación HTTP entre el cliente Java y la API REST.
 * Me permite enviar peticiones, recibir respuestas y convertir datos JSON.
 * @author Ana Villalobos
 * @version 1.0
 * @since 2026-12-01
 */
public class ApiClient {
    private final HttpClient cliente;
    private final ObjectMapper mapper;
    private final String urlBase;

    /**
     * Construye un cliente para comunicarse con la API del hotel.
     * @param urlBase dirección base de la API REST
     */
    public ApiClient(String urlBase) {
        this.urlBase = urlBase.endsWith("/")
                ? urlBase.substring(0, urlBase.length() - 1)
                : urlBase;
        this.cliente = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.setPropertyNamingStrategy( PropertyNamingStrategies.SNAKE_CASE);
    }

    /**
     * Cuando alguien realiza una petición GET y convierte la respuesta en una lista.
     * @param ruta dirección del recurso
     * @param tipo clase de los objetos de la lista
     * @param <T> tipo de objeto esperado
     * @return lista de objetos recibidos
     */
    public <T> List<T> getLista(String ruta, Class<T> tipo) {
        try {
            String respuesta = enviar("GET", ruta, null);
            JavaType tipoLista = mapper.getTypeFactory().constructCollectionType(List.class, tipo);
            return mapper.readValue(respuesta, tipoLista);
        } catch (IOException e) {
            throw new ApiException("Error al convertir la respuesta de la API.", e);
        }
    }

    /**
     * Cuando alguien realiza una petición GET para consultar un objeto.
     * @param ruta dirección del recurso
     * @param tipo clase del objeto esperado
     * @param <T> tipo de objeto esperado
     * @return objeto recibido desde la API
     */
    public <T> T get(String ruta, Class<T> tipo) {
        try {
            String respuesta = enviar("GET", ruta, null);
            return mapper.readValue(respuesta, tipo);

        } catch (IOException e) {
            throw new ApiException( "Error al convertir la respuesta de la API.", e);
        }
    }

    /**
     * Cuando alguien realiza una petición POST para registrar un objeto.
     * @param ruta dirección del recurso
     * @param entidad objeto que se enviará
     * @param tipo clase del objeto esperado en la respuesta
     * @param <T> tipo de objeto
     * @return objeto registrado
     */
    public <T> T post(String ruta, Object entidad, Class<T> tipo) {
        try {
            String cuerpo = mapper.writeValueAsString(entidad);
            String respuesta = enviar("POST", ruta, cuerpo);
            return mapper.readValue(respuesta, tipo);
        } catch (JsonProcessingException e) {
            throw new ApiException("Error al convertir los datos a JSON.", e);
        }
    }

    /**
     * Cuando alguien realiza una petición PUT para reemplazar un objeto existente.
     * @param ruta dirección del recurso
     * @param entidad nuevos datos del objeto
     * @param tipo clase del objeto esperado en la respuesta
     * @param <T> tipo de objeto
     * @return objeto actualizado
     */
    public <T> T put(String ruta, Object entidad, Class<T> tipo) {
        try {
            String cuerpo = mapper.writeValueAsString(entidad);
            String respuesta = enviar("PUT", ruta, cuerpo);
            return mapper.readValue(respuesta, tipo);

        } catch (IOException e) {
            throw new ApiException( "Error al procesar los datos enviados a la API.", e);
        }
    }

    /**
     * Cuando alguien realiza una petición DELETE para eliminar un registro.
     * @param ruta dirección del recurso que se eliminará
     */
    public void delete(String ruta) {
        enviar("DELETE", ruta, null);
    }

    /**
     * Envía una petición HTTP y obtiene la respuesta del servidor.
     * @param metodo método HTTP utilizado
     * @param ruta dirección del recurso
     * @param cuerpo contenido JSON de la petición
     * @return contenido de la respuesta del servidor
     */
    
    private String enviar(String metodo, String ruta, String cuerpo) {
        HttpRequest.Builder constructor = HttpRequest.newBuilder().uri(URI.create(urlBase + ruta)).header("Accept", "application/json");
        switch (metodo) {
            case "GET" -> constructor.GET();
            case "POST" -> constructor.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(cuerpo == null ? "" : cuerpo ));
            case "PUT" -> constructor.header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(cuerpo == null ? "" : cuerpo));
            case "DELETE" -> constructor.DELETE();
            default -> throw new ApiException("Metodo HTTP no valido.");
        }

        try {
            HttpRequest peticion = constructor.build();
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
            int codigo = respuesta.statusCode();
            if (codigo < 200 || codigo >= 300) {
                throw new ApiException( "Error HTTP " + codigo + ": " + respuesta.body());
            }
            return respuesta.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException( "La comunicacion con la API fue interrumpida.", e);

        } catch (IOException e) {
            throw new ApiException("No se pudo establecer comunicacion con la API.", e);
        }
    }

}

