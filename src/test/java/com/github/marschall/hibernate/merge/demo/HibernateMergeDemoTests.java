package com.github.marschall.hibernate.merge.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.Batch;
import org.hibernate.BatchResult;
import org.hibernate.StatelessSession;
import org.hibernate.query.MutationQuery;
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
  void upsertMultiple() {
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

  @Test
  void hqlQuery() {

    LocalDate today = LocalDate.now();

    MatchDemoEntity entity1 = new MatchDemoEntity();
    entity1.setMatchingCategory(1);
    entity1.setMatchingDate(today);
    entity1.setForeignKey1(1);

    MutationQuery query = this.statelessSession.createMutationQuery("""
        INSERT INTO MatchDemoEntity(matchingDate,   matchingCategory,  foreignKey1,  foreignKey2, isMatched)
             VALUES                (:matchingDate, :matchingCategory, :foreignKey1, :foreignKey2, 0)
        ON CONFLICT (matchingDate, matchingCategory)
          DO UPDATE
                SET foreignKey1 = coalesce(foreignKey1, :foreignKey1),
                    foreignKey2 = coalesce(foreignKey2, :foreignKey2),
                      isMatched = 1
        """)
        .setParameter("matchingDate", entity1.getMatchingDate())
        .setParameter("matchingCategory", entity1.getMatchingCategory())
        .setParameter("foreignKey1", entity1.getForeignKey1())
        .setParameter("foreignKey2", entity1.getForeignKey2());

    assertEquals(1, query.execute());
  }

  @Test
  void hqlBatchQuery() {

    LocalDate today = LocalDate.now();

    MatchDemoEntity entity1 = new MatchDemoEntity();
    entity1.setMatchingCategory(1);
    entity1.setMatchingDate(today);
    entity1.setForeignKey1(1);
    
    MatchDemoEntity entity2 = new MatchDemoEntity();
    entity2.setMatchingCategory(1);
    entity2.setMatchingDate(today);
    entity2.setForeignKey2(2);
    List<MatchDemoEntity> entities = List.of(entity1, entity2);

    Batch query = this.statelessSession.createBatch("""
        INSERT INTO MatchDemoEntity(matchingDate,   matchingCategory,  foreignKey1,  foreignKey2, isMatched)
             VALUES                (:matchingDate, :matchingCategory, :foreignKey1, :foreignKey2, 0)
        ON CONFLICT (matchingDate, matchingCategory)
          DO UPDATE
                SET foreignKey1 = coalesce(foreignKey1, :foreignKey1),
                    foreignKey2 = coalesce(foreignKey2, :foreignKey2),
                      isMatched = 1
        """, new Batch.Size(10))
        .addAll(entities, (row, item) -> {
          row.setParameter("matchingDate", item.getMatchingDate())
          .setParameter("matchingCategory", item.getMatchingCategory())
          .setParameter("foreignKey1", item.getForeignKey1())
          .setParameter("foreignKey2", item.getForeignKey2());
        });

    BatchResult result = query.execute();
    assertEquals(2, result.getRowsAffected().getAsLong(), "rows affected");
    assertEquals(2, result.getRowsExecuted(), "rows executed");
  }

}
