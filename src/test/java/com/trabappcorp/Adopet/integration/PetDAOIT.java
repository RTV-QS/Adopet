package com.trabappcorp.Adopet.integration;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import DAO.PetDAO;
import modelo.Adotante;
import modelo.FiltroAdotante;
import modelo.Pet;
import modelo.Variacao;

/**
 * Casos de teste de integração de PetDAO (CTI-PD-01 a CTI-PD-09).
 *
 * A suíte unitária (CT-PD) confere a estrutura da consulta com dublês da
 * Criteria API; aqui a consulta é executada de verdade: PetDAO, Hibernate e um
 * banco H2 em memória (ver {@link AmbienteIntegracao}). É o que mostra que a
 * troca do JPQL concatenado pela Criteria API (SonarQube java:S2077) manteve o
 * comportamento: o Hibernate traduz as restrições para SQL e o banco filtra.
 *
 * Interfaces exercitadas: PetDAO -> EntityManager (Criteria API) -> Hibernate
 * -> banco, incluindo o JOIN entre Pet e Variacao.
 *
 * Cada caso grava os próprios pets, numa espécie com nome único, e filtra por
 * ela, para não depender da ordem de execução nem dos dados de outras suítes.
 * O adotante só fornece o filtro, então não precisa estar gravado.
 */
class PetDAOIT {

    @BeforeAll
    static void subirAmbiente() throws Exception {
        AmbienteIntegracao.iniciar();
    }

    // Preparação

    private static String especieUnica() {
        return "Especie-IT-" + UUID.randomUUID();
    }

    private static Variacao variacao(String especie, String porte, String raca) {
        Variacao v = new Variacao(raca, porte, especie);
        gravar(v);
        return v;
    }

    private static Pet pet(String nome, Variacao variacao, double peso, double altura, double gastoMensal) {
        Pet p = new Pet(nome, new Date(), peso, altura, null, variacao, gastoMensal, null, "foto.jpg");
        gravar(p);
        return p;
    }

    private static void gravar(Object entidade) {
        EntityManager em = AmbienteIntegracao.entityManager();
        em.getTransaction().begin();
        em.persist(entidade);
        em.getTransaction().commit();
    }

    /** Executa o findPetsFor com o filtro dado e devolve os nomes encontrados. */
    private static Set<String> buscar(String especie, String raca, String porte,
            Double alturaMenor, Double pesoMenor, Double gastoMensalMenor) {
        Adotante adotante = new Adotante();
        adotante.setFiltro(new FiltroAdotante(especie, raca, porte, alturaMenor, pesoMenor, gastoMensalMenor));
        List<Pet> pets = PetDAO.getInstance().findPetsFor(adotante);
        return pets.stream().map(Pet::getNome).collect(Collectors.toSet());
    }

    private static Set<String> nomes(String... nomes) {
        return new HashSet<>(Arrays.asList(nomes));
    }

    // Casos

    @Test
    @DisplayName("CTI-PD-01: filtro vazio devolve todos os pets, de todas as espécies")
    void ctiPd01FiltroVazio() {
        String a = especieUnica();
        String b = especieUnica();
        pet("pd01-a", variacao(a, "Pequeno", "SRD"), 5, 30, 100);
        pet("pd01-b", variacao(b, "Grande", "Labrador"), 30, 60, 400);

        Set<String> encontrados = buscar(null, null, null, null, null, null);

        assertTrue(encontrados.containsAll(nomes("pd01-a", "pd01-b")), encontrados.toString());
    }

    @Test
    @DisplayName("CTI-PD-02: filtro por espécie traz só os pets da espécie (JOIN com Variacao)")
    void ctiPd02Especie() {
        String especie = especieUnica();
        pet("pd02-sim-1", variacao(especie, "Pequeno", "SRD"), 5, 30, 100);
        pet("pd02-sim-2", variacao(especie, "Grande", "SRD"), 25, 70, 300);
        pet("pd02-nao", variacao(especieUnica(), "Pequeno", "SRD"), 5, 30, 100);

        assertEquals(nomes("pd02-sim-1", "pd02-sim-2"), buscar(especie, null, null, null, null, null));
    }

