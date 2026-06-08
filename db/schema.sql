CREATE DATABASE IF NOT EXISTS reserva_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE reserva_db;

CREATE TABLE IF NOT EXISTS usuarios (
id INT NOT NULL AUTO_INCREMENT,
nome VARCHAR(255) NOT NULL,
email VARCHAR(255) NOT NULL,
telefone VARCHAR(20),
perfil ENUM('ESTUDANTE', 'PROFESSOR', 'ADMINISTRADOR') NOT NULL,
PRIMARY KEY (id),
UNIQUE KEY uq_usuarios_email (email)
);

CREATE TABLE IF NOT EXISTS salas (
id INT NOT NULL AUTO_INCREMENT,
nome VARCHAR(255) NOT NULL,
capacidade INT UNSIGNED NOT NULL,
tipo VARCHAR(100) NOT NULL,
localizacao VARCHAR(255) NOT NULL,
PRIMARY KEY (id),
UNIQUE KEY uq_salas_nome (nome)
);

CREATE TABLE IF NOT EXISTS equipamentos (
id INT NOT NULL AUTO_INCREMENT,
nome VARCHAR(255) NOT NULL,
patrimonio VARCHAR(100) NOT NULL,
status ENUM('DISPONIVEL', 'MANUTENCAO') NOT NULL,
PRIMARY KEY (id),
UNIQUE KEY uq_equipamentos_patrimonio (patrimonio)
);

CREATE TABLE IF NOT EXISTS agendamentos (
id INT NOT NULL AUTO_INCREMENT,
usuario_id INT NOT NULL,
sala_id INT NOT NULL,
data_reserva DATE NOT NULL,
hora_inicio TIME NOT NULL,
hora_fim TIME NOT NULL,
status ENUM('CONFIRMADO', 'CANCELADO') NOT NULL,
objetivo TEXT,
criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

PRIMARY KEY (id),

CONSTRAINT fk_agendamentos_usuario
    FOREIGN KEY (usuario_id)
    REFERENCES usuarios(id)
    ON DELETE CASCADE,

CONSTRAINT fk_agendamentos_sala
    FOREIGN KEY (sala_id)
    REFERENCES salas(id)
    ON DELETE CASCADE,

CONSTRAINT chk_horario
    CHECK (hora_inicio < hora_fim)


);

CREATE TABLE IF NOT EXISTS agendamento_equipamentos (
agendamento_id INT NOT NULL,
equipamento_id INT NOT NULL,


PRIMARY KEY (agendamento_id, equipamento_id),

CONSTRAINT fk_ae_agendamento
    FOREIGN KEY (agendamento_id)
    REFERENCES agendamentos(id)
    ON DELETE CASCADE,

CONSTRAINT fk_ae_equipamento
    FOREIGN KEY (equipamento_id)
    REFERENCES equipamentos(id)
    ON DELETE CASCADE


);

CREATE INDEX idx_agendamentos_data
ON agendamentos(data_reserva);

CREATE INDEX idx_agendamentos_sala
ON agendamentos(sala_id);

CREATE OR REPLACE VIEW vw_agendamentos_detalhados AS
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
INNER JOIN usuarios u ON a.usuario_id = u.id
INNER JOIN salas s ON a.sala_id = s.id;

INSERT INTO usuarios (nome, email, telefone, perfil) VALUES
('João Gabriel', '[joao.gabriel@ucb.br](mailto:joao.gabriel@ucb.br)', '(61) 98888-1111', 'ADMINISTRADOR'),
('Maria Silva', '[maria.silva@ucb.br](mailto:maria.silva@ucb.br)', '(61) 98888-2222', 'PROFESSOR'),
('Lucas Souza', '[lucas.souza@estudante.ucb.br](mailto:lucas.souza@estudante.ucb.br)', '(61) 98888-3333', 'ESTUDANTE'),
('Ana Oliveira', '[ana.oliveira@estudante.ucb.br](mailto:ana.oliveira@estudante.ucb.br)', '(61) 98888-4444', 'ESTUDANTE');

INSERT INTO salas (nome, capacidade, tipo, localizacao) VALUES
('Laboratório de Informática 1', 30, 'Laboratório', 'Bloco C - Sala 202'),
('Laboratório de Hardware', 20, 'Laboratório', 'Bloco C - Sala 204'),
('Auditório Principal', 120, 'Auditório', 'Bloco Central - Térreo'),
('Sala de Aula 101', 40, 'Sala de Aula', 'Bloco A - Sala 101'),
('Sala de Estudo Grupo A', 8, 'Sala de Estudos', 'Biblioteca - 1º Andar');

INSERT INTO equipamentos (nome, patrimonio, status) VALUES
('Projetor Epson PowerLite', 'PAT-10023', 'DISPONIVEL'),
('Notebook Dell Latitude 3420', 'PAT-10024', 'DISPONIVEL'),
('Kit Caixas de Som Bluetooth', 'PAT-10025', 'MANUTENCAO'),
('Kit Arduino Uno com Sensores', 'PAT-10026', 'DISPONIVEL'),
('Projetor BenQ MH560', 'PAT-10027', 'DISPONIVEL');
