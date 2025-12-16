package com.gabriel.spotify_tag_normalizer.repository;

import com.gabriel.spotify_tag_normalizer.domain.AliasRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AliasRuleRepository  extends JpaRepository<AliasRule, Long> {


    /**
     * Busca uma regra de alias pela combinação do valor original e o tipo do campo
     *
     * @param originalValue
     * @param fieldType
     * @return
     */
    Optional<AliasRule> findByOriginalValueAndFieldType(String originalValue, String fieldType);

}
