package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Component
public class MonthlyUsageTools {

    public record MonthlyUsage(String engineer, long consumedTokens, long quota,
                               long remainingTokens, double usagePercentage, String status) {}

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage",
             description = "Get the current month's token consumption, quota, remaining tokens and status "
                         + "for an engineer, given the engineer's full name",
             annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public MonthlyUsage getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, e.g. Nour Ben Salem",
                          required = true) String fullName) {

        System.out.println("[MCP] getMonthlyUsage called with: " + fullName);

        var engineer = engineerRepository.findByFullNameIgnoreCase(fullName.trim())
                .orElseThrow(() -> new IllegalArgumentException("Engineer not found: " + fullName));

        YearMonth month = YearMonth.now();
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        Long sum = usageLogRepository.sumTokensForPeriod(engineer.getId(), start, end);
        long consumed = sum == null ? 0 : sum;
        long quota = engineer.getMonthlyTokenLimit();
        double pct = quota > 0 ? Math.round(consumed * 1000.0 / quota) / 10.0 : 0;

        String status = pct >= 100 ? "Quota reached" : pct >= 80 ? "Near limit" : "Normal";
        return new MonthlyUsage(engineer.getFullName(), consumed, quota,
                                Math.max(0, quota - consumed), pct, status);
    }
}
