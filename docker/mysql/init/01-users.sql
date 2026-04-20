CREATE USER IF NOT EXISTS 'user'@'%' IDENTIFIED BY 'password';
CREATE USER IF NOT EXISTS 'reader'@'%' IDENTIFIED BY 'password';

GRANT ALL PRIVILEGES ON working_log.* TO 'user'@'%';
GRANT SELECT ON working_log.* TO 'reader'@'%';

FLUSH PRIVILEGES;
