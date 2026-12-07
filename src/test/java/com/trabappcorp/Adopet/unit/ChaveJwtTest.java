package com.trabappcorp.Adopet.unit;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

import Utils.ChaveJwt;

/**
 * Casos de teste unitários de ChaveJwt (CT-CJ-01 a CT-CJ-05).
 *
 * A classe nasceu da correção do apontamento BLOCKER do SonarQube sobre o
 * segredo do JWT fixo em AuthenticationResource e em AuthorizeFilter
 * (java:S6437). Estes casos verificam a ordem de resolução do segredo, a
 * recusa de chave curta demais para HS256 e o fato de a chave ser resolvida
 * uma única vez por execução.
 *
 * A chave resolvida fica num campo estático, então cada caso zera esse campo
 * antes de rodar e devolve, ao final, tanto o campo quanto a propriedade de
 * sistema ao estado em que estavam. Sem isso um caso interferiria no outro e
 * nas demais suítes da mesma JVM.
 *
 * Técnicas: partição de equivalência sobre a origem do segredo (propriedade,
 * ausente) e análise de valor limite sobre o tamanho mínimo de 32 bytes.
 */
class ChaveJwtTest {

    /** 32 bytes exatos, o mínimo que HS256 aceita. */
    private static final String SEGREDO_NO_LIMITE = "12345678901234567890123456789012";

    private String propriedadeOriginal;
    private SecretKey chaveOriginal;

    @BeforeEach
    void guardarEstado() throws Exception {
        propriedadeOriginal = System.getProperty(ChaveJwt.PROPRIEDADE);
        chaveOriginal = chaveEmCache();
        limparCache();
    }

    @AfterEach
    void restaurarEstado() throws Exception {
        if (propriedadeOriginal == null) {
            System.clearProperty(ChaveJwt.PROPRIEDADE);
        } else {
            System.setProperty(ChaveJwt.PROPRIEDADE, propriedadeOriginal);
        }
        escreverCache(chaveOriginal);
    }

    private static Field campoDaChave() throws Exception {
        Field campo = ChaveJwt.class.getDeclaredField("chave");
        campo.setAccessible(true);
        return campo;
    }

    private static SecretKey chaveEmCache() throws Exception {
        return (SecretKey) campoDaChave().get(null);
    }

    private static void escreverCache(SecretKey valor) throws Exception {
        campoDaChave().set(null, valor);
    }

    private static void limparCache() throws Exception {
        escreverCache(null);
    }

    @Test
    @DisplayName("CT-CJ-01: segredo vindo da propriedade de sistema")
    void usaOSegredoDaPropriedadeDeSistema() {
        String segredo = "segredo-de-teste-com-mais-de-32-bytes-para-hs256";
        System.setProperty(ChaveJwt.PROPRIEDADE, segredo);

        SecretKey chave = ChaveJwt.get();

        assertNotNull(chave);
        // A chave é derivada do segredo configurado, byte a byte.
        assertArrayEquals(segredo.getBytes(StandardCharsets.UTF_8), chave.getEncoded());
        // O jjwt escolhe a força do HMAC pelo tamanho do segredo, e não um
        // algoritmo fixo: este segredo tem 48 bytes, então sai HmacSHA384.
        assertEquals("HmacSHA384", chave.getAlgorithm());
    }

    @Test
    @DisplayName("CT-CJ-02: segredo com exatamente 32 bytes é aceito (valor limite)")
    void aceitaSegredoNoLimiteMinimo() {
        System.setProperty(ChaveJwt.PROPRIEDADE, SEGREDO_NO_LIMITE);

        SecretKey chave = ChaveJwt.get();

        assertEquals(32, chave.getEncoded().length);
    }

    @Test
    @DisplayName("CT-CJ-03: segredo com 31 bytes é recusado (valor limite)")
    void recusaSegredoAbaixoDoMinimo() {
        String curto = SEGREDO_NO_LIMITE.substring(0, 31);
        System.setProperty(ChaveJwt.PROPRIEDADE, curto);

        IllegalStateException erro = assertThrows(IllegalStateException.class, ChaveJwt::get);

        assertTrue(erro.getMessage().contains("31"),
                "a mensagem deveria dizer quantos bytes foram configurados: " + erro.getMessage());
    }

    @Test
    @DisplayName("CT-CJ-04: propriedade vazia equivale a não configurada")
    void propriedadeVaziaCaiNoCasoSemConfiguracao() {
        System.setProperty(ChaveJwt.PROPRIEDADE, "");

        SecretKey chave = ChaveJwt.get();

        // Sem segredo configurado, a classe gera uma chave aleatória de HS256
        // em vez de recusar, para a aplicação continuar subindo. O aviso em log
        // é o que distingue esse caso do configurado.
        assertNotNull(chave);
        assertEquals("HmacSHA256", chave.getAlgorithm());
        assertEquals(32, chave.getEncoded().length);
    }

    @Test
    @DisplayName("CT-CJ-05: a chave é resolvida uma única vez por execução")
    @DisabledIfEnvironmentVariable(named = "ADOPET_JWT_SECRET", matches = ".+",
            disabledReason = "o caso precisa que a variável de ambiente não esteja definida")
    void resolveAChaveUmaUnicaVez() {
        System.clearProperty(ChaveJwt.PROPRIEDADE);

        SecretKey primeira = ChaveJwt.get();
        SecretKey segunda = ChaveJwt.get();

        // Mesmo no caso aleatório, a segunda chamada devolve a mesma instância:
        // se gerasse outra, todo token emitido antes deixaria de valer.
        assertSame(primeira, segunda);
    }
}
