package com.trabappcorp.Adopet.unidade;

import com.trabappcorp.Adopet.AdotantesResource;

import javax.json.JsonObject;
import javax.persistence.PersistenceException;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import DAO.UsuarioDAO;
import modelo.Adotante;
import modelo.Doador;
import modelo.FiltroAdotante;
import modelo.Usuario;

/**
 * Casos de teste unitários da classe AdotantesResource (CT-AR-01 a CT-AR-36).
 *
 * Complexidade ciclomática da classe sob teste: 21 (updateFiltro = 16, getFiltro = 5),
 * medida com a ferramenta lizard. Escopo e divisão estão no Plano de Teste, seção 1.1.
 *
 * Isolamento: todas as dependências da classe sob teste são dublês do Mockito.
 * <ul>
 *   <li>HttpServletRequest: mock injetado com @InjectMocks no campo @Context.</li>
 *   <li>UsuarioDAO: mockStatic de getInstance, sem o qual o construtor de JpaDAO
 *       abriria um EntityManager real. O singleton só é stubado nos casos que
 *       chegam ao persist; nos demais, o teste verifica que ele nem foi acessado.</li>
 *   <li>Adotante e FiltroAdotante: mocks, para que a verificação seja feita sobre
 *       as chamadas aos setters (qual campo foi alterado, com que valor, e quais
 *       não foram tocados) em vez de só comparar o estado final.</li>
 * </ul>
 * A extensão roda em modo estrito (STRICT_STUBS, padrão do MockitoExtension):
 * um stub não usado faz o teste falhar, então cada caso declara só o que exercita.
 * A exceção é o stub de UsuarioDAO.getInstance (ver setUp).
 *
 * Técnicas de projeto dos casos: partição de equivalência e análise de valor limite.
 * O oráculo de cada caso está declarado na planilha CT-AR e, quando é o domínio e o
 * sistema discorda, o teste fica com @Disabled apontando a issue, conforme a regra
 * de triagem do Plano de Teste, seção 2.3.
 */
@ExtendWith(MockitoExtension.class)
class AdotantesResourceTest {

    private static final String NAO_ADOTANTE = "Usuário autenticado não é um adotante";

    @Mock
    HttpServletRequest servletRequest;

    @Mock
    UsuarioDAO usuarioDAO;

    @Mock
    Adotante adotante;

    @Mock
    FiltroAdotante filtro;

    @InjectMocks
    AdotantesResource resource;

    MockedStatic<UsuarioDAO> usuarioStatic;

    @BeforeEach
    void setUp() {
        // Leniente só no stub do singleton: nos casos @Disabled o DAO precisa estar
        // disponível para reproduzir o defeito, e deixa de ser usado quando ele for
        // corrigido. O acesso ao banco é sempre conferido explicitamente.
        usuarioStatic = mockStatic(UsuarioDAO.class,
                withSettings().strictness(Strictness.LENIENT));
    }

    @AfterEach
    void tearDown() {
        usuarioStatic.close();
    }

    // Preparação dos dublês

    private void autenticar(Usuario usuario) {
        when(servletRequest.getAttribute("usuario")).thenReturn(usuario);
    }

    /** Adotante autenticado com o filtro mockado. */
    private void autenticarAdotante() {
        autenticar(adotante);
        when(adotante.getPerfil()).thenReturn("adotante");
        when(adotante.getFiltro()).thenReturn(filtro);
    }

    private void daoDisponivel() {
        usuarioStatic.when(UsuarioDAO::getInstance).thenReturn(usuarioDAO);
    }

    private Doador doadorComPerfil(String perfil) {
        Doador doador = mock(Doador.class);
        when(doador.getPerfil()).thenReturn(perfil);
        return doador;
    }

    private static String mensagem(Response response) {
        return ((JsonObject) response.getEntity()).getString("mensagem");
    }

    /** A requisição foi rejeitada antes de qualquer acesso ao banco. */
    private void assertBancoNaoAcessado() {
        usuarioStatic.verifyNoInteractions();
        verifyNoInteractions(usuarioDAO);
    }

    /** O filtro foi gravado uma única vez, com o próprio usuário autenticado. */
    private void assertPersistiuAdotante() {
        verify(usuarioDAO).persist(adotante);
        verifyNoMoreInteractions(usuarioDAO);
    }

    // Testes unitários para o método updateFiltro

