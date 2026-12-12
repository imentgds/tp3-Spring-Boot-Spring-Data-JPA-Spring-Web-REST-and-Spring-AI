package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional(readOnly = true)
    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll().stream()
                .map(e -> new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                                               e.getMonthlyTokenLimit(), e.isActive()))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long engineerId) {
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new EntityNotFoundException("Engineer not found: " + engineerId));

        // Mois courant : [1er du mois 00:00, 1er du mois suivant 00:00[
        YearMonth month = YearMonth.now();
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        long consumed = usageLogRepository.sumTokensForPeriod(engineerId, start, end);
        long limit = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);

        double percentage = limit > 0 ? consumed * 100.0 / limit : 0;
        percentage = Math.round(percentage * 10) / 10.0;   // 1 décimale

        String status;
        if (percentage >= 100)      status = "Quota reached";
        else if (percentage >= 80)  status = "Near limit";
        else                        status = "Normal";

        return new QuotaResponse(engineer.getId(), engineer.getFullName(), limit,
                                 consumed, remaining, percentage, status);
    }
}