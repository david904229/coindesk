DROP TABLE IF EXISTS currency;
CREATE TABLE currency (
	code VARCHAR(10) PRIMARY KEY,
	currency_cn VARCHAR(50) NOT NULL,
	create_time DATETIME default NOW(),
	update_time DATETIME
);

INSERT INTO `currency` (`code`, `currency_cn`) VALUES
('USD', '美金'),
('GBP', '英鎊'),
('EUR', '歐元');