    @Test
    @DisplayName("CT-AR-01: Usuário não adotante")
    void updateFiltroRejeitaNaoAdotante() {
        autenticar(doadorComPerfil("doador"));

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(401, response.getStatus());
        assertEquals(NAO_ADOTANTE, mensagem(response));
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-02: Texto válido")
    void updateFiltroAtualizaCampoDeTextoValido() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(200, response.getStatus());
        assertEquals("Filtro atualizado com sucesso", mensagem(response));
        verify(filtro).setRaca("Poodle");
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-03: Sentinela de limpeza (texto)")
    void updateFiltroLimpaCampoDeTexto() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, "null", null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setRaca(null);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-04: Campo ausente")
    void updateFiltroComCampoAusente() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, null, null, null);

        assertEquals(200, response.getStatus());
        verifyNoInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-05: Campo vazio")
    void updateFiltroComCampoVazio() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, "", null, null);

        assertEquals(200, response.getStatus());
        verifyNoInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-06: Número válido")
    void updateFiltroAtualizaNumeroValido() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro("12.5", null, null, null, null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setAlturaMenor(12.5);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-07: Sentinela de limpeza (número)")
    void updateFiltroLimpaCampoNumerico() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, "null", null, null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setPesoMenor(null);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-08: Número inválido")
    void updateFiltroRejeitaNumeroInvalido() {
        autenticarAdotante();

        Response response = resource.updateFiltro(null, "abc", null, null, null, null);

        assertEquals(400, response.getStatus());
        assertEquals("O campo gastoMensalMenor não é um número válido", mensagem(response));
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-09: Formato decimal brasileiro")
    void updateFiltroRejeitaVirgulaDecimal() {
        autenticarAdotante();

        Response response = resource.updateFiltro("12,5", null, null, null, null, null);

        assertEquals(400, response.getStatus());
        assertEquals("O campo alturaMenor não é um número válido", mensagem(response));
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-10: Zero")
    void updateFiltroAceitaZero() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, "0", null, null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setPesoMenor(0.0);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-11: Negativo")
    @Disabled("Defeito conhecido: RTV-QS/Adopet#2 (BUG-AD-01)")
    void updateFiltroRejeitaNegativo() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, "-5", null, null, null);

        assertEquals(400, response.getStatus());
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-12: Não numérico especial")
    @Disabled("Defeito conhecido: RTV-QS/Adopet#3 (BUG-AD-02)")
    void updateFiltroRejeitaNaN() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, "NaN", null, null, null);

        assertEquals(400, response.getStatus());
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-13: Variação do sentinela")
    void updateFiltroTrataSentinelaMaiusculoComoTexto() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, "NULL", null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setRaca("NULL");
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-14: Combinação de campos")
    void updateFiltroAtualizaTodosOsCampos() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro("12.5", "200.0", "10.0",
                "Poodle", "pequeno", "cachorro");

        assertEquals(200, response.getStatus());
        verify(filtro).setAlturaMenor(12.5);
        verify(filtro).setGastoMensalMenor(200.0);
        verify(filtro).setPesoMenor(10.0);
        verify(filtro).setRaca("Poodle");
        verify(filtro).setPorte("pequeno");
        verify(filtro).setEspecie("cachorro");
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-15: Atomicidade da atualização")
    @Disabled("Defeito conhecido: RTV-QS/Adopet#4 (BUG-AD-03)")
    void updateFiltroNaoAlteraNadaQuandoUmCampoEInvalido() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, "abc", "Poodle", null, null);

        assertEquals(400, response.getStatus());
        verify(filtro, never()).setRaca(any());
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-16: Falha de dependência")
    void updateFiltroRetornaErroInternoQuandoPersistFalha() {
        autenticarAdotante();
        daoDisponivel();
        doThrow(new PersistenceException("database unavailable"))
                .when(usuarioDAO).persist(any());

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-22: Sentinela de limpeza em todos os campos")
    void updateFiltroLimpaTodosOsCampos() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro("null", "null", "null",
                "null", "null", "null");

        assertEquals(200, response.getStatus());
        verify(filtro).setAlturaMenor(null);
        verify(filtro).setGastoMensalMenor(null);
        verify(filtro).setPesoMenor(null);
        verify(filtro).setRaca(null);
        verify(filtro).setPorte(null);
        verify(filtro).setEspecie(null);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-23: Requisição vazia")
    void updateFiltroSemCamposMantemTudo() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, null, null, null, null, null);

        assertEquals(200, response.getStatus());
        verifyNoInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-24: Número inválido (peso)")
    void updateFiltroRejeitaPesoInvalido() {
        autenticarAdotante();

        Response response = resource.updateFiltro(null, null, "abc", null, null, null);

        assertEquals(400, response.getStatus());
        assertEquals("O campo pesoMenor não é um número válido", mensagem(response));
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-25: Número inválido (altura)")
    void updateFiltroRejeitaAlturaInvalida() {
        autenticarAdotante();

        Response response = resource.updateFiltro("abc", null, null, null, null, null);

        assertEquals(400, response.getStatus());
        assertEquals("O campo alturaMenor não é um número válido", mensagem(response));
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-26: Perfil em caixa diferente")
    void updateFiltroRejeitaPerfilComCaixaDiferente() {
        autenticar(adotante);
        when(adotante.getPerfil()).thenReturn("Adotante");

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(401, response.getStatus());
        assertEquals(NAO_ADOTANTE, mensagem(response));
        verify(adotante, never()).getFiltro();
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-27: Perfil adotante em usuário de outro tipo")
    void updateFiltroComPerfilIncoerenteComOTipo() {
        autenticar(doadorComPerfil("adotante"));

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-28: Requisição sem usuário")
    void updateFiltroSemUsuarioRetornaErroInterno() {
        autenticar(null);

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-29: Falha ao obter o DAO")
    void updateFiltroRetornaErroInternoQuandoDaoIndisponivel() {
        autenticarAdotante();
        usuarioStatic.when(UsuarioDAO::getInstance)
                .thenThrow(new PersistenceException("Communications link failure"));

        Response response = resource.updateFiltro(null, null, null, "Poodle", null, null);

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
        usuarioStatic.verify(UsuarioDAO::getInstance);
        verifyNoInteractions(usuarioDAO);
    }

    @Test
    @DisplayName("CT-AR-30: Persistência do usuário autenticado após as alterações")
    void updateFiltroPersisteOUsuarioDaRequisicaoDepoisDeAlterarOFiltro() {
        autenticarAdotante();
        daoDisponivel();
        ArgumentCaptor<Usuario> persistido = ArgumentCaptor.forClass(Usuario.class);

        resource.updateFiltro(null, null, "8", "Poodle", null, null);

        InOrder ordem = inOrder(filtro, usuarioDAO);
        ordem.verify(filtro).setRaca("Poodle");
        ordem.verify(filtro).setPesoMenor(8.0);
        ordem.verify(usuarioDAO).persist(persistido.capture());
        ordem.verifyNoMoreInteractions();
        assertSame(adotante, persistido.getValue());
        verify(servletRequest).getAttribute("usuario");
        verifyNoMoreInteractions(servletRequest);
    }

    @Test
    @DisplayName("CT-AR-31: Notação científica")
    void updateFiltroAceitaNotacaoCientifica() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, "1e2", null, null, null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setGastoMensalMenor(100.0);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-32: Número com espaços nas bordas")
    void updateFiltroAceitaNumeroComEspacos() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(" 12.5 ", null, null, null, null, null);

        assertEquals(200, response.getStatus());
        verify(filtro).setAlturaMenor(12.5);
        verifyNoMoreInteractions(filtro);
        assertPersistiuAdotante();
    }

    @Test
    @DisplayName("CT-AR-33: Infinito")
    @Disabled("Defeito conhecido: RTV-QS/Adopet#3 (BUG-AD-02), variante Infinity")
    void updateFiltroRejeitaInfinito() {
        autenticarAdotante();
        daoDisponivel();

        Response response = resource.updateFiltro(null, "Infinity", null, null, null, null);

        assertEquals(400, response.getStatus());
        verifyNoInteractions(filtro);
        assertBancoNaoAcessado();
    }

    // Testes unitários para o método getFiltro

    @Test
    @DisplayName("CT-AR-17: Usuário não adotante")
    void getFiltroRejeitaNaoAdotante() {
        autenticar(doadorComPerfil("doador"));

        Response response = resource.getFiltro();

        assertEquals(401, response.getStatus());
        assertEquals(NAO_ADOTANTE, mensagem(response));
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-18: Filtro preenchido")
    void getFiltroRetornaValoresDoFiltro() {
        autenticar(adotante);
        when(adotante.getPerfil()).thenReturn("adotante");
        when(adotante.getFiltro()).thenReturn(new FiltroAdotante(
                null, "Poodle", null, 12.5, null, null));

        Response response = resource.getFiltro();

        assertEquals(200, response.getStatus());
        JsonObject filtroJson = ((JsonObject) response.getEntity()).getJsonObject("filtroAdotante");
        assertEquals("Poodle", filtroJson.getString("raca"));
        assertEquals(12.5, filtroJson.getJsonNumber("alturaMenor").doubleValue(), 0.0001);
        assertTrue(filtroJson.isNull("pesoMenor"));
    }

    @Test
    @DisplayName("CT-AR-19: Filtro nulo")
    void getFiltroComFiltroNuloRetornaCamposVazios() {
        autenticar(adotante);
        when(adotante.getPerfil()).thenReturn("adotante");
        when(adotante.getFiltro()).thenReturn(null);

        Response response = resource.getFiltro();

        assertEquals(200, response.getStatus());
        JsonObject filtroJson = ((JsonObject) response.getEntity()).getJsonObject("filtroAdotante");
        for (String campo : new String[]{"id", "alturaMenor", "gastoMensalMenor",
                "pesoMenor", "porte", "raca", "especie"}) {
            assertTrue(filtroJson.isNull(campo), campo);
        }
    }

    @Test
    @DisplayName("CT-AR-20: Encadeamento com CT-AR-12")
    @Disabled("Defeito conhecido: RTV-QS/Adopet#5 (BUG-AD-04)")
    void getFiltroComPesoNaN() {
        autenticar(adotante);
        when(adotante.getPerfil()).thenReturn("adotante");
        when(adotante.getFiltro()).thenReturn(new FiltroAdotante(
                null, null, null, null, Double.NaN, null));

        Response response = resource.getFiltro();

        assertEquals(200, response.getStatus());
    }

    @Test
    @DisplayName("CT-AR-21: Falha inesperada")
    void getFiltroSemUsuarioRetornaErroInterno() {
        autenticar(null);

        Response response = resource.getFiltro();

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
    }

    @Test
    @DisplayName("CT-AR-34: Filtro completo")
    void getFiltroSerializaTodosOsCampos() {
        autenticarAdotante();
        when(filtro.getId()).thenReturn(7L);
        when(filtro.getAlturaMenor()).thenReturn(50.0);
        when(filtro.getGastoMensalMenor()).thenReturn(300.0);
        when(filtro.getPesoMenor()).thenReturn(20.0);
        when(filtro.getPorte()).thenReturn("medio");
        when(filtro.getRaca()).thenReturn("Vira-lata");
        when(filtro.getEspecie()).thenReturn("cachorro");

        Response response = resource.getFiltro();

        assertEquals(200, response.getStatus());
        JsonObject filtroJson = ((JsonObject) response.getEntity()).getJsonObject("filtroAdotante");
        assertEquals(7, filtroJson.size());
        assertEquals(7L, filtroJson.getJsonNumber("id").longValue());
        assertEquals(50.0, filtroJson.getJsonNumber("alturaMenor").doubleValue(), 0.0001);
        assertEquals(300.0, filtroJson.getJsonNumber("gastoMensalMenor").doubleValue(), 0.0001);
        assertEquals(20.0, filtroJson.getJsonNumber("pesoMenor").doubleValue(), 0.0001);
        assertEquals("medio", filtroJson.getString("porte"));
        assertEquals("Vira-lata", filtroJson.getString("raca"));
        assertEquals("cachorro", filtroJson.getString("especie"));
    }

    @Test
    @DisplayName("CT-AR-35: Consulta somente leitura")
    void getFiltroNaoAlteraOFiltroNemAcessaOBanco() {
        autenticarAdotante();

        resource.getFiltro();

        verify(filtro).getId();
        verify(filtro).getAlturaMenor();
        verify(filtro).getGastoMensalMenor();
        verify(filtro).getPesoMenor();
        verify(filtro).getPorte();
        verify(filtro).getRaca();
        verify(filtro).getEspecie();
        verifyNoMoreInteractions(filtro);
        verify(adotante, never()).setFiltro(any());
        assertBancoNaoAcessado();
    }

    @Test
    @DisplayName("CT-AR-36: Perfil adotante em usuário de outro tipo")
    void getFiltroComPerfilIncoerenteComOTipo() {
        autenticar(doadorComPerfil("adotante"));

        Response response = resource.getFiltro();

        assertEquals(500, response.getStatus());
        assertEquals("Erro interno", mensagem(response));
    }
}
