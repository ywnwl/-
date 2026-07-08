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

INSERT INTO departments (name,description,location,status) VALUES
('消化内科','消化系统常见病、胃肠疾病和肝胆疾病门诊诊疗。','门诊楼三层A区','ACTIVE'),
('神经内科','头痛、眩晕、脑血管疾病和神经系统疾病诊疗。','门诊楼四层B区','ACTIVE'),
('骨科','关节、脊柱、创伤及运动损伤相关疾病诊疗。','门诊楼二层C区','ACTIVE'),
('皮肤科','皮炎、湿疹、过敏性疾病及常见皮肤问题诊疗。','门诊楼一层D区','ACTIVE'),
('妇产科','妇科常见病、孕产咨询和围产期保健服务。','门诊楼五层A区','ACTIVE'),
('中医科','中医内科调理、针灸推拿和慢病管理服务。','门诊楼四层C区','ACTIVE');

INSERT INTO users (username,password,real_name,phone,role,status,created_at) VALUES
('doctor_wang','doctor123','王医生','13800001001','DOCTOR','ACTIVE',NOW()),
('doctor_chen','doctor123','陈医生','13800001002','DOCTOR','ACTIVE',NOW()),
('doctor_zhao','doctor123','赵医生','13800001003','DOCTOR','ACTIVE',NOW()),
('doctor_liu','doctor123','刘医生','13800001004','DOCTOR','ACTIVE',NOW()),
('doctor_sun','doctor123','孙医生','13800001005','DOCTOR','ACTIVE',NOW()),
('pharmacist_wu','pharmacist123','吴药师','13800002001','PHARMACIST','ACTIVE',NOW()),
('pharmacist_sun','pharmacist123','孙药师','13800002002','PHARMACIST','ACTIVE',NOW()),
('patient_liu','patient123','刘女士','13800003001','PATIENT','ACTIVE',NOW()),
('patient_wang','patient123','王先生','13800003002','PATIENT','ACTIVE',NOW()),
('patient_chen','patient123','陈同学','13800003003','PATIENT','ACTIVE',NOW());

INSERT INTO patients (user_id,gender,age,id_card,address,medical_card_no) VALUES
((SELECT id FROM users WHERE username='patient_liu'),'女',34,'110101199201010021','北京市朝阳区','MC100101'),
((SELECT id FROM users WHERE username='patient_wang'),'男',45,'110101198102020033','北京市海淀区','MC100102'),
((SELECT id FROM users WHERE username='patient_chen'),'男',12,'110101201402020044','北京市西城区','MC100103');

INSERT INTO doctors (user_id,department_id,title,specialty,consultation_fee,introduction) VALUES
((SELECT id FROM users WHERE username='doctor_wang'),(SELECT id FROM departments WHERE name='呼吸科'),'副主任医师','呼吸系统感染、慢阻肺、哮喘',25.00,'长期从事呼吸系统疾病门诊诊疗。'),
((SELECT id FROM users WHERE username='doctor_chen'),(SELECT id FROM departments WHERE name='儿科'),'主治医师','儿童发热、咳嗽、消化不良',18.00,'擅长儿童常见病和儿童保健咨询。'),
((SELECT id FROM users WHERE username='doctor_zhao'),(SELECT id FROM departments WHERE name='消化内科'),'主任医师','胃炎、胃溃疡、肝胆疾病',28.00,'擅长消化内镜评估及消化系统慢病管理。'),
((SELECT id FROM users WHERE username='doctor_liu'),(SELECT id FROM departments WHERE name='神经内科'),'副主任医师','脑血管病、头痛、眩晕',30.00,'专注神经系统常见疾病诊断与随访。'),
((SELECT id FROM users WHERE username='doctor_sun'),(SELECT id FROM departments WHERE name='骨科'),'主治医师','关节疼痛、腰椎疾病、运动损伤',22.00,'擅长骨科门诊常见病处理及康复建议。');

INSERT INTO pharmacists (user_id,employee_no,title) VALUES
((SELECT id FROM users WHERE username='pharmacist_wu'),'PH1002','主管药师'),
((SELECT id FROM users WHERE username='pharmacist_sun'),'PH1003','药师');

INSERT INTO doctor_schedules (doctor_id,work_date,time_slot,total_quota,available_quota,status)
SELECT d.id, CURDATE() + INTERVAL x.day_offset DAY, x.time_slot, x.quota, x.quota, 'AVAILABLE'
FROM doctors d
JOIN users u ON u.id = d.user_id
JOIN (
  SELECT 1 day_offset, '上午' time_slot, 28 quota UNION ALL SELECT 1, '下午', 24
  UNION ALL SELECT 2, '上午', 30 UNION ALL SELECT 2, '下午', 25
  UNION ALL SELECT 3, '上午', 26
) x
WHERE u.username IN ('doctor_wang','doctor_chen','doctor_zhao','doctor_liu','doctor_sun');

INSERT INTO medicines (name,specification,manufacturer,unit,price,stock,status) VALUES
('奥美拉唑肠溶胶囊','20mg*14粒','京华制药','盒',19.80,150,'ACTIVE'),
('蒙脱石散','3g*10袋','京华制药','盒',15.20,130,'ACTIVE'),
('阿司匹林肠溶片','100mg*30片','京华制药','盒',21.60,170,'ACTIVE'),
('缬沙坦胶囊','80mg*28粒','京华制药','盒',36.50,110,'ACTIVE'),
('炉甘石洗剂','100ml','京华制药','瓶',13.50,95,'ACTIVE'),
('云南白药气雾剂','85g+30g','京华制药','盒',45.00,80,'ACTIVE');

INSERT INTO news (title,content,type,status,published_at,created_at) VALUES
('多科室门诊号源开放','心内科、呼吸科、儿科、消化内科、神经内科等科室已开放未来三日预约号源。','NEWS','ACTIVE',NOW(),NOW()),
('药房发药窗口服务时间','门诊药房工作时间为每日 08:00-17:30，请完成处方缴费后前往窗口取药。','NOTICE','ACTIVE',NOW(),NOW()),
('专科门诊服务升级','系统支持多科室医生排班、患者在线预约、医生诊断开方、药师审方发药。','BANNER','ACTIVE',NOW(),NOW());
