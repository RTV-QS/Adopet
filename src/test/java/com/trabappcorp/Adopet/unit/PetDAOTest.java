package com.trabappcorp.Adopet.unit;

import DAO.PetDAO;

import JPA.EntityManagerSingleton;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import modelo.Adotante;
import modelo.FiltroAdotante;
import modelo.Pet;
import modelo.Variacao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Casos de teste unitários da classe PetDAO (CT-PD): 86 execuções.
 *
 * Complexidade ciclomática da classe sob teste: 17 (findPetsFor = 14),
 * medida com lizard e registrada no Plano de Teste, seção 1.1.
 *
 * Entrega 2: o findPetsFor deixou de concatenar JPQL (SonarQube java:S2077) e
 * passou a montar a consulta com a Criteria API. A suíte acompanhou a mudança:
 * o oráculo deixou de ser o texto do JPQL e passou a ser a estrutura da
 * consulta, ou seja, quais restrições foram criadas, sobre qual atributo, com
 * qual operador, em que ordem, e quais valores foram vinculados como parâmetro.
 *
 * Técnica de isolamento: mockStatic de EntityManagerSingleton evita a abertura
 * de um EntityManager real no construtor de JpaDAO. EntityManager,
 * CriteriaBuilder, CriteriaQuery, Root, Join, Path, ParameterExpression,
 * Predicate e TypedQuery são dublês do Mockito. Cada caso instancia um PetDAO
 * pelo construtor privado, via reflexão, sem compartilhar o singleton; os
 * casos do singleton (CT-PD-S01 e S02) zeram o campo estático antes e depois.
 *
 * Técnicas de projeto: partição de equivalência para as 64 combinações dos
 * seis filtros opcionais (CT-PD-C0 a C63); valores próximos de zero e entradas
 * textuais para 18 casos adicionais (CT-PD-L); lista vazia e falha da
 * dependência (CT-PD-R01, R02); critério todas-arestas para o getInstance
 * (CT-PD-S01, S02). A filtragem em banco real fica com o PetDAOIT (CTI-PD).
 */
class PetDAOTest {

    /** Atributo consultado por cada filtro, na ordem em que o findPetsFor os lê. */
    private static final String[] ATRIBUTOS = {"altura", "gastoMensal", "peso", "especie", "porte", "raca"};
    /** Nome do parâmetro vinculado a cada filtro. */
    private static final String[] PARAMETROS = {"alturaMenor", "gastoMensalMenor", "pesoMenor", "especie", "porte", "raca"};
    private static final Object[] VALORES = {50.0, 200.0, 15.0, "Cachorro", "Pequeno", "SRD"};

    /** Os três primeiros filtros são numéricos (lessThan sobre o Pet); os outros, texto (equal sobre a Variacao). */
    private static boolean numerico(int i) {
        return i < 3;
    }

    // Dublês de uma execução do findPetsFor

    private EntityManager em;
    private CriteriaBuilder cb;
    private CriteriaQuery<Pet> criteria;
    private Root<Pet> root;
    private Join<Pet, Variacao> join;
    private TypedQuery<Pet> query;
    private final List<Path<Object>> paths = new ArrayList<>();
    private final List<ParameterExpression<Object>> params = new ArrayList<>();
    private final List<Predicate> predicados = new ArrayList<>();

    @SuppressWarnings("unchecked")
    @BeforeEach
    void montarDubles() {
        em = mock(EntityManager.class);
        cb = mock(CriteriaBuilder.class);
        criteria = mock(CriteriaQuery.class);
        root = mock(Root.class);
        join = mock(Join.class);
        query = mock(TypedQuery.class);

        when(em.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Pet.class)).thenReturn(criteria);
        when(criteria.from(Pet.class)).thenReturn(root);
        doReturn(join).when(root).join("variacao");
        when(em.createQuery(criteria)).thenReturn(query);

