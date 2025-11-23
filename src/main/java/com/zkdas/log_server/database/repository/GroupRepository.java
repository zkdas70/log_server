package com.zkdas.log_server.database.repository;

import com.zkdas.log_server.database.entity.permission.Group;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<Group, Long> {

}
