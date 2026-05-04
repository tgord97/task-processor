package com.example.taskprocessor.repository;

import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query(value = """
            select *
            from tasks
            where status = 'NEW'
            order by id
            for update skip locked
            limit 1
            """, nativeQuery = true)
    Optional<Task> findAndLockNextNewTask();

    @Modifying
    @Query("""
            update Task t
            set t.status = :retryStatus,
                t.progress = 0,
                t.result = :result,
                t.retryCount = t.retryCount + 1,
                t.startedAt = null,
                t.finishedAt = null,
                t.executionToken = null,
                t.updatedAt = :updatedAt,
                t.version = t.version + 1
            where t.status = :currentStatus
              and t.startedAt < :staleBefore
              and t.retryCount < :maxRetries
            """)
    int retryStaleTasks(
            @Param("currentStatus") TaskStatus currentStatus,
            @Param("retryStatus") TaskStatus retryStatus,
            @Param("staleBefore") Instant staleBefore,
            @Param("maxRetries") int maxRetries,
            @Param("result") String result,
            @Param("updatedAt") Instant updatedAt
    );

    @Modifying
    @Query("""
            update Task t
            set t.status = :failedStatus,
                t.result = :result,
                t.retryCount = t.retryCount + 1,
                t.updatedAt = :updatedAt,
                t.finishedAt = :finishedAt,
                t.executionToken = null,
                t.version = t.version + 1
            where t.status = :currentStatus
              and t.startedAt < :staleBefore
              and t.retryCount >= :maxRetries
            """)
    int failStaleTasks(
            @Param("currentStatus") TaskStatus currentStatus,
            @Param("failedStatus") TaskStatus failedStatus,
            @Param("staleBefore") Instant staleBefore,
            @Param("maxRetries") int maxRetries,
            @Param("result") String result,
            @Param("updatedAt") Instant updatedAt,
            @Param("finishedAt") Instant finishedAt
    );

    @Modifying
    @Query("""
            update Task t
            set t.status = :newStatus,
                t.progress = 0,
                t.result = :result,
                t.startedAt = null,
                t.finishedAt = null,
                t.executionToken = null,
                t.updatedAt = :updatedAt,
                t.version = t.version + 1
            where t.status = :failedStatus
              and t.retryCount < :maxRetries
            """)
    int scheduleFailedTasksForRetry(
            @Param("failedStatus") TaskStatus failedStatus,
            @Param("newStatus") TaskStatus newStatus,
            @Param("maxRetries") int maxRetries,
            @Param("result") String result,
            @Param("updatedAt") Instant updatedAt
    );
}
