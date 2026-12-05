package com.trabappcorp.Adopet.integration;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import javax.json.JsonWriter;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.MessageBodyWriter;

/**
 * Conversor JsonObject <-> application/json para o servidor e o cliente dos
 * testes de integração. Em produção quem faz isso é o servidor de aplicação;
 * o módulo equivalente do Jersey 2.41 exige JSON-P 1.1, e o projeto compila
 * contra JSON-P 1.0, então este conversor usa só a API 1.0.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class JsonObjectProvider implements MessageBodyWriter<JsonObject>, MessageBodyReader<JsonObject> {

    @Override
    public boolean isWriteable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return JsonObject.class.isAssignableFrom(type);
    }

    @Override
    public void writeTo(JsonObject objeto, Class<?> type, Type genericType, Annotation[] annotations,
            MediaType mediaType, MultivaluedMap<String, Object> headers, OutputStream saida) {
        JsonWriter writer = Json.createWriter(saida);
        writer.writeObject(objeto);
    }

    @Override
    public boolean isReadable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return JsonObject.class.isAssignableFrom(type);
    }

    @Override
    public JsonObject readFrom(Class<JsonObject> type, Type genericType, Annotation[] annotations,
            MediaType mediaType, MultivaluedMap<String, String> headers, InputStream entrada) {
        try (JsonReader reader = Json.createReader(entrada)) {
            return reader.readObject();
        }
    }
}
