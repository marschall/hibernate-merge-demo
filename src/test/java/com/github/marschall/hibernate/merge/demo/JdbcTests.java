package com.github.marschall.hibernate.merge.demo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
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
class JdbcTests {

  private static final String MERGE = """
      MERGE INTO match_entity mde1_0
      USING (
          SELECT
              CAST(? AS DATE) matching_date,
              CAST(? AS NUMBER) matching_category,
              CAST(? AS NUMBER) foreign_key1,
              CAST(? AS NUMBER) foreign_key2,
              0 is_matched
      ) excluded ON ( mde1_0.matching_date = excluded.matching_date
                      AND mde1_0.matching_category = excluded.matching_category )
      WHEN MATCHED THEN UPDATE
      SET mde1_0.foreign_key1 = coalesce(mde1_0.foreign_key1, CAST(? AS NUMBER)),
          mde1_0.foreign_key2 = coalesce(mde1_0.foreign_key2, CAST(? AS NUMBER)),
          mde1_0.is_matched = 1
      WHEN NOT MATCHED THEN
      INSERT (
          matching_date,
          matching_category,
          foreign_key1,
          foreign_key2,
          is_matched )
      VALUES
          ( excluded.matching_date,
            excluded.matching_category,
            excluded.foreign_key1,
            excluded.foreign_key2,
            excluded.is_matched )
      """;

  @Autowired
  private DataSource dataSource;

  private MatchDemoEntity entity1;
  private MatchDemoEntity entity2;

  @BeforeEach
  void setUp() {
    LocalDate today = LocalDate.now();

    this.entity1 = new MatchDemoEntity();
    this.entity1.setMatchingCategory(1);
    this.entity1.setMatchingDate(today);
    this.entity1.setForeignKey1(1);

    this.entity2 = new MatchDemoEntity();
    this.entity2.setMatchingCategory(1);
    this.entity2.setMatchingDate(today);
    this.entity2.setForeignKey2(2);
  }

  @Test
  void singleUpdates() throws SQLException {
    try (Connection connection = this.dataSource.getConnection()) {
      try (PreparedStatement firstStatement = connection.prepareStatement(MERGE)) {
        int i = 1;
        firstStatement.setObject(i++, this.entity1.getMatchingDate());
        firstStatement.setInt(i++, this.entity1.getMatchingCategory());
        firstStatement.setObject(i++, this.entity1.getForeignKey1());
        firstStatement.setObject(i++, this.entity1.getForeignKey2());
        firstStatement.setObject(i++, this.entity1.getForeignKey1());
        firstStatement.setObject(i++, this.entity1.getForeignKey2());
        assertEquals(1, firstStatement.executeUpdate());
      }
      try (PreparedStatement secondStatement = connection.prepareStatement(MERGE)) {
        int i = 1;
        secondStatement.setObject(i++, this.entity2.getMatchingDate());
        secondStatement.setInt(i++, this.entity2.getMatchingCategory());
        secondStatement.setObject(i++, this.entity2.getForeignKey1());
        secondStatement.setObject(i++, this.entity2.getForeignKey2());
        secondStatement.setObject(i++, this.entity2.getForeignKey1());
        secondStatement.setObject(i++, this.entity2.getForeignKey2());
        assertEquals(1, secondStatement.executeUpdate());
      }
    }
  }

  @Test
  void batchUpdate() throws SQLException {
    try (Connection connection = this.dataSource.getConnection()) {
      try (PreparedStatement statement = connection.prepareStatement(MERGE)) {
        int i = 1;
        statement.setObject(i++, this.entity1.getMatchingDate());
        statement.setInt(i++, this.entity1.getMatchingCategory());
        statement.setObject(i++, this.entity1.getForeignKey1());
        statement.setObject(i++, this.entity1.getForeignKey2());
        statement.setObject(i++, this.entity1.getForeignKey1());
        statement.setObject(i++, this.entity1.getForeignKey2());
        statement.addBatch();

        i = 1;
        statement.setObject(i++, this.entity2.getMatchingDate());
        statement.setInt(i++, this.entity2.getMatchingCategory());
        statement.setObject(i++, this.entity2.getForeignKey1());
        statement.setObject(i++, this.entity2.getForeignKey2());
        statement.setObject(i++, this.entity2.getForeignKey1());
        statement.setObject(i++, this.entity2.getForeignKey2());
        statement.addBatch();
        assertArrayEquals(new int[]{1, 1}, statement.executeBatch());
      }
    }
  }

}
