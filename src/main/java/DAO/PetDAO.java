/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package DAO;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.ParameterExpression;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import modelo.Adotante;
import modelo.FiltroAdotante;
import modelo.Pet;
import modelo.Variacao;

/**
 *
 * @author Mac
 */
public class PetDAO extends JpaDAO<Pet> {

    private static PetDAO instance;

    public static PetDAO getInstance() {
        if (instance == null) {
            instance = new PetDAO();
        }

        return instance;
    }

    private PetDAO() {
        super(Pet.class);
    }

    /**
     * Busca os pets compatíveis com o filtro do adotante.
     *
     * A consulta é montada com a Criteria API, sem concatenar JPQL: cada campo
     * não nulo do filtro vira uma restrição, e o valor entra sempre como
     * parâmetro vinculado. Campos nulos não restringem a busca.
     */
    public List<Pet> findPetsFor(Adotante adotante) {

        FiltroAdotante filtro = adotante.getFiltro();

        CriteriaBuilder cb = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Pet> criteria = cb.createQuery(Pet.class);
        Root<Pet> pet = criteria.from(Pet.class);
        Join<Pet, Variacao> variacao = pet.join("variacao");

        List<Predicate> restricoes = new ArrayList<>();

        Double alturaMenor = filtro.getAlturaMenor();
        ParameterExpression<Double> pAlturaMenor = cb.parameter(Double.class, "alturaMenor");
        if (alturaMenor != null) {
            restricoes.add(cb.lessThan(pet.<Double>get("altura"), pAlturaMenor));
        }
        Double gastoMensalMenor = filtro.getGastoMensalMenor();
        ParameterExpression<Double> pGastoMensalMenor = cb.parameter(Double.class, "gastoMensalMenor");
        if (gastoMensalMenor != null) {
            restricoes.add(cb.lessThan(pet.<Double>get("gastoMensal"), pGastoMensalMenor));
        }
        Double pesoMenor = filtro.getPesoMenor();
        ParameterExpression<Double> pPesoMenor = cb.parameter(Double.class, "pesoMenor");
        if (pesoMenor != null) {
            restricoes.add(cb.lessThan(pet.<Double>get("peso"), pPesoMenor));
        }
        String especie = filtro.getEspecie();
        ParameterExpression<String> pEspecie = cb.parameter(String.class, "especie");
        if (especie != null) {
            restricoes.add(cb.equal(variacao.get("especie"), pEspecie));
        }
        String porte = filtro.getPorte();
        ParameterExpression<String> pPorte = cb.parameter(String.class, "porte");
        if (porte != null) {
            restricoes.add(cb.equal(variacao.get("porte"), pPorte));
        }
        String raca = filtro.getRaca();
        ParameterExpression<String> pRaca = cb.parameter(String.class, "raca");
        if (raca != null) {
            restricoes.add(cb.equal(variacao.get("raca"), pRaca));
        }

        criteria.select(pet);
        criteria.where(restricoes.toArray(new Predicate[0]));

        TypedQuery<Pet> query = this.entityManager.createQuery(criteria);

        if (alturaMenor != null) {
            query.setParameter(pAlturaMenor, alturaMenor);
        }
        if (gastoMensalMenor != null) {
            query.setParameter(pGastoMensalMenor, gastoMensalMenor);
        }
        if (pesoMenor != null) {
            query.setParameter(pPesoMenor, pesoMenor);
        }
        if (especie != null) {
            query.setParameter(pEspecie, especie);
        }
        if (porte != null) {
            query.setParameter(pPorte, porte);
        }
        if (raca != null) {
            query.setParameter(pRaca, raca);
        }

        return query.getResultList();
    }

}
