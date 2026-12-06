package com.trabappcorp.Adopet.integration;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import javax.json.JsonObject;
import javax.json.JsonValue;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.trabappcorp.Adopet.integration.AmbienteIntegracao.corpo;
import static com.trabappcorp.Adopet.integration.AmbienteIntegracao.get;
import static com.trabappcorp.Adopet.integration.AmbienteIntegracao.postForm;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/**
 * Casos de teste de integração de AdotantesResource (CTI-AR-01 a CTI-AR-16).
 *
 * Diferente da suíte unitária (CT-AR), aqui nada é dublê: cada caso faz
 * requisições HTTP reais contra a API publicada em Grizzly, passando por
 * AuthenticationResource (cadastro e login), AuthorizeFilter (JWT), Jersey,
 * AdotantesResource, UsuarioDAO, Hibernate e um banco H2 em memória. Ver
 * {@link AmbienteIntegracao}.
 *
 * Interfaces exercitadas:
 * <ul>
 *   <li>cliente HTTP -> AuthorizeFilter: cabeçalho Authorization e JWT;</li>
 *   <li>AuthorizeFilter -> AdotantesResource: atributo "usuario" na requisição;</li>
 *   <li>AdotantesResource -> UsuarioDAO -> Hibernate -> banco: gravação do filtro,
 *       verificada por uma conexão JDBC separada, que só vê dados confirmados;</li>
 *   <li>AuthenticationResource -> AdotantesResource: o adotante criado no cadastro
 *       já tem um filtro associado (cascade do mapeamento JPA).</li>
 * </ul>
 *
 * Cada caso cadastra os próprios usuários, com login e CPF únicos, para não
 * depender da ordem de execução. Casos que apontam defeito ficam @Disabled
 * com a issue, como na regra de triagem do Plano de Teste, seção 2.3.
 */
class AdotantesResourceIT {

    private static final String FILTRO = "adotantes/filtro";
    private static final String SENHA = "senha123";
    /** Mesmo segredo que a API desta execução usa; ver AmbienteIntegracao. */
    private static final String CHAVE_DA_API = AmbienteIntegracao.segredoJwt();
    private static final AtomicInteger SEQUENCIA = new AtomicInteger();

    @BeforeAll
    static void subirAmbiente() throws Exception {
        AmbienteIntegracao.iniciar();
    }

    // Preparação: cadastro e login pela própria API

    /** Cadastra pela API um usuário do perfil dado e devolve o login gerado. */
    private static String cadastrar(String perfil) {
        int n = SEQUENCIA.incrementAndGet();
        String login = perfil + "-it-" + n;
        Form form = new Form()
                .param("login", login)
                .param("senha", SENHA)
                .param("nome", "Pessoa " + n)
                .param("perfil", perfil)
                .param("cidade", "Rio de Janeiro")
                .param("cpf", String.format("000.000.%03d-00", n))
                .param("dataNascimento", "1990-05-10T00:00:00Z");
        try (Response resposta = postForm("auth/register", form, null)) {
            assertEquals(200, resposta.getStatus(), "pré-condição: cadastro de " + login);
        }
        return login;
    }

    private static String login(String login) {
        Response resposta = postForm("auth/login",
                new Form().param("login", login).param("senha", SENHA), null);
        assertEquals(200, resposta.getStatus(), "pré-condição: login de " + login);
        return corpo(resposta).getString("token");
    }

    private static String adotanteAutenticado() {
        return login(cadastrar("adotante"));
    }

    private static Response atualizar(String token, Form form) {
        return postForm(FILTRO, form, token);
    }

    private static JsonObject filtroViaApi(String token) {
        Response resposta = get(FILTRO, token);
        assertEquals(200, resposta.getStatus());
        return corpo(resposta).getJsonObject("filtroAdotante");
    }

