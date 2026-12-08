/*
 * Script do banco de dados do Petshop Bichin (Versao 3)
 * Cria o banco "petshop", as tabelas e insere os dados iniciais
 * (os mesmos dados que antes ficavam nos arquivos .txt da pasta dados)
 *
 * ATENCAO: o DROP DATABASE apaga o banco inteiro antes de recriar.
 * Rodar o script de novo volta o banco para os dados iniciais.
 */

DROP DATABASE IF EXISTS petshop;
CREATE DATABASE petshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; -- utf8mb4 para aceitar acentos (João, Siamês...)
USE petshop;

/*
 * ========================================
 * TABELAS
 * A ordem importa: uma tabela so pode apontar (FOREIGN KEY) para outra que ja exista
 * - cliente e servico nao dependem de ninguem
 * - pet depende de cliente (dono)
 * - servico_prestado depende de pet e de servico
 * Os ids nao sao AUTO_INCREMENT porque o sistema ja informa o id ao cadastrar
 * ========================================
 */

-- Classe Cliente
CREATE TABLE cliente (
    id       INT          NOT NULL,
    nome     VARCHAR(100) NOT NULL,
    telefone VARCHAR(20),
    PRIMARY KEY (id)
);

/*
 * Classe Servico (abstrata) e suas filhas ServicoInterno e ServicoExterno
 * Banco relacional nao tem heranca, entao as tres classes ficam em UMA tabela so:
 * - colunas comuns (id, descricao, valor) servem para os dois tipos
 * - a coluna tipo diz qual classe filha o repository deve criar ao ler a linha
 * - crmv so e preenchido no INTERNO e valor_terceirizado so no EXTERNO (no outro tipo fica NULL)
 */
CREATE TABLE servico (
    id                 INT           NOT NULL,
    descricao          VARCHAR(100)  NOT NULL,
    valor              DECIMAL(10,2) NOT NULL,
    tipo               VARCHAR(10)   NOT NULL,
    crmv               VARCHAR(20),
    valor_terceirizado DECIMAL(10,2),
    PRIMARY KEY (id),
    CHECK (tipo IN ('INTERNO', 'EXTERNO')) -- impede gravar um tipo que nao existe no sistema
);

/*
 * Classe Pet
 * especie guarda o nome da constante do enum Especie (GATO, PASSARO, CAO, PEIXE):
 * no Java grava com especie.name() e le com Especie.valueOf(...)
 * id_cliente e a chave estrangeira para o dono: no objeto Pet vira o atributo cliente
 */
CREATE TABLE pet (
    id         INT          NOT NULL,
    nome       VARCHAR(100) NOT NULL,
    especie    VARCHAR(10)  NOT NULL,
    raca       VARCHAR(50),
    nascimento DATE,
    id_cliente INT          NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_cliente) REFERENCES cliente (id) -- nao deixa cadastrar pet de cliente inexistente nem apagar cliente que tem pet
);

/*
 * Classe ServicoPrestado
 * id_pet e id_servico sao chaves estrangeiras: no objeto viram os atributos pet e servico
 */
CREATE TABLE servico_prestado (
    id            INT           NOT NULL,
    id_pet        INT           NOT NULL,
    id_servico    INT           NOT NULL,
    valor_cobrado DECIMAL(10,2) NOT NULL,
    data          DATE          NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_pet)     REFERENCES pet (id),
    FOREIGN KEY (id_servico) REFERENCES servico (id)
);

/*
 * ========================================
 * DADOS INICIAIS
 * Mesma ordem das tabelas (por causa das chaves estrangeiras)
 * Datas no formato do MySQL: 'aaaa-mm-dd'
 * ========================================
 */

INSERT INTO cliente (id, nome, telefone) VALUES
    (1, 'João da Silva',     '(37) 99988-9988'),
    (2, 'Maria de Oliveira', '(37) 99812-3456'),
    (3, 'Carlos Souza',      '(31) 98765-4321'),
    (4, 'Ana Maria Pereira', '(37) 99901-2233'),
    (5, 'Pedro Santos',      '(35) 99777-6655');

INSERT INTO servico (id, descricao, valor, tipo, crmv, valor_terceirizado) VALUES
    (1, 'Banho',                 50.00, 'INTERNO', '1234', NULL),
    (2, 'Tosa',                  70.00, 'INTERNO', '4567', NULL),
    (3, 'Banho e Tosa',         110.00, 'INTERNO', '7654', NULL),
    (4, 'Corte de Unhas',        25.00, 'INTERNO', '4321', NULL),
    (5, 'Consulta Veterinária', 150.00, 'INTERNO', '1234', NULL),
    (6, 'Vacinação',             90.00, 'INTERNO', '4567', NULL),
    (7, 'Acupuntura',            40.00, 'EXTERNO', NULL,   80.00);

INSERT INTO pet (id, nome, especie, raca, nascimento, id_cliente) VALUES
    (1, 'Rex',  'CAO',     'Labrador',  '2019-03-15', 1),
    (2, 'Mimi', 'GATO',    'Siamês',    '2021-07-02', 2),
    (3, 'Thor', 'CAO',     'SRD',       '2020-11-20', 2),
    (4, 'Piu',  'PASSARO', 'Calopsita', '2023-01-10', 3),
    (5, 'Nemo', 'PEIXE',   'Betta',     '2024-05-05', 4),
    (6, 'Luna', 'GATO',    'Persa',     '2018-09-28', 4),
    (7, 'Bob',  'CAO',     'Poodle',    '2017-12-12', 5);

INSERT INTO servico_prestado (id, id_pet, id_servico, valor_cobrado, data) VALUES
    (1, 1, 1,  50.00, '2026-08-05'),
    (2, 1, 2,  65.00, '2026-08-05'),
    (3, 2, 3, 110.00, '2026-08-12'),
    (4, 3, 5, 150.00, '2026-08-20'),
    (5, 3, 6,  90.00, '2026-09-03'),
    (6, 4, 4,  25.00, '2026-09-15'),
    (7, 6, 1,  45.00, '2026-10-01'),
    (8, 7, 3, 100.00, '2026-10-10'),
    (9, 2, 4,  25.00, '2026-10-22');
