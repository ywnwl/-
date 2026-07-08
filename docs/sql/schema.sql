CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  phone VARCHAR(20),
  role VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE departments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  description VARCHAR(1000),
  location VARCHAR(100),
  status VARCHAR(20) NOT NULL
);

CREATE TABLE doctors (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  department_id BIGINT,
  title VARCHAR(255),
  specialty VARCHAR(255),
  consultation_fee DECIMAL(10,2),
  introduction VARCHAR(1000)
);

CREATE TABLE pharmacists (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  employee_no VARCHAR(255),
  title VARCHAR(255)
);

CREATE TABLE patients (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  gender VARCHAR(255),
  age INT,
  id_card VARCHAR(255),
  address VARCHAR(255),
  medical_card_no VARCHAR(255)
);

CREATE TABLE doctor_schedules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  doctor_id BIGINT NOT NULL,
  work_date DATE,
  time_slot VARCHAR(255),
  total_quota INT,
  available_quota INT,
  status VARCHAR(20)
);

CREATE TABLE medicines (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255),
  specification VARCHAR(255),
  manufacturer VARCHAR(255),
  unit VARCHAR(255),
  price DECIMAL(10,2),
  stock INT,
  status VARCHAR(20)
);

CREATE TABLE appointments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  schedule_id BIGINT NOT NULL,
  appointment_no VARCHAR(255),
  status VARCHAR(30),
  symptom_desc VARCHAR(1000),
  created_at DATETIME
);

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(255),
  patient_id BIGINT NOT NULL,
  order_type VARCHAR(30),
  related_id BIGINT,
  amount DECIMAL(10,2),
  status VARCHAR(30),
  paid_at DATETIME,
  created_at DATETIME
);

CREATE TABLE medical_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  appointment_id BIGINT NOT NULL,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  chief_complaint VARCHAR(1000),
  diagnosis VARCHAR(1000),
  advice VARCHAR(1000),
  created_at DATETIME
);

CREATE TABLE prescriptions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  record_id BIGINT NOT NULL,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  status VARCHAR(30),
  total_amount DECIMAL(10,2),
  created_at DATETIME,
  reviewed_by_id BIGINT,
  reviewed_at DATETIME
);

CREATE TABLE prescription_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  prescription_id BIGINT NOT NULL,
  medicine_id BIGINT NOT NULL,
  quantity INT,
  usage_text VARCHAR(255),
  dosage VARCHAR(255),
  amount DECIMAL(10,2)
);

CREATE TABLE inventory_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  medicine_id BIGINT NOT NULL,
  change_type VARCHAR(255),
  quantity INT,
  before_stock INT,
  after_stock INT,
  operator_id BIGINT,
  remark VARCHAR(255),
  created_at DATETIME
);

CREATE TABLE news (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255),
  content VARCHAR(4000),
  type VARCHAR(20),
  image_url VARCHAR(255),
  link_url VARCHAR(255),
  status VARCHAR(20),
  published_at DATETIME,
  created_at DATETIME
);
