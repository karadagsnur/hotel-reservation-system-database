package com.grup21.otel.dto;

import jakarta.validation.constraints.NotNull;

public record CheckinRequest(@NotNull Long rezervasyonId) {}