    @Test
    @DisplayName("CTI-PD-03: porte e raça combinados exigem as duas condições")
    void ctiPd03PorteERaca() {
        String especie = especieUnica();
        pet("pd03-ok", variacao(especie, "Pequeno", "Poodle"), 5, 30, 100);
        pet("pd03-so-porte", variacao(especie, "Pequeno", "SRD"), 5, 30, 100);
        pet("pd03-so-raca", variacao(especie, "Grande", "Poodle"), 5, 30, 100);

        assertEquals(nomes("pd03-ok"), buscar(especie, "Poodle", "Pequeno", null, null, null));
    }

    @Test
    @DisplayName("CTI-PD-04: alturaMenor é limite estrito (altura igual ao limite fica de fora)")
    void ctiPd04AlturaLimite() {
        String especie = especieUnica();
        Variacao v = variacao(especie, "Médio", "SRD");
        pet("pd04-abaixo", v, 10, 49.99, 100);
        pet("pd04-igual", v, 10, 50.0, 100);
        pet("pd04-acima", v, 10, 50.01, 100);

        assertEquals(nomes("pd04-abaixo"), buscar(especie, null, null, 50.0, null, null));
    }

    @Test
    @DisplayName("CTI-PD-05: pesoMenor é limite estrito")
    void ctiPd05PesoLimite() {
        String especie = especieUnica();
        Variacao v = variacao(especie, "Médio", "SRD");
        pet("pd05-abaixo", v, 14.99, 40, 100);
        pet("pd05-igual", v, 15.0, 40, 100);
        pet("pd05-acima", v, 15.01, 40, 100);

        assertEquals(nomes("pd05-abaixo"), buscar(especie, null, null, null, 15.0, null));
    }

    @Test
    @DisplayName("CTI-PD-06: gastoMensalMenor é limite estrito")
    void ctiPd06GastoLimite() {
        String especie = especieUnica();
        Variacao v = variacao(especie, "Médio", "SRD");
        pet("pd06-abaixo", v, 10, 40, 199.99);
        pet("pd06-igual", v, 10, 40, 200.0);
        pet("pd06-acima", v, 10, 40, 200.01);

        assertEquals(nomes("pd06-abaixo"), buscar(especie, null, null, null, null, 200.0));
    }

    @Test
    @DisplayName("CTI-PD-07: os seis filtros juntos; cada pet falha em exatamente um deles")
    void ctiPd07SeisFiltros() {
        String especie = especieUnica();
        Variacao certa = variacao(especie, "Pequeno", "SRD");
        pet("pd07-ok", certa, 10, 40, 100);
        pet("pd07-alto", certa, 10, 60, 100);
        pet("pd07-pesado", certa, 20, 40, 100);
        pet("pd07-caro", certa, 10, 40, 300);
        pet("pd07-porte", variacao(especie, "Grande", "SRD"), 10, 40, 100);
        pet("pd07-raca", variacao(especie, "Pequeno", "Poodle"), 10, 40, 100);
        pet("pd07-especie", variacao(especieUnica(), "Pequeno", "SRD"), 10, 40, 100);

        assertEquals(nomes("pd07-ok"), buscar(especie, "SRD", "Pequeno", 50.0, 15.0, 200.0));
    }

    @Test
    @DisplayName("CTI-PD-08: valor com apóstrofo é tratado como dado, sem erro de sintaxe")
    void ctiPd08Apostrofo() {
        String especie = especieUnica();
        pet("pd08-ok", variacao(especie, "Pequeno", "Cão d'água"), 10, 40, 100);
        pet("pd08-nao", variacao(especie, "Pequeno", "Cão d"), 10, 40, 100);

        assertEquals(nomes("pd08-ok"), buscar(especie, "Cão d'água", null, null, null, null));
    }

    @Test
    @DisplayName("CTI-PD-09: tentativa de injeção no filtro não amplia o resultado")
    void ctiPd09Injecao() {
        String especie = especieUnica();
        pet("pd09-a", variacao(especie, "Pequeno", "SRD"), 10, 40, 100);

        // com concatenação, este valor fecharia a aspa e tornaria a condição sempre verdadeira
        Set<String> encontrados = buscar("x' OR '1'='1", null, null, null, null, null);

        assertTrue(encontrados.isEmpty(), encontrados.toString());
    }
}
