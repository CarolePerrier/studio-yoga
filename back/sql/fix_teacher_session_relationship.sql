-- Correction de la relation entre les sessions et les professeurs.
-- Un professeur doit pouvoir animer plusieurs sessions.
-- Migration de la relation OneToOne vers ManyToOne.
--
-- A executer uniquement sur une ancienne base possedant
-- encore la contrainte d'unicite sur teacher_id.
-- Selectionner la base concernee avant execution.
-- Verifier le nom de l'ancien index avec SHOW INDEX.

CREATE INDEX idx_sessions_teacher_id
    ON sessions (teacher_id);

ALTER TABLE sessions
DROP INDEX UKj01m3te676lnn3e956dg7s2mr;

-- Verification de la structure finale.
SHOW INDEX FROM sessions;
SHOW CREATE TABLE sessions;
