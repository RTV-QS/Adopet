package com.trabappcorp.Adopet.integration;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.json.JsonObject;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.servlet.GrizzlyWebContainerFactory;
import org.glassfish.jersey.servlet.ServletContainer;

import JPA.EntityManagerSingleton;
import Utils.ChaveJwt;

/**
 * Ambiente dos testes de integração: banco H2 em memória, EntityManager real
 * do Hibernate e a API publicada num servidor Grizzly com container de servlet.
 *
 * O que é real: Jersey (roteamento, filtros @Authorize, conversão JSON),
 * AuthorizeFilter, AuthenticationResource, AdotantesResource, UsuarioDAO,
 * Hibernate e o banco. O que é substituído: só o MySQL, trocado pelo H2 em
 * modo de compatibilidade MySQL, com o esquema gerado pelo próprio Hibernate
 * a partir das entidades. O hbm2ddl usa "update" e não "create-drop": o banco
 * em memória nasce vazio a cada JVM, então o resultado é o mesmo, mas sem os
 * DROP CONSTRAINT iniciais que falhariam (e poluiriam o log) por falta das tabelas.
 *
 * O EntityManagerSingleton lê a unidade "persistenceUnit" sem aceitar outra
 * configuração, então a instância é criada aqui, com as propriedades de conexão
 * sobrescritas, e injetada no campo estático por reflexão antes do primeiro
 * acesso de qualquer DAO.
 */
final class AmbienteIntegracao {

    static final String JDBC_URL = "jdbc:h2:mem:adopet;MODE=MySQL;DB_CLOSE_DELAY=-1";

    /**
     * Segredo do JWT desta execução. Desde que o literal saiu do código de
     * produção, a chave vem de configuração ({@link Utils.ChaveJwt}); aqui ela é
     * definida antes de qualquer acesso, no inicializador estático, para que o
     * servidor e os casos que forjam token usem o mesmo segredo. É sorteado a
     * cada JVM, de modo que nenhum valor fixo volte a ficar gravado no
     * repositório.
     */
    private static final String SEGREDO_JWT = "adopet-integracao-" + UUID.randomUUID();

    static {
        System.setProperty(ChaveJwt.PROPRIEDADE, SEGREDO_JWT);
    }

    private static EntityManagerFactory factory;
    private static HttpServer servidor;
    private static Client cliente;
    private static WebTarget api;

    private AmbienteIntegracao() {
    }

    /** Sobe banco e servidor uma única vez por JVM; chamadas seguintes reaproveitam. */
    static synchronized void iniciar() throws Exception {
        if (servidor != null) {
            return;
        }
        Map<String, String> props = new HashMap<>();
        props.put("hibernate.connection.url", JDBC_URL);
        props.put("hibernate.connection.driver_class", "org.h2.Driver");
        props.put("hibernate.connection.username", "sa");
        props.put("hibernate.connection.password", "");
        props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        props.put("hibernate.hbm2ddl.auto", "update");
        props.put("hibernate.show_sql", "false");
        props.put("hibernate.format_sql", "false");
        factory = Persistence.createEntityManagerFactory("persistenceUnit", props);

        Field instancia = EntityManagerSingleton.class.getDeclaredField("instance");
        instancia.setAccessible(true);
        instancia.set(null, factory.createEntityManager());

        URI base = URI.create("http://localhost:" + portaLivre() + "/");
        Map<String, String> init = new HashMap<>();
        init.put("jersey.config.server.provider.packages", "com.trabappcorp.Adopet;filters");
        init.put("jersey.config.server.provider.classnames", JsonObjectProvider.class.getName());
        // sem JAXB no classpath o WADL não funciona; desligado, o Jersey não avisa disso
        init.put("jersey.config.server.wadl.disableWadl", "true");
        servidor = GrizzlyWebContainerFactory.create(base, ServletContainer.class, init);

        cliente = ClientBuilder.newClient().register(JsonObjectProvider.class);
        api = cliente.target(base);

        Runtime.getRuntime().addShutdownHook(new Thread(AmbienteIntegracao::encerrar));
    }

    private static synchronized void encerrar() {
        if (cliente != null) cliente.close();
        if (servidor != null) servidor.shutdownNow();
        if (factory != null && factory.isOpen()) factory.close();
    }

    private static int portaLivre() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    /** Segredo com que a API desta execução assina e valida os tokens. */
    static String segredoJwt() {
        return SEGREDO_JWT;
    }

    static WebTarget api() {
        return api;
    }

    /** O EntityManager compartilhado pela aplicação (o mesmo que os DAOs usam). */
    static EntityManager entityManager() {
        return EntityManagerSingleton.getInstance();
    }

    /** Conexão JDBC própria, fora do Hibernate: enxerga só o que foi de fato gravado. */
    static Connection jdbc() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, "sa", "");
    }

    // Chamadas HTTP

    static Response postForm(String caminho, Form form, String token) {
        return requisicao(caminho, token)
                .post(Entity.entity(form, MediaType.APPLICATION_FORM_URLENCODED_TYPE));
    }

    static Response get(String caminho, String token) {
        return requisicao(caminho, token).get();
    }

    private static javax.ws.rs.client.Invocation.Builder requisicao(String caminho, String token) {
        javax.ws.rs.client.Invocation.Builder builder = api.path(caminho).request(MediaType.APPLICATION_JSON);
        if (token != null) {
            builder = builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    static JsonObject corpo(Response resposta) {
        return resposta.readEntity(JsonObject.class);
    }
}
