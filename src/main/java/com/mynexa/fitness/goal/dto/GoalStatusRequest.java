package com.mynexa.fitness.goal.dto;

import com.mynexa.fitness.goal.GoalStatus;
import jakarta.validation.constraints.NotNull;

public record GoalStatusRequest(@NotNull GoalStatus status) {
}
