/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package DAO;

/**
 *
 * @author Mac
 */
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.persistence.EntityManager;

import JPA.EntityManagerSingleton;
import modelo.IEntity;

public abstract class JpaDAO<Entity extends IEntity> {

    private static final Logger LOGGER = Logger.getLogger(JpaDAO.class.getName());

    protected final Class<Entity> entity;
    protected EntityManager entityManager;

    protected JpaDAO(Class<Entity> entity) {
        this.entity = entity;
        this.entityManager = getEntityManager();
    }

    private EntityManager getEntityManager() {

        entityManager = EntityManagerSingleton.getInstance();

        return entityManager;
    }

    public Entity getById(final Long id) {
        return entityManager.find(this.entity, id);
    }

    @SuppressWarnings("unchecked")
    public List<Entity> findAll() {
        return entityManager.createQuery("SELECT A FROM " + this.entity.getName() + " A").getResultList();
    }

    public void persist(Entity entityObj) {
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(entityObj);
            entityManager.getTransaction().commit();
        } catch (Exception ex) {
            entityManager.getTransaction().rollback();
            LOGGER.log(Level.WARNING, "Rollback em JpaDAO.persist de " + this.entity.getSimpleName(), ex);
            throw ex;
        }
    }

    public void refresh(Entity entityObj) {
        try {
            entityManager.getTransaction().begin();
            entityManager.refresh(entityObj);
            entityManager.getTransaction().commit();
        } catch (Exception ex) {
            entityManager.getTransaction().rollback();
            LOGGER.log(Level.WARNING, "Rollback em JpaDAO.refresh de " + this.entity.getSimpleName(), ex);
            throw ex;
        }
    }

    public Entity merge(Entity entityObj) {
        try {
            entityManager.getTransaction().begin();
            Entity gerenciada = entityManager.merge(entityObj);
            entityManager.getTransaction().commit();
            return gerenciada;
        } catch (Exception ex) {
            entityManager.getTransaction().rollback();
            LOGGER.log(Level.WARNING, "Rollback em JpaDAO.merge de " + this.entity.getSimpleName(), ex);
            throw ex;
        }
    }

    public void remove(IEntity entityObj) {
        try {
            entityManager.getTransaction().begin();
            entityObj = entityManager.find(this.entity, entityObj.getId());
            entityManager.remove(entityObj);
            entityManager.getTransaction().commit();
        } catch (Exception ex) {
            entityManager.getTransaction().rollback();
            LOGGER.log(Level.WARNING, "Rollback em JpaDAO.remove de " + this.entity.getSimpleName(), ex);
            throw ex;
        }
    }

    public void removeById(final Long id) {
        Entity entityObj = getById(id);
        remove(entityObj);
    }

}
