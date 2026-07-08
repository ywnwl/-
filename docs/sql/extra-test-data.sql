SET NAMES utf8mb4;

DELETE FROM doctor_schedules
WHERE doctor_id IN (
  SELECT d.id FROM doctors d JOIN users u ON u.id = d.user_id
  WHERE u.username IN ('doctor_wang','doctor_chen','doctor_zhao','doctor_liu','doctor_sun')
);
DELETE FROM doctors
WHERE user_id IN (
  SELECT id FROM users
  WHERE username IN ('doctor_wang','doctor_chen','doctor_zhao','doctor_liu','doctor_sun')
);
DELETE FROM pharmacists
WHERE user_id IN (
  SELECT id FROM users
  WHERE username IN ('pharmacist_wu','pharmacist_sun')
);
DELETE FROM patients
WHERE user_id IN (
  SELECT id FROM users
  WHERE username IN ('patient_liu','patient_wang','patient_chen')
);
DELETE FROM medicines WHERE name LIKE '%?%' OR specification LIKE '%?%' OR manufacturer LIKE '%?%' OR unit LIKE '%?%';
DELETE FROM news WHERE title LIKE '%?%' OR content LIKE '%?%';
DELETE FROM departments WHERE name LIKE '%?%' OR description LIKE '%?%' OR location LIKE '%?%';

INSERT INTO departments (name, description, location, status)
SELECT '消化内科', '消化系统常见病、胃肠疾病和肝胆疾病门诊诊疗。', '门诊楼三层A区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '消化内科');
INSERT INTO departments (name, description, location, status)
SELECT '神经内科', '头痛、眩晕、脑血管疾病和神经系统疾病诊疗。', '门诊楼四层B区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '神经内科');
INSERT INTO departments (name, description, location, status)
SELECT '骨科', '关节、脊柱、创伤及运动损伤相关疾病诊疗。', '门诊楼二层C区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '骨科');
INSERT INTO departments (name, description, location, status)
SELECT '皮肤科', '皮炎、湿疹、过敏性疾病及常见皮肤问题诊疗。', '门诊楼一层D区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '皮肤科');
INSERT INTO departments (name, description, location, status)
SELECT '妇产科', '妇科常见病、孕产咨询和围产期保健服务。', '门诊楼五层A区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '妇产科');
INSERT INTO departments (name, description, location, status)
SELECT '中医科', '中医内科调理、针灸推拿和慢病管理服务。', '门诊楼四层C区', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name = '中医科');

INSERT INTO users (username, password, real_name, phone, role, status, created_at) VALUES
('doctor_wang', 'doctor123', '王医生', '13800001001', 'DOCTOR', 'ACTIVE', NOW()),
('doctor_chen', 'doctor123', '陈医生', '13800001002', 'DOCTOR', 'ACTIVE', NOW()),
('doctor_zhao', 'doctor123', '赵医生', '13800001003', 'DOCTOR', 'ACTIVE', NOW()),
('doctor_liu', 'doctor123', '刘医生', '13800001004', 'DOCTOR', 'ACTIVE', NOW()),
('doctor_sun', 'doctor123', '孙医生', '13800001005', 'DOCTOR', 'ACTIVE', NOW()),
('pharmacist_wu', 'pharmacist123', '吴药师', '13800002001', 'PHARMACIST', 'ACTIVE', NOW()),
('pharmacist_sun', 'pharmacist123', '孙药师', '13800002002', 'PHARMACIST', 'ACTIVE', NOW()),
('patient_liu', 'patient123', '刘女士', '13800003001', 'PATIENT', 'ACTIVE', NOW()),
('patient_wang', 'patient123', '王先生', '13800003002', 'PATIENT', 'ACTIVE', NOW()),
('patient_chen', 'patient123', '陈同学', '13800003003', 'PATIENT', 'ACTIVE', NOW())
ON DUPLICATE KEY UPDATE
password = VALUES(password),
real_name = VALUES(real_name),
phone = VALUES(phone),
role = VALUES(role),
status = VALUES(status);

INSERT INTO patients (user_id, gender, age, id_card, address, medical_card_no)
SELECT u.id, '女', 34, '110101199201010021', '北京市朝阳区', 'MC100101' FROM users u
WHERE u.username = 'patient_liu' AND NOT EXISTS (SELECT 1 FROM patients p WHERE p.user_id = u.id);
INSERT INTO patients (user_id, gender, age, id_card, address, medical_card_no)
SELECT u.id, '男', 45, '110101198102020033', '北京市海淀区', 'MC100102' FROM users u
WHERE u.username = 'patient_wang' AND NOT EXISTS (SELECT 1 FROM patients p WHERE p.user_id = u.id);
INSERT INTO patients (user_id, gender, age, id_card, address, medical_card_no)
SELECT u.id, '男', 12, '110101201402020044', '北京市西城区', 'MC100103' FROM users u
WHERE u.username = 'patient_chen' AND NOT EXISTS (SELECT 1 FROM patients p WHERE p.user_id = u.id);

