package com.library.service;

import com.library.dto.StatItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StatsService {

    @PersistenceContext
    private EntityManager entityManager;

    public List<StatItem> byType() {
        List<?> rows = entityManager.createNativeQuery("""
                SELECT b.type AS name, COUNT(l.id) AS total
                FROM book b
                LEFT JOIN bookcopy c ON c.bookId = b.id
                LEFT JOIN loan l ON l.bookCopyId = c.id
                GROUP BY b.type
                ORDER BY total DESC, b.type ASC
                """).getResultList();
        List<StatItem> result = new ArrayList<>();
        for (Object row : rows) {
            Object[] cells = (Object[]) row;
            result.add(new StatItem(String.valueOf(cells[0]), ((Number) cells[1]).longValue()));
        }
        return result;
    }

    public List<StatItem> byMajor() {
        List<?> rows = entityManager.createNativeQuery("""
                SELECT COALESCE(NULLIF(u.major, ''), '未填写') AS name, COUNT(l.id) AS total
                FROM user u
                LEFT JOIN loan l ON l.userId = u.id
                GROUP BY COALESCE(NULLIF(u.major, ''), '未填写')
                ORDER BY total DESC, name ASC
                """).getResultList();
        List<StatItem> result = new ArrayList<>();
        for (Object row : rows) {
            Object[] cells = (Object[]) row;
            result.add(new StatItem(String.valueOf(cells[0]), ((Number) cells[1]).longValue()));
        }
        return result;
    }
}
