IF DB_ID(N'HospitalManagement') IS NULL
BEGIN
    EXEC(N'CREATE DATABASE [HospitalManagement]');
END;
GO

USE [HospitalManagement];
GO
USE [master];
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'hms_user')
BEGIN
    CREATE LOGIN [hms_user] WITH PASSWORD = '123456';
END;
GO

USE [HospitalManagement];
IF USER_ID(N'hms_user') IS NULL
    CREATE USER [hms_user] FOR LOGIN [hms_user];

IF NOT EXISTS (
    SELECT 1
    FROM sys.database_role_members AS drm
    JOIN sys.database_principals AS role_principal
      ON role_principal.principal_id = drm.role_principal_id
    JOIN sys.database_principals AS member_principal
      ON member_principal.principal_id = drm.member_principal_id
    WHERE role_principal.name = N'db_datareader'
      AND member_principal.name = N'hms_user'
)
    ALTER ROLE [db_datareader] ADD MEMBER [hms_user];

IF NOT EXISTS (
    SELECT 1
    FROM sys.database_role_members AS drm
    JOIN sys.database_principals AS role_principal
      ON role_principal.principal_id = drm.role_principal_id
    JOIN sys.database_principals AS member_principal
      ON member_principal.principal_id = drm.member_principal_id
    WHERE role_principal.name = N'db_datawriter'
      AND member_principal.name = N'hms_user'
)
    ALTER ROLE [db_datawriter] ADD MEMBER [hms_user];
GO

-- 1. Bảng Bác sĩ
IF OBJECT_ID(N'dbo.Doctors', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Doctors (
        doctor_id VARCHAR(10) PRIMARY KEY,
        full_name NVARCHAR(100) NOT NULL,
        specialty NVARCHAR(100),
        phone VARCHAR(15),
        shift NVARCHAR(50) NOT NULL
            CONSTRAINT DF_Doctors_shift DEFAULT N'Sáng (07:00 - 12:00)',
        status NVARCHAR(50) NOT NULL
            CONSTRAINT DF_Doctors_status DEFAULT N'Đang trực'
    );
END;
GO

-- Thêm hai cột này nếu database cũ chưa có thông tin ca trực và trạng thái.
IF COL_LENGTH(N'dbo.Doctors', N'shift') IS NULL
    ALTER TABLE dbo.Doctors ADD shift NVARCHAR(50) NOT NULL
        CONSTRAINT DF_Doctors_shift DEFAULT N'Sáng (07:00 - 12:00)' WITH VALUES;
IF COL_LENGTH(N'dbo.Doctors', N'status') IS NULL
    ALTER TABLE dbo.Doctors ADD status NVARCHAR(50) NOT NULL
        CONSTRAINT DF_Doctors_status DEFAULT N'Đang trực' WITH VALUES;
GO

-- 2. Bảng Bệnh nhân
IF OBJECT_ID(N'dbo.Patients', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Patients (
        patient_id VARCHAR(10) PRIMARY KEY,
        full_name NVARCHAR(100) NOT NULL,
        dob DATE,
        gender NVARCHAR(10),
        phone VARCHAR(15),
        address NVARCHAR(255)
    );
END;
GO

-- 3. Bảng Lịch khám
IF OBJECT_ID(N'dbo.Appointments', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Appointments (
        appointment_id INT IDENTITY(1,1) PRIMARY KEY,
        patient_id VARCHAR(10) NOT NULL,
        doctor_id VARCHAR(10) NOT NULL,
        appointment_date DATETIME NOT NULL,
        status NVARCHAR(50) NOT NULL CONSTRAINT DF_Appointments_status DEFAULT N'Chờ khám',
        note NVARCHAR(MAX),
        FOREIGN KEY (patient_id) REFERENCES dbo.Patients(patient_id),
        FOREIGN KEY (doctor_id) REFERENCES dbo.Doctors(doctor_id)
    );
END;
GO

-- Nới cột ghi chú trên database cũ để lưu được nội dung dài.
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID(N'dbo.Appointments')
      AND name = N'note'
      AND max_length <> -1
)
    ALTER TABLE dbo.Appointments ALTER COLUMN note NVARCHAR(MAX) NULL;
GO

-- 4. Bảng Hồ sơ bệnh án
IF OBJECT_ID(N'dbo.MedicalRecords', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.MedicalRecords (
        record_id INT IDENTITY(1,1) PRIMARY KEY,
        appointment_id INT NOT NULL UNIQUE,
        patient_id VARCHAR(10) NOT NULL,
        doctor_id VARCHAR(10) NOT NULL,
        symptoms NVARCHAR(MAX),
        diagnosis NVARCHAR(MAX),
        prescription NVARCHAR(MAX),
        created_at DATETIME NOT NULL CONSTRAINT DF_MedicalRecords_created_at DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (appointment_id) REFERENCES dbo.Appointments(appointment_id),
        FOREIGN KEY (patient_id) REFERENCES dbo.Patients(patient_id),
        FOREIGN KEY (doctor_id) REFERENCES dbo.Doctors(doctor_id)
    );
END;
GO

-- Nới các trường văn bản nếu database cũ đang dùng giới hạn ký tự cố định.
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.MedicalRecords') AND name = N'symptoms' AND max_length <> -1)
    ALTER TABLE dbo.MedicalRecords ALTER COLUMN symptoms NVARCHAR(MAX) NULL;
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.MedicalRecords') AND name = N'diagnosis' AND max_length <> -1)
    ALTER TABLE dbo.MedicalRecords ALTER COLUMN diagnosis NVARCHAR(MAX) NULL;
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(N'dbo.MedicalRecords') AND name = N'prescription' AND max_length <> -1)
    ALTER TABLE dbo.MedicalRecords ALTER COLUMN prescription NVARCHAR(MAX) NULL;
GO

IF OBJECT_ID(N'dbo.Users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Users (
        user_id INT PRIMARY KEY IDENTITY(1,1),
        username VARCHAR(50) UNIQUE NOT NULL,
        password VARCHAR(100) NOT NULL,
        full_name NVARCHAR(100) NOT NULL,
        role NVARCHAR(30) NOT NULL
    );
END;
GO

-- Tài khoản mẫu để đăng nhập ứng dụng sau khi dựng database.
IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'admin')
    INSERT INTO Users (username, password, full_name, role)
    VALUES ('admin', '123456', N'Quản trị viên', N'ADMIN');

IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'bacsi')
    INSERT INTO Users (username, password, full_name, role)
    VALUES ('bacsi', '123456', N'PGS. Tống Văn Thiện', N'Bác sĩ');

IF OBJECT_ID(N'dbo.Invoices', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Invoices (
        invoice_id INT IDENTITY(1,1) PRIMARY KEY,
        patient_id VARCHAR(10) NOT NULL,
        service_details NVARCHAR(MAX) NOT NULL,
        total_amount DECIMAL(18, 0) NOT NULL,
        status NVARCHAR(50) NOT NULL CONSTRAINT DF_Invoices_status DEFAULT N'Chưa thanh toán',
        created_date DATE NOT NULL CONSTRAINT DF_Invoices_created_date DEFAULT GETDATE(),
        FOREIGN KEY (patient_id) REFERENCES dbo.Patients(patient_id)
    );
END;
GO

-- Nới cột dịch vụ để không cắt mất nội dung hóa đơn dài.
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID(N'dbo.Invoices')
      AND name = N'service_details'
      AND max_length <> -1
)
    ALTER TABLE dbo.Invoices ALTER COLUMN service_details NVARCHAR(MAX) NOT NULL;
GO
