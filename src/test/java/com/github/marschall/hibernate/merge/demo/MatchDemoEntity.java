package com.github.marschall.hibernate.merge.demo;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "MATCH_ENTITY")
public class MatchDemoEntity {

  @Id
  @Column(name = "MATCHING_DATE")
  private LocalDate matchingDate;

  @Id
  @Column(name = "MATCHING_CATEGORY")
  private int matchingCategory;

  @Column(name = "FOREIGN_KEY1")
  private Integer foreignKey1;

  @Column(name = "FOREIGN_KEY2")
  private Integer foreignKey2;

  @Column(name = "IS_MATCHED")
  private Integer isMatched;

  public LocalDate getMatchingDate() {
    return matchingDate;
  }

  public void setMatchingDate(LocalDate matchingDate) {
    this.matchingDate = matchingDate;
  }

  public int getMatchingCategory() {
    return matchingCategory;
  }

  public void setMatchingCategory(int matchingCategory) {
    this.matchingCategory = matchingCategory;
  }

  public Integer getForeignKey1() {
    return foreignKey1;
  }

  public void setForeignKey1(Integer foreignKey1) {
    this.foreignKey1 = foreignKey1;
  }

  public Integer getForeignKey2() {
    return foreignKey2;
  }

  public void setForeignKey2(Integer foreignKey2) {
    this.foreignKey2 = foreignKey2;
  }

  public Integer getIsMatched() {
    return isMatched;
  }

  public void setIsMatched(Integer isMatched) {
    this.isMatched = isMatched;
  }

  public record MatchDemoEntityId(LocalDate matchingDate, int matchingCategory) implements Serializable {

    public MatchDemoEntityId() {
      this(null, 0);
    }
  }

}