    /** Lê o filtro direto do banco, por JDBC, fora do EntityManager da aplicação. */
    private static Map<String, Object> filtroNoBanco(String login) throws Exception {
        String sql = "SELECT f.* FROM filtros_adotante f"
                + " JOIN adotantes a ON a.id_filtro = f.id"
                + " JOIN usuarios u ON u.id = a.id"
                + " WHERE u.login = ?";
        try (Connection c = AmbienteIntegracao.jdbc();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "o adotante " + login + " deveria ter um filtro gravado");
                Map<String, Object> linha = new HashMap<>();
                for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    linha.put(rs.getMetaData().getColumnLabel(i).toLowerCase(), rs.getObject(i));
                }
                assertFalse(rs.next(), "o adotante deveria ter um único filtro");
                return linha;
            }
        }
    }

    private static String tokenPara(String subject, String chave) {
        return Jwts.builder()
                .setSubject(subject)
                .setIssuer("my_app")
                .setIssuedAt(new Date())
                .signWith(Keys.hmacShaKeyFor(chave.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();
    }

    // Fluxo principal

    @Test
    @DisplayName("CTI-AR-01: adotante recém-cadastrado consulta o filtro vazio criado no cadastro")
    void ctiAr01FiltroCriadoNoCadastro() throws Exception {
        String login = cadastrar("adotante");
        JsonObject filtro = filtroViaApi(login(login));

        assertFalse(filtro.isNull("id"), "o filtro deveria ter sido gravado junto com o adotante");
        for (String campo : new String[]{"alturaMenor", "gastoMensalMenor", "pesoMenor", "porte", "raca", "especie"}) {
            assertEquals(JsonValue.NULL, filtro.get(campo), campo);
        }
        assertEquals(filtro.getJsonNumber("id").longValue(),
                ((Number) filtroNoBanco(login).get("id")).longValue(),
                "a API deve devolver o filtro associado ao adotante no banco");
    }

    @Test
    @DisplayName("CTI-AR-02: atualização completa é gravada no banco e devolvida pelo GET")
    void ctiAr02AtualizacaoCompletaPersistida() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);

        Response resposta = atualizar(token, new Form()
                .param("raca", "Poodle").param("especie", "Cachorro").param("porte", "Pequeno")
                .param("alturaMenor", "40.5").param("gastoMensalMenor", "300").param("pesoMenor", "12.25"));

        assertEquals(200, resposta.getStatus());
        assertEquals("Filtro atualizado com sucesso", corpo(resposta).getString("mensagem"));

        Map<String, Object> banco = filtroNoBanco(login);
        assertEquals("Poodle", banco.get("raca"));
        assertEquals("Cachorro", banco.get("especie"));
        assertEquals("Pequeno", banco.get("porte"));
        assertEquals(40.5, banco.get("alturamenor"));
        assertEquals(300.0, banco.get("gastomensalmenor"));
        assertEquals(12.25, banco.get("pesomenor"));

        JsonObject api = filtroViaApi(token);
        assertEquals("Poodle", api.getString("raca"));
        assertEquals("Cachorro", api.getString("especie"));
        assertEquals("Pequeno", api.getString("porte"));
        assertEquals(40.5, api.getJsonNumber("alturaMenor").doubleValue());
        assertEquals(300.0, api.getJsonNumber("gastoMensalMenor").doubleValue());
        assertEquals(12.25, api.getJsonNumber("pesoMenor").doubleValue());
    }

    @Test
    @DisplayName("CTI-AR-03: atualização parcial preserva no banco os campos não enviados")
    void ctiAr03AtualizacaoParcialPreservaDemais() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);
        atualizar(token, new Form().param("raca", "Poodle").param("pesoMenor", "10")).close();

        Response resposta = atualizar(token, new Form().param("especie", "Cachorro"));

        assertEquals(200, resposta.getStatus());
        Map<String, Object> banco = filtroNoBanco(login);
        assertEquals("Cachorro", banco.get("especie"));
        assertEquals("Poodle", banco.get("raca"));
        assertEquals(10.0, banco.get("pesomenor"));
    }

    @Test
    @DisplayName("CTI-AR-04: o valor \"null\" limpa o campo no banco")
    void ctiAr04SentinelaNullLimpaCampo() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);
        atualizar(token, new Form().param("raca", "Poodle").param("alturaMenor", "50")).close();

        Response resposta = atualizar(token, new Form().param("raca", "null").param("alturaMenor", "null"));

        assertEquals(200, resposta.getStatus());
        Map<String, Object> banco = filtroNoBanco(login);
        assertEquals(null, banco.get("raca"));
        assertEquals(null, banco.get("alturamenor"));
        JsonObject api = filtroViaApi(token);
        assertEquals(JsonValue.NULL, api.get("raca"));
        assertEquals(JsonValue.NULL, api.get("alturaMenor"));
    }

    @Test
    @DisplayName("CTI-AR-15: o valor \"null\" limpa especie, porte, gastoMensalMenor e pesoMenor no banco")
    void ctiAr15SentinelaNullLimpaDemaisCampos() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);
        atualizar(token, new Form()
                .param("especie", "Cachorro").param("porte", "Pequeno")
                .param("gastoMensalMenor", "300").param("pesoMenor", "12.25")).close();

        Response resposta = atualizar(token, new Form()
                .param("especie", "null").param("porte", "null")
                .param("gastoMensalMenor", "null").param("pesoMenor", "null"));

        assertEquals(200, resposta.getStatus());
        Map<String, Object> banco = filtroNoBanco(login);
        JsonObject api = filtroViaApi(token);
        for (String campo : new String[]{"especie", "porte", "gastoMensalMenor", "pesoMenor"}) {
            assertEquals(null, banco.get(campo.toLowerCase()), campo + " no banco");
            assertEquals(JsonValue.NULL, api.get(campo), campo + " no GET");
        }
    }

    @Test
    @DisplayName("CTI-AR-05: filtro gravado sobrevive ao descarte do cache do EntityManager")
    void ctiAr05FiltroRelidoDoBanco() {
        String token = adotanteAutenticado();
        atualizar(token, new Form().param("porte", "Grande").param("gastoMensalMenor", "150")).close();

        // Descarta as entidades gerenciadas: o próximo GET recarrega o adotante do banco.
        AmbienteIntegracao.entityManager().clear();

        JsonObject api = filtroViaApi(token);
        assertEquals("Grande", api.getString("porte"));
        assertEquals(150.0, api.getJsonNumber("gastoMensalMenor").doubleValue());
    }

    @Test
    @DisplayName("CTI-AR-06: a atualização de um adotante não altera o filtro de outro")
    void ctiAr06IsolamentoEntreAdotantes() throws Exception {
        String loginA = cadastrar("adotante");
        String loginB = cadastrar("adotante");
        String tokenB = login(loginB);
        atualizar(tokenB, new Form().param("raca", "Vira-lata")).close();

        atualizar(login(loginA), new Form().param("raca", "Poodle")).close();

        assertEquals("Vira-lata", filtroNoBanco(loginB).get("raca"));
        assertEquals("Vira-lata", filtroViaApi(tokenB).getString("raca"));
        assertEquals("Poodle", filtroNoBanco(loginA).get("raca"));
    }

    // Requisições rejeitadas

    @Test
    @DisplayName("CTI-AR-07: valor numérico inválido devolve 400 e não grava nada")
    void ctiAr07NumeroInvalidoNaoGrava() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);

        Response resposta = atualizar(token, new Form().param("pesoMenor", "abc"));

        assertEquals(400, resposta.getStatus());
        assertEquals("O campo pesoMenor não é um número válido", corpo(resposta).getString("mensagem"));
        assertEquals(null, filtroNoBanco(login).get("pesomenor"));
    }

    @Test
    @Disabled("Adopet#25: requisição rejeitada deixa alteração pendente no EntityManager compartilhado, gravada pelo commit de outro usuário")
    @DisplayName("CTI-AR-08: requisição rejeitada não altera o filtro visto pela API nem o gravado depois")
    void ctiAr08RequisicaoRejeitadaNaoVaza() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);

        try (Response rejeitada = atualizar(token, new Form().param("raca", "Poodle").param("pesoMenor", "abc"))) {
            assertEquals(400, rejeitada.getStatus());
        }

        // Oráculo: o domínio. A requisição foi rejeitada, então nada dela deve valer.
        assertEquals(JsonValue.NULL, filtroViaApi(token).get("raca"),
                "o GET seguinte não deveria ver a raça da requisição rejeitada");

        // Qualquer commit posterior no EntityManager compartilhado, mesmo de outro usuário,
        // não deveria levar ao banco a alteração da requisição rejeitada.
        atualizar(adotanteAutenticado(), new Form().param("porte", "Médio")).close();
        assertEquals(null, filtroNoBanco(login).get("raca"),
                "a raça da requisição rejeitada não deveria chegar ao banco");
    }

    @Test
    @Disabled("Adopet#24: updateFiltro devolve 500 quando o texto excede a coluna do banco")
    @DisplayName("CTI-AR-16: texto maior que a coluna do banco é rejeitado com 400 e não é gravado")
    void ctiAr16TextoMaiorQueAColunaRejeitado() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);
        String racaLonga = new String(new char[256]).replace('\0', 'a');

        try {
            Response resposta = atualizar(token, new Form().param("raca", racaLonga));

            assertEquals(400, resposta.getStatus(),
                    "entrada inválida deveria ser rejeitada como erro do cliente, não como erro interno");
            assertEquals(null, filtroNoBanco(login).get("raca"));
            assertEquals(JsonValue.NULL, filtroViaApi(token).get("raca"),
                    "o GET seguinte não deveria ver a raça rejeitada");
        } finally {
            // A falha no commit deixa a entidade alterada no EntityManager compartilhado
            // (ver Adopet#25): descarta para não contaminar os demais casos.
            AmbienteIntegracao.entityManager().clear();
        }
    }

    @Test
    @Disabled("Adopet#3: updateFiltro aceita NaN como valor numérico")
    @DisplayName("CTI-AR-09: NaN é rejeitado com 400 e não chega ao banco")
    void ctiAr09NaNRejeitado() throws Exception {
        String login = cadastrar("adotante");
        String token = login(login);

        Response resposta = atualizar(token, new Form().param("alturaMenor", "NaN"));

        assertEquals(400, resposta.getStatus());
        assertEquals(null, filtroNoBanco(login).get("alturamenor"));
        assertEquals(200, get(FILTRO, token).getStatus(), "o GET não deveria quebrar depois");
    }

    // Autenticação e autorização (AuthorizeFilter -> AdotantesResource)

    @Test
    @DisplayName("CTI-AR-10: sem cabeçalho Authorization o filtro barra GET e POST com 401")
    void ctiAr10SemToken() {
        Response getSemToken = get(FILTRO, null);
        assertEquals(401, getSemToken.getStatus());
        assertEquals("Token de autenticação ausente", corpo(getSemToken).getString("message"));

        try (Response postSemToken = atualizar(null, new Form().param("raca", "Poodle"))) {
            assertEquals(401, postSemToken.getStatus());
        }
    }

    @Test
    @DisplayName("CTI-AR-11: token malformado devolve 401 \"Token inválido\"")
    void ctiAr11TokenMalformado() {
        Response resposta = get(FILTRO, "isto.nao.e-um-jwt");

        assertEquals(401, resposta.getStatus());
        assertEquals("Token inválido", corpo(resposta).getString("message"));
    }

    @Test
    @DisplayName("CTI-AR-12: token válido de login inexistente devolve 401")
    void ctiAr12TokenDeUsuarioInexistente() {
        Response resposta = get(FILTRO, tokenPara("ninguem-cadastrado", CHAVE_DA_API));

        assertEquals(401, resposta.getStatus());
        assertEquals("Token sem correspondencia válida", corpo(resposta).getString("message"));
    }

    @Test
    @Disabled("Adopet#23: AuthorizeFilter devolve 500 para JWT com assinatura inválida")
    @DisplayName("CTI-AR-13: token assinado com outra chave devolve 401")
    void ctiAr13TokenComAssinaturaInvalida() {
        String outraChave = "uma-chave-qualquer-com-mais-de-trinta-e-dois-bytes-de-tamanho!!";
        String login = cadastrar("adotante");

        Response resposta = get(FILTRO, tokenPara(login, outraChave));

        assertEquals(401, resposta.getStatus());
    }

    @Test
    @DisplayName("CTI-AR-14: doador autenticado recebe 401 e o banco não é alterado")
    void ctiAr14DoadorNaoAcessaFiltro() throws Exception {
        String token = login(cadastrar("doador"));

        Response consulta = get(FILTRO, token);
        assertEquals(401, consulta.getStatus());
        assertEquals("Usuário autenticado não é um adotante", corpo(consulta).getString("mensagem"));

        long filtrosAntes = contarFiltros();
        Response atualizacao = atualizar(token, new Form().param("raca", "Poodle"));
        assertEquals(401, atualizacao.getStatus());
        assertEquals("Usuário autenticado não é um adotante", corpo(atualizacao).getString("mensagem"));
        assertEquals(filtrosAntes, contarFiltros());
    }

    private static long contarFiltros() throws Exception {
        try (Connection c = AmbienteIntegracao.jdbc();
             ResultSet rs = c.createStatement().executeQuery("SELECT COUNT(*) FROM filtros_adotante")) {
            assertTrue(rs.next());
            return rs.getLong(1);
        }
    }
}
