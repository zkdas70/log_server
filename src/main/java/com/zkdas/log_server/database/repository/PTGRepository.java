package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.Program;
import com.zkdas.log_server.database.entity.Group;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для формирования связей между программами и группами.
 * <p>
 * Использует {@link EntityManager} для вставки данных
 * в таблицу {@code programs_to_groups} через JPA.
 * Обеспечивает атомарность операций внутри транзакции Spring.
 */
@Repository
public class PTGRepository {

    @PersistenceContext
    private EntityManager _entity_manager;

    /**
     * Сохраняет связь между программой и группой в таблицу {@code programs_to_groups}.
     *
     * @param program сущность программы
     * @param group   сущность группы
     * @throws RuntimeException при ошибке базы данных
     */
    @Transactional
    public void save(Program program, Group group) {
        this._entity_manager.createNativeQuery("""
                            INSERT INTO programs_to_groups (program_id, group_id)
                            VALUES (:program_id, :group_id)
                        """)
                .setParameter("program_id", program.id())
                .setParameter("group_id", group.id())
                .executeUpdate();

    }
}