INSERT INTO doctors (user_id, department_id, title, specialty, consultation_fee, introduction)
SELECT u.id, d.id, '副主任医师', '呼吸系统感染、慢阻肺、哮喘', 25.00, '长期从事呼吸系统疾病门诊诊疗。' FROM users u JOIN departments d ON d.name = '呼吸科'
WHERE u.username = 'doctor_wang' AND NOT EXISTS (SELECT 1 FROM doctors doc WHERE doc.user_id = u.id);
INSERT INTO doctors (user_id, department_id, title, specialty, consultation_fee, introduction)
SELECT u.id, d.id, '主治医师', '儿童发热、咳嗽、消化不良', 18.00, '擅长儿童常见病和儿童保健咨询。' FROM users u JOIN departments d ON d.name = '儿科'
WHERE u.username = 'doctor_chen' AND NOT EXISTS (SELECT 1 FROM doctors doc WHERE doc.user_id = u.id);
INSERT INTO doctors (user_id, department_id, title, specialty, consultation_fee, introduction)
SELECT u.id, d.id, '主任医师', '胃炎、胃溃疡、肝胆疾病', 28.00, '擅长消化内镜评估及消化系统慢病管理。' FROM users u JOIN departments d ON d.name = '消化内科'
WHERE u.username = 'doctor_zhao' AND NOT EXISTS (SELECT 1 FROM doctors doc WHERE doc.user_id = u.id);
INSERT INTO doctors (user_id, department_id, title, specialty, consultation_fee, introduction)
SELECT u.id, d.id, '副主任医师', '脑血管病、头痛、眩晕', 30.00, '专注神经系统常见疾病诊断与随访。' FROM users u JOIN departments d ON d.name = '神经内科'
WHERE u.username = 'doctor_liu' AND NOT EXISTS (SELECT 1 FROM doctors doc WHERE doc.user_id = u.id);
INSERT INTO doctors (user_id, department_id, title, specialty, consultation_fee, introduction)
SELECT u.id, d.id, '主治医师', '关节疼痛、腰椎疾病、运动损伤', 22.00, '擅长骨科门诊常见病处理及康复建议。' FROM users u JOIN departments d ON d.name = '骨科'
WHERE u.username = 'doctor_sun' AND NOT EXISTS (SELECT 1 FROM doctors doc WHERE doc.user_id = u.id);

INSERT INTO pharmacists (user_id, employee_no, title)
SELECT u.id, 'PH1002', '主管药师' FROM users u
WHERE u.username = 'pharmacist_wu' AND NOT EXISTS (SELECT 1 FROM pharmacists p WHERE p.user_id = u.id);
INSERT INTO pharmacists (user_id, employee_no, title)
SELECT u.id, 'PH1003', '药师' FROM users u
WHERE u.username = 'pharmacist_sun' AND NOT EXISTS (SELECT 1 FROM pharmacists p WHERE p.user_id = u.id);

INSERT INTO doctor_schedules (doctor_id, work_date, time_slot, total_quota, available_quota, status)
SELECT doc.id, CURDATE() + INTERVAL n.day_offset DAY, n.slot, n.quota, n.quota, 'AVAILABLE'
FROM doctors doc
JOIN users u ON u.id = doc.user_id
JOIN (
  SELECT 1 day_offset, '上午' slot, 28 quota UNION ALL SELECT 1, '下午', 24
  UNION ALL SELECT 2, '上午', 30 UNION ALL SELECT 2, '下午', 25
  UNION ALL SELECT 3, '上午', 26
) n
WHERE u.username IN ('doctor', 'doctor_wang', 'doctor_chen', 'doctor_zhao', 'doctor_liu', 'doctor_sun')
AND NOT EXISTS (
  SELECT 1 FROM doctor_schedules s
  WHERE s.doctor_id = doc.id AND s.work_date = CURDATE() + INTERVAL n.day_offset DAY AND s.time_slot = n.slot
);

INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '奥美拉唑肠溶胶囊', '20mg*14粒', '京华制药', '盒', 19.80, 150, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '奥美拉唑肠溶胶囊');
INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '蒙脱石散', '3g*10袋', '京华制药', '盒', 15.20, 130, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '蒙脱石散');
INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '阿司匹林肠溶片', '100mg*30片', '京华制药', '盒', 21.60, 170, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '阿司匹林肠溶片');
INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '缬沙坦胶囊', '80mg*28粒', '京华制药', '盒', 36.50, 110, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '缬沙坦胶囊');
INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '炉甘石洗剂', '100ml', '京华制药', '瓶', 13.50, 95, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '炉甘石洗剂');
INSERT INTO medicines (name, specification, manufacturer, unit, price, stock, status)
SELECT '云南白药气雾剂', '85g+30g', '京华制药', '盒', 45.00, 80, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name = '云南白药气雾剂');

INSERT INTO news (title, content, type, status, published_at, created_at)
SELECT '多科室门诊号源开放', '心内科、呼吸科、儿科、消化内科、神经内科等科室已开放未来三日预约号源。', 'NEWS', 'ACTIVE', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM news WHERE title = '多科室门诊号源开放');
INSERT INTO news (title, content, type, status, published_at, created_at)
SELECT '药房发药窗口服务时间', '门诊药房工作时间为每日 08:00-17:30，请完成处方缴费后前往窗口取药。', 'NOTICE', 'ACTIVE', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM news WHERE title = '药房发药窗口服务时间');
INSERT INTO news (title, content, type, status, published_at, created_at)
SELECT '专科门诊服务升级', '系统支持多科室医生排班、患者在线预约、医生诊断开方、药师审方发药。', 'BANNER', 'ACTIVE', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM news WHERE title = '专科门诊服务升级');
