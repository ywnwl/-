INSERT INTO users (username,password,real_name,phone,role,status,created_at) VALUES
('admin','admin123','系统管理员','13800000000','ADMIN','ACTIVE',NOW()),
('patient','patient123','初始病人','13800000001','PATIENT','ACTIVE',NOW()),
('doctor','doctor123','张医生','13800000002','DOCTOR','ACTIVE',NOW()),
('pharmacist','pharmacist123','李药师','13800000003','PHARMACIST','ACTIVE',NOW());

INSERT INTO departments (name,description,location,status) VALUES
('心内科','心内科提供专业门诊诊疗服务。','门诊楼三层','ACTIVE'),
('呼吸科','呼吸科提供专业门诊诊疗服务。','门诊楼二层','ACTIVE'),
('儿科','儿科提供专业门诊诊疗服务。','门诊楼一层','ACTIVE');

INSERT INTO doctors (user_id,department_id,title,specialty,consultation_fee,introduction) VALUES
(3,1,'主任医师','心血管疾病',20.00,'擅长心血管常见病诊疗。');

INSERT INTO patients (user_id,gender,age,medical_card_no) VALUES
(2,'男',30,'MC100001');

INSERT INTO pharmacists (user_id,employee_no,title) VALUES
(4,'PH1001','主管药师');

INSERT INTO medicines (name,specification,manufacturer,unit,price,stock,status) VALUES
('阿莫西林胶囊','0.25g*24粒','京华制药','盒',18.50,200,'ACTIVE'),
('布洛芬片','0.2g*24片','京华制药','盒',12.80,180,'ACTIVE'),
('感冒灵颗粒','10g*9袋','京华制药','盒',16.00,160,'ACTIVE'),
('硝酸甘油片','0.5mg*100片','京华制药','瓶',28.00,90,'ACTIVE'),
('氯雷他定片','10mg*6片','京华制药','盒',22.00,120,'ACTIVE'),
('维生素C片','100mg*100片','京华制药','瓶',9.90,260,'ACTIVE');

INSERT INTO news (title,content,type,status,published_at,created_at) VALUES
('智慧门诊服务流程升级','预约、诊断、发药全流程联动。','NEWS','ACTIVE',NOW(),NOW()),
('门诊预约缴费提醒','预约成功后请在订单页面完成缴费，缴费后号源正式生效。','NOTICE','ACTIVE',NOW(),NOW()),
('京华智慧医院门户上线','大图轮播展示医院形象和智慧服务。','BANNER','ACTIVE',NOW(),NOW());
