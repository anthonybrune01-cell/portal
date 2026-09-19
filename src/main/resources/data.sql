INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login) VALUES ('João da Silva','12345678900','joao.silva@example.com','joaosilva','senha123',true,'ADMIN','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '2' HOUR);
INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login) VALUES ('Maria Oliveira','98765432100','maria.oliveira@example.com','mariaoliveira','senha456',false,'USER','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '30' MINUTE);
INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login) VALUES ('Carlos Santos','11122233344','carlos.santos@example.com','carloss','senha789',false,'USER','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '1' DAY);
INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login) VALUES ('Ana Pereira','55566677788','ana.pereira@example.com','anap','minhasenha',true,'ADMIN','Ativa',CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '5' MINUTE);
INSERT INTO usuario (nome, cpf, email, login, senha, is_admin, role, status, data_criacao, last_login) VALUES ('Bruno Costa','99988877766','bruno.costa@example.com','brunoc','123456',false,'SUPORTE','Suspensa',CURRENT_TIMESTAMP, NULL);

INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Tilápia', 'Oreochromis niloticus', false, NULL);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Tucunaré', 'Cichla spp.', false, NULL);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Piau', 'Leporinus spp.', false, NULL);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Dourado', 'Salminus brasiliensis', true, 60.0);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Sardinha', 'Sardinella brasiliensis', false, NULL);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Cará', 'Geophagus brasiliensis', false, NULL);
INSERT INTO especie (nome_comum, nome_cientifico, protegida, tamanho_minimo) VALUES ('Piranha', 'Pygocentrus nattereri', false, NULL);
