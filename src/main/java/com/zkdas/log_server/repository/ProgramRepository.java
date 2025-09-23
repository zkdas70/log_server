package com.zkdas.log_server.repository;

import com.zkdas.log_server.database.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Integer> {

    @Query(value = """
            SELECT * FROM programs WHERE programs.id = :program_id
            """, nativeQuery = true)
    Optional<Program> find_program_by_id(@Param("program_id") int program_id);

}
