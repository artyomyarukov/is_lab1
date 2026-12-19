package com.yarukov.dao;

import com.yarukov.model.cityimport.ImportHistory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ImportHistoryDAO {

    @PersistenceContext
    private EntityManager em;

    public ImportHistory save(ImportHistory history) {
        em.persist(history);
        return history;
    }

    public List<ImportHistory> findAll() {
        return em.createQuery(
                        "SELECT h FROM ImportHistory h JOIN FETCH h.user ORDER BY h.id DESC",
                        ImportHistory.class)
                .getResultList();
    }

    public List<ImportHistory> findAllByUsername(String username) {
        return em.createQuery(
                        "SELECT h FROM ImportHistory h JOIN FETCH h.user WHERE h.user.username = :username ORDER BY h.id DESC",
                        ImportHistory.class)
                .setParameter("username", username)
                .getResultList();
    }
}