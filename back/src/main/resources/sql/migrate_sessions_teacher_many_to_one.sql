-- Run once on databases created with the former @OneToOne mapping.
-- The old mapping added a unique index on sessions.teacher_id.
ALTER TABLE sessions DROP INDEX UKj01m3te676lnn3e956dg7s2mr;
