-- ============================================================
-- SISTEMA DE GESTÃO - INSTITUTO DOM ANTÔNIO ZATTERA
-- Banco de Dados: SQLite
-- Autor: Rafael Fonseca de Souza
-- Disciplina: Projeto Integrador III-A - UCPEL - 2026
-- ============================================================

-- ============================================================
-- 1. CRIAÇÃO DAS TABELAS (DDL)
-- ============================================================

-- Tabela: assistidos
CREATE TABLE IF NOT EXISTS assistidos (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nome        TEXT    NOT NULL,
    data_nasc   TEXT    NOT NULL,  -- formato: YYYY-MM-DD
    ocupacao    TEXT    NOT NULL,
    telefone    TEXT,
    ativo       INTEGER NOT NULL DEFAULT 1  -- 1 = ativo, 0 = inativo
);

-- Tabela: oficinas
CREATE TABLE IF NOT EXISTS oficinas (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nome      TEXT    NOT NULL,
    descricao TEXT,
    capacidade INTEGER NOT NULL DEFAULT 20
);

-- Tabela: matriculas (relacionamento N:M entre assistidos e oficinas)
CREATE TABLE IF NOT EXISTS matriculas (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    id_assistido INTEGER NOT NULL,
    id_oficina   INTEGER NOT NULL,
    data_matricula TEXT NOT NULL,
    FOREIGN KEY (id_assistido) REFERENCES assistidos(id),
    FOREIGN KEY (id_oficina)   REFERENCES oficinas(id),
    UNIQUE (id_assistido, id_oficina)
);

-- Tabela: doacoes
CREATE TABLE IF NOT EXISTS doacoes (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    doador       TEXT    NOT NULL,
    descricao    TEXT    NOT NULL,
    data_doacao  TEXT    NOT NULL,
    valor        REAL
);

-- ============================================================
-- 2. INSERÇÃO DE DADOS (DML - INSERT)
-- ============================================================

-- Assistidos
INSERT INTO assistidos (nome, data_nasc, ocupacao, telefone, ativo) VALUES
    ('Rafael Pereira',      '2010-03-15', 'Estudante',        '53991110001', 1),
    ('Maria Silva',         '2012-07-22', 'Estudante',        '53991110002', 1),
    ('João Souza',          '2009-11-05', 'Aprendiz',         '53991110003', 1),
    ('Ana Costa',           '2011-01-30', 'Estudante',        '53991110004', 1),
    ('Lucas Oliveira',      '2013-06-18', 'Estudante',        NULL,          1),
    ('Fernanda Lima',       '2008-09-09', 'Aprendiz',         '53991110006', 1),
    ('Carlos Rocha',        '2014-04-02', 'Estudante',        '53991110007', 1),
    ('Juliana Alves',       '2010-12-25', 'Estudante',        NULL,          0),
    ('Pedro Martins',       '2011-08-14', 'Aprendiz',         '53991110009', 1),
    ('Beatriz Santos',      '2012-02-28', 'Estudante',        '53991110010', 1);

-- Oficinas
INSERT INTO oficinas (nome, descricao, capacidade) VALUES
    ('Informática Básica',  'Introdução ao uso de computadores e internet', 15),
    ('Artesanato',          'Produção de peças artesanais diversas',        20),
    ('Música',              'Aulas de violão e percussão',                  12),
    ('Reforço Escolar',     'Apoio nas disciplinas do ensino fundamental',  25),
    ('Dança',               'Danças folclóricas e contemporâneas',          18);

-- Matrículas
INSERT INTO matriculas (id_assistido, id_oficina, data_matricula) VALUES
    (1,  1, '2026-02-01'),
    (1,  4, '2026-02-01'),
    (2,  2, '2026-02-03'),
    (2,  4, '2026-02-03'),
    (3,  1, '2026-02-05'),
    (3,  3, '2026-02-05'),
    (4,  5, '2026-02-07'),
    (4,  4, '2026-02-07'),
    (5,  1, '2026-02-10'),
    (6,  2, '2026-02-10'),
    (6,  3, '2026-02-10'),
    (7,  4, '2026-02-12'),
    (8,  5, '2026-02-12'),
    (9,  1, '2026-02-15'),
    (9,  2, '2026-02-15'),
    (10, 3, '2026-02-15'),
    (10, 4, '2026-02-15');

