package com.example.taskmanager.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Task lifecycle. Allowed transitions:
 * TODO -> IN_PROGRESS
 * IN_PROGRESS -> TODO | COMPLETED
 * COMPLETED -> IN_PROGRESS (reopen)
 */
public enum TaskStatus {
    TODO, IN_PROGRESS, COMPLETED;

    public Set<TaskStatus> allowedNext() {
        return switch (this) {
            case TODO -> EnumSet.of(IN_PROGRESS);
            case IN_PROGRESS -> EnumSet.of(TODO, COMPLETED);
            case COMPLETED -> EnumSet.of(IN_PROGRESS);
        };
    }

    public boolean canMoveTo(TaskStatus next) {
        return allowedNext().contains(next);
    }
}
