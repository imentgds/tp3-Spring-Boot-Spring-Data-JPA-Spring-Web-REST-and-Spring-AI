package com.novastack.promptpulse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping
    public List<UsageResponse> getAll() {
        return usageService.getAllUsages();
    }

    @PostMapping
    public ResponseEntity<UsageResponse> create(@RequestBody UsageRequest req) {
        if (req.engineerId() == null || req.modelId() == null
                || req.inputTokens() == null || req.outputTokens() == null) {
            throw new IllegalArgumentException(
                "engineerId, modelId, inputTokens and outputTokens are required");
        }
        UsageLog saved = usageService.recordUsage(req.engineerId(), req.modelId(),
                req.inputTokens(), req.outputTokens(), req.purpose());
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(usageService.toResponse(saved));
    }
}