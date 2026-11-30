package com.example.taskmanager;

import com.example.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskStatusTest {

    @Test
    void todoCanOnlyMoveToInProgress() {
        assertTrue(TaskStatus.TODO.canMoveTo(TaskStatus.IN_PROGRESS));
        assertFalse(TaskStatus.TODO.canMoveTo(TaskStatus.COMPLETED));
    }

    @Test
    void inProgressCanMoveToTodoOrCompleted() {
        assertTrue(TaskStatus.IN_PROGRESS.canMoveTo(TaskStatus.TODO));
        assertTrue(TaskStatus.IN_PROGRESS.canMoveTo(TaskStatus.COMPLETED));
    }

    @Test
    void completedCanOnlyBeReopened() {
        assertTrue(TaskStatus.COMPLETED.canMoveTo(TaskStatus.IN_PROGRESS));
        assertFalse(TaskStatus.COMPLETED.canMoveTo(TaskStatus.TODO));
    }
}
