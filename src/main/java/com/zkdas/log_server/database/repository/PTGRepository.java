package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.GroupEntity;
import com.zkdas.log_server.database.entity.ProgramEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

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
     * @param program_entity сущность программы
     * @param group_entity   сущность группы
     * @throws RuntimeException при ошибке базы данных
     */
    @Transactional
    public void save(ProgramEntity program_entity, GroupEntity group_entity) {
        this._entity_manager.createNativeQuery("""
                            INSERT INTO programs_to_groups (program_id, group_id)
                            VALUES (:program_id, :group_id)
                        """)
                .setParameter("program_id", program_entity.id())
                .setParameter("group_id", group_entity.id())
                .executeUpdate();

    }
}
