package com.esb.router.repository;

import com.esb.common.model.RoutingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoutingRuleRepository extends JpaRepository<RoutingRule, Long> {

    List<RoutingRule> findAllActive();

    Optional<RoutingRule> findByNameAndActive(String name, boolean active);

    List<RoutingRule> findByMessageTypeAndActive(String messageType, boolean active);

    Optional<RoutingRule> findBySourcePatternAndTargetEndpoint(String sourcePattern, String targetEndpoint);

    Optional<RoutingRule> findByName(String name);

    boolean existsByName(String name);

    List<RoutingRule> findByPriorityGreaterThanOrderByPriorityDesc(Integer priority);
}