        for (int i = 0; i < 6; i++) {
            Path<Object> path = mock(Path.class, "path:" + ATRIBUTOS[i]);
            ParameterExpression<Object> param = mock(ParameterExpression.class, "param:" + PARAMETROS[i]);
            Predicate predicado = mock(Predicate.class, "predicado:" + ATRIBUTOS[i]);
            paths.add(path);
            params.add(param);
            predicados.add(predicado);

            Class<?> tipo = numerico(i) ? Double.class : String.class;
            doReturn(param).when(cb).parameter(tipo, PARAMETROS[i]);
            if (numerico(i)) {
                doReturn(path).when(root).get(ATRIBUTOS[i]);
                doReturn(predicado).when(cb).lessThan(any(javax.persistence.criteria.Expression.class), same((javax.persistence.criteria.Expression) param));
            } else {
                doReturn(path).when(join).get(ATRIBUTOS[i]);
                doReturn(predicado).when(cb).equal(path, param);
            }
        }
    }

    @AfterEach
    void zerarSingleton() throws Exception {
        singleton(null);
    }

    static Stream<Integer> combinations() {
        return IntStream.range(0, 64).boxed();
    }

    @ParameterizedTest(name = "CT-PD-C{0}: combinação dos seis filtros")
    @MethodSource("combinations")
    void queryAndParametersForEveryCombination(int mask) throws Exception {
        Object[] values = new Object[6];
        for (int i = 0; i < 6; i++) {
            if ((mask & (1 << i)) != 0) {
                values[i] = VALORES[i];
            }
        }
        exercise(values, Arrays.asList(new Pet(), new Pet()));
    }

    static Stream<Arguments> boundaries() {
        return IntStream.range(0, 6).boxed().flatMap(i -> {
            Object[] samples = numerico(i) ? new Object[]{-0.01, 0.0, 0.01} : new Object[]{"", " ", "d'agua"};
            return Arrays.stream(samples).map(value -> Arguments.of(i, value));
        });
    }

    @ParameterizedTest(name = "CT-PD-L: campo {0}, valor [{1}]")
    @MethodSource("boundaries")
    void nonNullBoundaryValuesRemainBoundParameters(int index, Object value) throws Exception {
        Object[] values = new Object[6];
        values[index] = value;
        exercise(values, Collections.emptyList());
    }

    @Test
    @DisplayName("CT-PD-R01: consulta sem filtros devolve a lista vazia do JPA")
    void ctPdR01ReturnsEmptyListFromJpa() throws Exception {
        exercise(new Object[6], Collections.emptyList());
    }

    @Test
    @DisplayName("CT-PD-R02: falha na execução da consulta é propagada")
    void ctPdR02PropagatesPersistenceFailure() throws Exception {
        RuntimeException failure = new RuntimeException("falha simulada");
        when(query.getResultList()).thenThrow(failure);
        try (MockedStatic<EntityManagerSingleton> singleton = mockStatic(EntityManagerSingleton.class)) {
            singleton.when(EntityManagerSingleton::getInstance).thenReturn(em);
            Adotante adotante = adotanteCom(new FiltroAdotante());
            PetDAO dao = freshDao();
            assertSame(failure, assertThrows(RuntimeException.class, () -> dao.findPetsFor(adotante)));
        }
        verify(query).getResultList();
    }

    @Test
    @DisplayName("CT-PD-S01: primeira chamada de getInstance cria o DAO com o EntityManager do singleton")
    void ctPdS01GetInstanceCreatesDaoOnFirstCall() throws Exception {
        singleton(null);
        when(query.getResultList()).thenReturn(Collections.emptyList());
        try (MockedStatic<EntityManagerSingleton> singleton = mockStatic(EntityManagerSingleton.class)) {
            singleton.when(EntityManagerSingleton::getInstance).thenReturn(em);
            PetDAO dao = PetDAO.getInstance();
            assertNotNull(dao);
            singleton.verify(EntityManagerSingleton::getInstance);
            // o DAO criado usa o EntityManager obtido no construtor
            dao.findPetsFor(adotanteCom(new FiltroAdotante()));
        }
        verify(em).createQuery(criteria);
    }

    @Test
    @DisplayName("CT-PD-S02: chamadas seguintes de getInstance devolvem a mesma instância, sem criar outra")
    void ctPdS02GetInstanceReusesInstance() throws Exception {
        singleton(null);
        try (MockedStatic<EntityManagerSingleton> singleton = mockStatic(EntityManagerSingleton.class)) {
            singleton.when(EntityManagerSingleton::getInstance).thenReturn(em);
            PetDAO primeira = PetDAO.getInstance();
            PetDAO segunda = PetDAO.getInstance();
            assertSame(primeira, segunda);
            // um único construtor executado: o EntityManager foi pedido uma vez só
            singleton.verify(EntityManagerSingleton::getInstance, times(1));
        }
    }

    // Apoio

    private static Adotante adotanteCom(FiltroAdotante filtro) {
        Adotante adotante = new Adotante();
        adotante.setFiltro(filtro);
        return adotante;
    }

    private static void singleton(PetDAO valor) throws Exception {
        Field instance = PetDAO.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, valor);
    }

    private PetDAO freshDao() throws Exception {
        Constructor<PetDAO> constructor = PetDAO.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    /**
     * Executa o findPetsFor com os valores dados (posição = filtro; null = ausente)
     * e confere a estrutura da consulta montada e o resultado devolvido.
     */
    @SuppressWarnings("unchecked")
    private void exercise(Object[] values, List<Pet> result) throws Exception {
        when(query.getResultList()).thenReturn(result);
        FiltroAdotante filtro = new FiltroAdotante((String) values[3], (String) values[5], (String) values[4],
                (Double) values[0], (Double) values[2], (Double) values[1]);

        try (MockedStatic<EntityManagerSingleton> singleton = mockStatic(EntityManagerSingleton.class)) {
            singleton.when(EntityManagerSingleton::getInstance).thenReturn(em);
            assertSame(result, freshDao().findPetsFor(adotanteCom(filtro)));
            singleton.verify(EntityManagerSingleton::getInstance);
        }

        List<Predicate> esperados = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            if (values[i] != null) {
                esperados.add(predicados.get(i));
                // restrição sobre o atributo certo, com o operador certo, comparando com o parâmetro
                if (numerico(i)) {
                    verify(cb).lessThan((javax.persistence.criteria.Expression) paths.get(i), (javax.persistence.criteria.Expression) params.get(i));
                } else {
                    verify(cb).equal(paths.get(i), params.get(i));
                }
                // o valor do usuário entra só como parâmetro vinculado, com o valor exato
                verify(query).setParameter(params.get(i), values[i]);
            } else {
                // filtro ausente não restringe a busca nem vincula parâmetro
                if (numerico(i)) {
                    verify(cb, never()).lessThan(any(javax.persistence.criteria.Expression.class), same((javax.persistence.criteria.Expression) params.get(i)));
                } else {
                    verify(cb, never()).equal(paths.get(i), params.get(i));
                }
                verify(query, never()).setParameter(same(params.get(i)), any());
            }
        }

        // a consulta seleciona Pet, junta a Variacao e aplica exatamente as restrições esperadas, na ordem
        verify(criteria).from(Pet.class);
        verify(root).join("variacao");
        verify(criteria).select(root);
        verify(criteria).where(esperados.toArray(new Predicate[0]));

        // nenhuma consulta é montada como texto (JPQL): é isso que fecha o java:S2077
        verify(em, never()).createQuery(anyString());
        verify(em, never()).createQuery(anyString(), any(Class.class));
        verify(em).createQuery(criteria);
        verify(query).getResultList();
        verifyNoMoreInteractions(query);
    }
}
