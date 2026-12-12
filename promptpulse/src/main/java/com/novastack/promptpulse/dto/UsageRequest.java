package com.novastack.promptpulse.dto;

// Long (et non long) pour pouvoir détecter un champ manquant (null)
public record UsageRequest(Long engineerId, Long modelId,
                           Long inputTokens, Long outputTokens, String purpose) {}