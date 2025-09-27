package com.zkdas.log_server.repository;

import com.zkdas.log_server.database.ProgramsView;
import com.zkdas.log_server.database.SafeProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<SafeProgram, Integer> {

    @Query(value = """
            SELECT id, name FROM programs WHERE programs.id = :program_id
            """, nativeQuery = true)
    Optional<SafeProgram> find_program_by_id(@Param("program_id") int program_id);

    @Query(value = """
            SELECT * FROM programs_view
            ORDER BY id LIMIT :limit OFFSET :offset;
            """, nativeQuery = true)
    List<ProgramsView> find_all(@Param("limit") int limit, @Param("offset") int offset);

}
