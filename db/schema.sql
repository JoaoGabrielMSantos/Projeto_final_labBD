-- Habilitar suporte a chaves estrangeiras no SQLite
PRAGMA foreign_keys = ON;

-- =========================================================================
-- 1. ESTRUTURA DE TABELAS (DDL)
-- =========================================================================

-- Tabela de Usuários
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    telefone TEXT,
    perfil TEXT NOT NULL CHECK (perfil IN ('ESTUDANTE', 'PROFESSOR', 'ADMINISTRADOR'))
);

-- Tabela de Salas
CREATE TABLE IF NOT EXISTS salas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    capacidade INTEGER NOT NULL CHECK (capacidade > 0),
    tipo TEXT NOT NULL,
    localizacao TEXT NOT NULL
);

-- Tabela de Equipamentos
CREATE TABLE IF NOT EXISTS equipamentos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    patrimonio TEXT NOT NULL UNIQUE,
    status TEXT NOT NULL CHECK (status IN ('DISPONIVEL', 'MANUTENCAO'))
);

-- Tabela de Agendamentos
CREATE TABLE IF NOT EXISTS agendamentos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    sala_id INTEGER NOT NULL,
    data_reserva TEXT NOT NULL, -- Formato: YYYY-MM-DD
    hora_inicio TEXT NOT NULL, -- Formato: HH:MM
    hora_fim TEXT NOT NULL,   -- Formato: HH:MM
    status TEXT NOT NULL CHECK (status IN ('CONFIRMADO', 'CANCELADO')),
    objetivo TEXT,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (sala_id) REFERENCES salas(id) ON DELETE CASCADE
);

-- Tabela Associativa N:N (Agendamentos e Equipamentos)
CREATE TABLE IF NOT EXISTS agendamento_equipamentos (
    agendamento_id INTEGER NOT NULL,
    equipamento_id INTEGER NOT NULL,
    PRIMARY KEY (agendamento_id, equipamento_id),
    FOREIGN KEY (agendamento_id) REFERENCES agendamentos(id) ON DELETE CASCADE,
    FOREIGN KEY (equipamento_id) REFERENCES equipamentos(id) ON DELETE CASCADE
);

-- =========================================================================
-- 2. ÍNDICES (Otimização de Consultas)
-- =========================================================================
CREATE INDEX IF NOT EXISTS idx_agendamentos_data ON agendamentos(data_reserva);
CREATE INDEX IF NOT EXISTS idx_agendamentos_sala ON agendamentos(sala_id);
CREATE INDEX IF NOT EXISTS idx_equipamentos_patrimonio ON equipamentos(patrimonio);

-- =========================================================================
-- 3. VISÕES (VIEWS)
-- =========================================================================
-- View detalhada para listagem amigável de agendamentos no sistema
CREATE VIEW IF NOT EXISTS vw_agendamentos_detalhados AS
SELECT 
    a.id AS agendamento_id,
    a.data_reserva,
    a.hora_inicio,
    a.hora_fim,
    a.status AS agendamento_status,
    a.objetivo,
    u.id AS usuario_id,
    u.nome AS usuario_nome,
    u.email AS usuario_email,
    u.perfil AS usuario_perfil,
    s.id AS sala_id,
    s.nome AS sala_nome,
    s.tipo AS sala_tipo,
    s.localizacao AS sala_localizacao
FROM agendamentos a
JOIN usuarios u ON a.usuario_id = u.id
JOIN salas s ON a.sala_id = s.id;

-- =========================================================================
-- 4. DADOS INICIAIS (SEED DATA)
-- =========================================================================

-- Inserir Usuários Iniciais
INSERT INTO usuarios (nome, email, telefone, perfil) VALUES 
('João Gabriel', 'joao.gabriel@ucb.br', '(61) 98888-1111', 'ADMINISTRADOR'),
('Maria Silva', 'maria.silva@ucb.br', '(61) 98888-2222', 'PROFESSOR'),
('Lucas Souza', 'lucas.souza@estudante.ucb.br', '(61) 98888-3333', 'ESTUDANTE'),
('Ana Oliveira', 'ana.oliveira@estudante.ucb.br', '(61) 98888-4444', 'ESTUDANTE')
ON CONFLICT(email) DO NOTHING;

-- Inserir Salas Iniciais
INSERT INTO salas (nome, capacidade, tipo, localizacao) VALUES 
('Laboratório de Informática 1', 30, 'Laboratório', 'Bloco C - Sala 202'),
('Laboratório de Hardware', 20, 'Laboratório', 'Bloco C - Sala 204'),
('Auditório Principal', 120, 'Auditório', 'Bloco Central - Térreo'),
('Sala de Aula 101', 40, 'Sala de Aula', 'Bloco A - Sala 101'),
('Sala de Estudo Grupo A', 8, 'Sala de Estudos', 'Biblioteca - 1º Andar')
ON CONFLICT(nome) DO NOTHING;

-- Inserir Equipamentos Iniciais
INSERT INTO equipamentos (nome, patrimonio, status) VALUES 
('Projetor Epson PowerLite', 'PAT-10023', 'DISPONIVEL'),
('Notebook Dell Latitude 3420', 'PAT-10024', 'DISPONIVEL'),
('Kit Caixas de Som Bluetooth', 'PAT-10025', 'MANUTENCAO'),
('Kit Arduino Uno com Sensores', 'PAT-10026', 'DISPONIVEL'),
('Projetor BenQ MH560', 'PAT-10027', 'DISPONIVEL')
ON CONFLICT(patrimonio) DO NOTHING;
