-- Script de criação do banco de dados (Gerado via M2T)

CREATE TABLE clinica (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255),
    cnpj VARCHAR(255),
    endereco VARCHAR(255),
    telefone VARCHAR(255),
    horaabertura INT,
    horafechamento INT
);

CREATE TABLE paciente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cpf VARCHAR(255),
    historicoclinico VARCHAR(255)
);

CREATE TABLE medico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crm VARCHAR(255),
    ativo BOOLEAN
);

CREATE TABLE funcionario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matricula VARCHAR(255),
    cargo VARCHAR(255)
);

CREATE TABLE especialidade (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255),
    valorbase DECIMAL(10,2)
);

CREATE TABLE gradehoraria (
    id INT AUTO_INCREMENT PRIMARY KEY,
    diasemana VARCHAR(255),
    horainicio INT,
    horafim INT
);

CREATE TABLE consulta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    datahora VARCHAR(255),
    duracaominutos INT,
    status VARCHAR(255),
    observacoes VARCHAR(255)
);

CREATE TABLE prontuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(255),
    dataabertura VARCHAR(255)
);

CREATE TABLE registroprontuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    anamnese VARCHAR(255),
    diagnostico VARCHAR(255),
    conduta VARCHAR(255)
);

CREATE TABLE receitamedica (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dataemissao VARCHAR(255)
);

CREATE TABLE itemreceita (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medicamento VARCHAR(255),
    dosagem VARCHAR(255),
    instrucoes VARCHAR(255)
);

CREATE TABLE solicitacaoexame (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipoexame VARCHAR(255),
    dataemissao VARCHAR(255),
    status VARCHAR(255),
    laboratorio VARCHAR(255),
    resultado VARCHAR(255)
);

CREATE TABLE pagamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    valor DECIMAL(10,2),
    formapagamento VARCHAR(255),
    datapagamento VARCHAR(255),
    desconto DECIMAL(10,2)
);

CREATE TABLE convenio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255),
    registroans VARCHAR(255),
    percentualcobertura DECIMAL(10,2)
);

