package com.github.marschall.hibernate.merge.demo;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.StatelessSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import com.github.marschall.hibernate.merge.demo.configuration.HibernateConfiguration;
import com.github.marschall.hibernate.merge.demo.configuration.OracleConfiguration;

@Rollback
@Transactional
@SpringJUnitConfig({HibernateConfiguration.class, OracleConfiguration.class})
class HibernateMergeDemoTests {

  @Autowired
  private StatelessSession statelessSession;

  @Test
  void mergeMultiple() {
    LocalDate today = LocalDate.now();

    MatchDemoEntity entity1 = new MatchDemoEntity();
    entity1.setMatchingCategory(1);
    entity1.setMatchingDate(today);
    entity1.setForeignKey1(1);

    MatchDemoEntity entity2 = new MatchDemoEntity();
    entity2.setMatchingCategory(1);
    entity2.setMatchingDate(today);
    entity2.setForeignKey1(2);

    this.statelessSession.upsertMultiple(List.of(entity1, entity2));
  }

}
