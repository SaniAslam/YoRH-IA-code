package org.ldv.chat.model.dao

import org.ldv.chat.model.entity.Role
import org.springframework.data.jpa.repository.*

interface RoleDAO : JpaRepository<Role, Long> {
}