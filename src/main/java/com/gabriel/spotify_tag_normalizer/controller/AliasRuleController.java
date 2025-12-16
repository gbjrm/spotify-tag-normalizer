package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.domain.AliasRule;
import com.gabriel.spotify_tag_normalizer.repository.AliasRuleRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class AliasRuleController {

    private final AliasRuleRepository aliasRuleRepository;

    public AliasRuleController(AliasRuleRepository aliasRuleRepository) {
        this.aliasRuleRepository = aliasRuleRepository;
    }

    @GetMapping
    public List<AliasRule> getAllRules() {
        return aliasRuleRepository.findAll();
    }

    @PostMapping
    public AliasRule createRule(@RequestBody AliasRule rule) {
        // Ex: { "originalValue": "SAWAYAMA", "correctedValue": "SAWAYAMA (Deluxe)", "fieldType": "ALBUM" }
        return aliasRuleRepository.save(rule);
    }


}