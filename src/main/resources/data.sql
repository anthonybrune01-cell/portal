INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login)
SELECT 'João da Silva','12345678900','joao.silva@example.com','joaosilva','senha123',true,'ADMIN','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '2' HOUR
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'joao.silva@example.com');

INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login)
SELECT 'Maria Oliveira','98765432100','maria.oliveira@example.com','mariaoliveira','senha456',false,'USER','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '30' MINUTE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'maria.oliveira@example.com');

INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login)
SELECT 'Carlos Santos','11122233344','carlos.santos@example.com','carloss','senha789',false,'USER','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '1' DAY
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'carlos.santos@example.com');

INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login)
SELECT 'Ana Pereira','55566677788','ana.pereira@example.com','anap','minhasenha',true,'ADMIN','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '5' MINUTE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'ana.pereira@example.com');

INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login)
SELECT 'Bruno Costa','99988877766','bruno.costa@example.com','brunoc','123456',false,'SUPORTE','Suspensa',CURRENT_TIMESTAMP, NULL
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'bruno.costa@example.com');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Tilápia', 'Oreochromis niloticus', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Tilápia');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Tucunaré', 'Cichla spp.', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Tucunaré');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Piau', 'Leporinus spp.', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Piau');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Dourado', 'Salminus brasiliensis', true, 60.0
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Dourado');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Sardinha', 'Sardinella brasiliensis', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Sardinha');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Cará', 'Geophagus brasiliensis', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Cará');

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo)
SELECT 'Piranha', 'Pygocentrus nattereri', false, NULL
WHERE NOT EXISTS (SELECT 1 FROM especie WHERE nome_comum = 'Piranha');

INSERT INTO areas_pesca (nome, tipo, descricao, coordenadas, ativo, criado_por, data_criacao)
SELECT 'Reserva do Rio Meia Ponte', 'PROIBIDA', 'Trecho de reprodução monitorado pelo órgão ambiental de Goiás. Pesca proibida o ano todo.',
       '[[-16.70,-49.30],[-16.65,-49.25],[-16.60,-49.30],[-16.65,-49.35]]', true, 'Sistema', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM areas_pesca WHERE nome = 'Reserva do Rio Meia Ponte');

INSERT INTO areas_pesca (nome, tipo, descricao, coordenadas, ativo, criado_por, data_criacao)
SELECT 'Trecho liberado do Ribeirão João Leite', 'PERMITIDA', 'Trecho liberado para pesca de linha e caniço, respeitando o tamanho mínimo das espécies.',
       '[[-16.80,-49.20],[-16.75,-49.15],[-16.70,-49.20],[-16.75,-49.25]]', true, 'Sistema', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM areas_pesca WHERE nome = 'Trecho liberado do Ribeirão João Leite');

INSERT INTO areas_pesca (nome, tipo, descricao, coordenadas, ativo, criado_por, data_criacao)
SELECT 'Berçário do Cerrado', 'PRESERVACAO', 'Área de berçário: pesca proibida e navegação em baixa velocidade.',
       '[[-16.78,-49.36],[-16.74,-49.34],[-16.75,-49.30],[-16.79,-49.31]]', true, 'Sistema', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM areas_pesca WHERE nome = 'Berçário do Cerrado');
