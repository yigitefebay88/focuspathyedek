package com.focuspath.backend.repository

import com.focuspath.backend.model.Task
import com.focuspath.backend.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface TaskRepository : JpaRepository<Task, Long> {
    fun findAllByUser(user: User): List<Task>

    /** Deletes the given tasks and their subtasks (parentId refers to the local parent id). */
    @Modifying
    @Query("DELETE FROM Task t WHERE t.user = :user AND (t.localId IN :ids OR t.parentId IN :ids)")
    fun deleteByUserAndLocalIds(@Param("user") user: User, @Param("ids") ids: Collection<Long>): Int
}
