-- Table names are PascalCase with no underscores.
CREATE TABLE AppUser (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL,
    passwordHash VARCHAR(100) NOT NULL,
    fullName     VARCHAR(100) NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    CONSTRAINT UqAppUserUsername UNIQUE (username)
);

CREATE TABLE Customer (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    gstin   VARCHAR(15)  NOT NULL,
    email   VARCHAR(150),
    phone   VARCHAR(20),
    address VARCHAR(300) NOT NULL,
    CONSTRAINT UqCustomerGstin UNIQUE (gstin)
);

CREATE TABLE Part (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    partNumber    VARCHAR(40)    NOT NULL,
    name          VARCHAR(150)   NOT NULL,
    hsnCode       VARCHAR(8)     NOT NULL,
    unitPrice     DECIMAL(12, 2) NOT NULL,
    gstRate       DECIMAL(5, 2)  NOT NULL,
    stockQuantity INT            NOT NULL,
    reorderLevel  INT            NOT NULL,
    version       BIGINT         NOT NULL,
    CONSTRAINT UqPartNumber UNIQUE (partNumber)
);

CREATE TABLE StockMovement (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    partId         BIGINT       NOT NULL,
    quantityChange INT          NOT NULL,
    reason         VARCHAR(200) NOT NULL,
    createdBy      VARCHAR(50)  NOT NULL,
    createdAt      DATETIME(6)  NOT NULL,
    CONSTRAINT FkStockMovementPart FOREIGN KEY (partId) REFERENCES Part (id)
);

CREATE TABLE SalesOrder (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    orderNumber VARCHAR(20),
    customerId  BIGINT         NOT NULL,
    orderDate   DATE           NOT NULL,
    status      VARCHAR(20)    NOT NULL,
    totalAmount DECIMAL(14, 2) NOT NULL,
    createdBy   VARCHAR(50)    NOT NULL,
    version     BIGINT         NOT NULL,
    CONSTRAINT UqSalesOrderNumber UNIQUE (orderNumber),
    CONSTRAINT FkSalesOrderCustomer FOREIGN KEY (customerId) REFERENCES Customer (id)
);

CREATE TABLE SalesOrderItem (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    salesOrderId BIGINT         NOT NULL,
    partId       BIGINT         NOT NULL,
    quantity     INT            NOT NULL,
    unitPrice    DECIMAL(12, 2) NOT NULL,
    lineTotal    DECIMAL(14, 2) NOT NULL,
    CONSTRAINT FkSalesOrderItemOrder FOREIGN KEY (salesOrderId) REFERENCES SalesOrder (id),
    CONSTRAINT FkSalesOrderItemPart FOREIGN KEY (partId) REFERENCES Part (id)
);

-- Invoices copy customer and part details, so later edits never change an issued invoice.
CREATE TABLE Invoice (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoiceNumber   VARCHAR(20),
    salesOrderId    BIGINT         NOT NULL,
    invoiceDate     DATE           NOT NULL,
    customerName    VARCHAR(150)   NOT NULL,
    customerGstin   VARCHAR(15)    NOT NULL,
    customerAddress VARCHAR(300)   NOT NULL,
    taxableAmount   DECIMAL(14, 2) NOT NULL,
    cgstAmount      DECIMAL(14, 2) NOT NULL,
    sgstAmount      DECIMAL(14, 2) NOT NULL,
    igstAmount      DECIMAL(14, 2) NOT NULL,
    totalAmount     DECIMAL(14, 2) NOT NULL,
    CONSTRAINT UqInvoiceNumber UNIQUE (invoiceNumber),
    CONSTRAINT UqInvoiceSalesOrder UNIQUE (salesOrderId),
    CONSTRAINT FkInvoiceSalesOrder FOREIGN KEY (salesOrderId) REFERENCES SalesOrder (id)
);

CREATE TABLE InvoiceItem (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoiceId     BIGINT         NOT NULL,
    partNumber    VARCHAR(40)    NOT NULL,
    partName      VARCHAR(150)   NOT NULL,
    hsnCode       VARCHAR(8)     NOT NULL,
    quantity      INT            NOT NULL,
    unitPrice     DECIMAL(12, 2) NOT NULL,
    gstRate       DECIMAL(5, 2)  NOT NULL,
    taxableAmount DECIMAL(14, 2) NOT NULL,
    taxAmount     DECIMAL(14, 2) NOT NULL,
    CONSTRAINT FkInvoiceItemInvoice FOREIGN KEY (invoiceId) REFERENCES Invoice (id)
);

CREATE INDEX IxSalesOrderStatus ON SalesOrder (status);
CREATE INDEX IxInvoiceDate ON Invoice (invoiceDate);