-- Doações
INSERT INTO doacoes (doador, descricao, data_doacao, valor) VALUES
    ('Empresa ABC Ltda',      'Materiais de escritório',            '2026-01-10', 500.00),
    ('João da Silva (PF)',    'Roupas e calçados',                  '2026-01-15', NULL),
    ('Igreja São Pedro',      'Alimentos não perecíveis',           '2026-02-05', NULL),
    ('Supermercado Delta',    'Cestas básicas (10 unidades)',        '2026-02-20', 1200.00),
    ('Anônimo',               'Doação em dinheiro',                 '2026-03-01', 300.00),
    ('Escola Estadual X',     'Materiais escolares',                '2026-03-10', NULL),
    ('Farmácia Popular',      'Medicamentos básicos',               '2026-03-15', 450.00),
    ('Condomínio Verde',      'Brinquedos e livros infantis',       '2026-04-01', NULL);

-- ============================================================
-- 3. CONSULTAS (DML - SELECT)
-- ============================================================

-- CONSULTA 1: Listar todos os assistidos ativos (simples)
SELECT id, nome, data_nasc, ocupacao
FROM assistidos
WHERE ativo = 1
ORDER BY nome;

-- CONSULTA 2: Listar assistidos com suas oficinas (JOIN)
SELECT
    a.id        AS id_assistido,
    a.nome      AS assistido,
    o.nome      AS oficina,
    m.data_matricula
FROM matriculas m
JOIN assistidos a ON a.id = m.id_assistido
JOIN oficinas   o ON o.id = m.id_oficina
ORDER BY a.nome, o.nome;

-- CONSULTA 3: Contagem de matrículas por oficina (GROUP BY + COUNT)
SELECT
    o.nome              AS oficina,
    COUNT(m.id)         AS total_matriculados,
    o.capacidade,
    o.capacidade - COUNT(m.id) AS vagas_restantes
FROM oficinas o
LEFT JOIN matriculas m ON m.id_oficina = o.id
GROUP BY o.id
ORDER BY total_matriculados DESC;

-- CONSULTA 4: Assistidos matriculados em mais de uma oficina (HAVING)
SELECT
    a.nome          AS assistido,
    COUNT(m.id)     AS qtd_oficinas
FROM assistidos a
JOIN matriculas m ON m.id_assistido = a.id
GROUP BY a.id
HAVING COUNT(m.id) > 1
ORDER BY qtd_oficinas DESC;

-- CONSULTA 5: Total de doações em dinheiro por mês (funções de agregação + substr)
SELECT
    substr(data_doacao, 1, 7)   AS mes,
    COUNT(*)                    AS qtd_doacoes,
    SUM(valor)                  AS total_valor,
    AVG(valor)                  AS media_valor
FROM doacoes
WHERE valor IS NOT NULL
GROUP BY substr(data_doacao, 1, 7)
ORDER BY mes;

-- CONSULTA 6: Assistidos SEM nenhuma matrícula (LEFT JOIN + IS NULL)
SELECT a.id, a.nome, a.ocupacao
FROM assistidos a
LEFT JOIN matriculas m ON m.id_assistido = a.id
WHERE m.id IS NULL;

-- CONSULTA 7: Subquery - assistidos matriculados na oficina de Informática
SELECT nome, ocupacao
FROM assistidos
WHERE id IN (
    SELECT id_assistido
    FROM matriculas
    WHERE id_oficina = (SELECT id FROM oficinas WHERE nome = 'Informática Básica')
)
ORDER BY nome;

-- ============================================================
-- 4. ATUALIZAÇÃO E EXCLUSÃO (DML - UPDATE / DELETE)
-- ============================================================

-- Atualizar o telefone de um assistido
UPDATE assistidos
SET telefone = '53991110005'
WHERE id = 5;

-- Desativar um assistido (soft delete)
UPDATE assistidos
SET ativo = 0
WHERE id = 8;

-- Remover uma matrícula específica
DELETE FROM matriculas
WHERE id_assistido = 8 AND id_oficina = 5;
