package com.novastack.promptpulse.dto;

public record QuotaResponse(Long engineerId, String engineerName,
                            long monthlyLimit, long consumedTokens,
                            long remainingTokens, double usagePercentage,
                            String status) {}