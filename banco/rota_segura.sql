CREATE DATABASE IF NOT EXISTS rota_segura
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE rota_segura;

CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS veiculos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(10) NOT NULL UNIQUE,
    modelo VARCHAR(100) NOT NULL,
    ano SMALLINT NOT NULL,
    tipo ENUM('POPULAR', 'SEDAN', 'SUV') NOT NULL,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS locacoes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    veiculo_id INT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NOT NULL,
    data_devolucao_real DATE NULL,
    valor_total DECIMAL(10, 2) NOT NULL,
    status ENUM('ATIVA', 'FINALIZADA') NOT NULL DEFAULT 'ATIVA',
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_locacao_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES clientes(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_locacao_veiculo
        FOREIGN KEY (veiculo_id)
        REFERENCES veiculos(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_locacoes_veiculo_status
ON locacoes (veiculo_id, status);

CREATE INDEX idx_locacoes_cliente
ON locacoes (cliente_id);
