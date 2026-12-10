CREATE DATABASE IF NOT EXISTS middleware_demo CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'middleware_user'@'%' IDENTIFIED BY 'middleware_pass';
GRANT ALL PRIVILEGES ON middleware_demo.* TO 'middleware_user'@'%';
FLUSH PRIVILEGES;
