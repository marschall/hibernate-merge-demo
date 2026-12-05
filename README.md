

`#upsertMultiple`

```sql
MERGE INTO match_entity t
USING (
    SELECT
        CAST(? AS NUMBER(10, 0)) matching_category,
        CAST(? AS DATE)          matching_date,
        CAST(? AS NUMBER(10, 0)) foreign_key1,
        CAST(? AS NUMBER(10, 0)) foreign_key2,
        CAST(? AS NUMBER(10, 0)) is_matched
) s ON ( t.matching_category = s.matching_category
         AND t.matching_date = s.matching_date )
WHEN NOT MATCHED THEN
INSERT (
    matching_category,
    matching_date,
    foreign_key1,
    foreign_key2,
    is_matched )
VALUES
    ( s.matching_category,
      s.matching_date,
      s.foreign_key1,
      s.foreign_key2,
      s.is_matched )
WHEN MATCHED THEN UPDATE
SET foreign_key1 = s.foreign_key1,
    foreign_key2 = s.foreign_key2,
    is_matched = s.is_matched
```

HQL

```sql
MERGE INTO match_entity mde1_0
USING (
    SELECT
        ? matching_date,
        ? matching_category,
        ? foreign_key1,
        ? foreign_key2,
        0 is_matched
) excluded ON ( mde1_0.matching_date = excluded.matching_date
                AND mde1_0.matching_category = excluded.matching_category )
WHEN MATCHED THEN UPDATE
SET mde1_0.foreign_key1 = coalesce(mde1_0.foreign_key1, ?),
    mde1_0.foreign_key2 = coalesce(mde1_0.foreign_key2, ?),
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
```