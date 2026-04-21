Create DATABASE iStore;


CREATE TABLE User (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      Email VARCHAR(255) NOT NULL,
                      Username VARCHAR(255) NOT NULL,
                      Password VARCHAR(255) NOT NULL,
                      Role VARCHAR(50) NOT NULL
);

-- Table Whitelist
CREATE TABLE Whitelist (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           Email VARCHAR(255) NOT NULL
);

-- Table Store
CREATE TABLE Store (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       Name VARCHAR(255) NOT NULL
);

-- Table Inventory
CREATE TABLE Inventory (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           Store_id BIGINT NOT NULL,
                           Name VARCHAR(255) NOT NULL,
                           FOREIGN KEY (Store_id) REFERENCES Store(id)
);

-- Table Items
CREATE TABLE Items (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       Inventory_id BIGINT NOT NULL,
                       Name VARCHAR(255) NOT NULL,
                       Price DOUBLE NOT NULL,
                       Stock BIGINT NOT NULL,
                       FOREIGN KEY (Inventory_id) REFERENCES Inventory(id)
);

-- Table Employee
CREATE TABLE Employee (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          Username VARCHAR(255) NOT NULL,
                          User_id BIGINT NOT NULL,
                          Store_id BIGINT NOT NULL,
                          FOREIGN KEY (User_id) REFERENCES User(id),
                          FOREIGN KEY (Store_id) REFERENCES Store(id)
);

-- Insert default admin user (password: admin123 hashed)
INSERT INTO User (Email, Username, Password, Role) VALUES ('admin@istore.com', 'admin', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'ADMIN');

-- Insert default whitelisted email
INSERT INTO Whitelist (Email) VALUES ('admin@istore.com');

