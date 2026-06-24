-- ============================================================
--  ArmazémOS - Dados Iniciais
-- ============================================================

-- Usuário admin padrão  (senha: admin123 - trocar em produção!)
-- Hash BCrypt de 'admin123'
INSERT INTO usuarios (nome, email, senha, perfil) VALUES
('Administrador', 'admin@armazem.com', '$2a$12$LgYNEJGJMKsPMQJPBKGsLeHwEw1RInJLU5n0.A8Gd/kA3KQdXLV1a', 'ADMIN');

-- Categorias padrão
INSERT INTO categorias (nome, descricao) VALUES
('Cimento e Argamassa',   'Cimentos, argamassas, rejuntes'),
('Tijolos e Blocos',      'Tijolos cerâmicos, blocos de concreto e vedação'),
('Areia e Brita',         'Agregados e insumos para concreto'),
('Ferro e Aço',           'Vergalhões, telas, perfis metálicos'),
('Madeira',               'Tábuas, ripas, compensados'),
('Tintas e Revestimentos','Tintas, vernizes, textura, cerâmicas'),
('Hidráulica',            'Tubos, conexões, registros, caixas d''água'),
('Elétrica',              'Fios, cabos, disjuntores, tomadas'),
('Ferramentas',           'Ferramentas manuais e elétricas'),
('EPI e Segurança',       'Capacetes, luvas, óculos, botinas');
