ALTER TABLE grupo ADD COLUMN sessao_id VARCHAR(64) NOT NULL DEFAULT 'default';
CREATE INDEX idx_grupo_sessao_id ON grupo (sessao_id);
