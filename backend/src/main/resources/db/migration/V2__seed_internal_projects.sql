-- Seed 10 realistic internal Deloitte projects for verification
INSERT INTO internal_projects (project_code, project_name, client_domain, keywords_json) VALUES
('FINCORE-001', 'FinCore Payment Gateway', 'Financial Services', '["FinCore","Payment Gateway","Microservices","Java","Spring Boot","Kafka","PostgreSQL","Docker","Kubernetes","REST API"]'),
('CLD-MIG-002', 'Cloud Migration Framework', 'Technology', '["Cloud Migration","AWS","Azure","Terraform","Kubernetes","Docker","Infrastructure as Code","CI/CD","DevOps"]'),
('SAP-S4-003', 'SAP S/4HANA Transformation', 'Manufacturing', '["SAP","S/4HANA","ABAP","Fiori","Data Migration","Integration","BW/4HANA","Analytics"]'),
('CYBER-004', 'Cybersecurity Operations Center', 'Financial Services', '["Cybersecurity","SOC","SIEM","Splunk","Threat Hunting","Incident Response","SOAR","Zero Trust"]'),
('DATA-LAKE-005', 'Enterprise Data Lake Platform', 'Healthcare', '["Data Lake","Databricks","Spark","Delta Lake","Airflow","Python","SQL","Data Governance","MLOps"]'),
('AI-ML-006', 'AI/ML Model Deployment Platform', 'Retail', '["Machine Learning","MLOps","Kubeflow","MLflow","Python","TensorFlow","PyTorch","Model Serving","Feature Store"]'),
('BANK-CORE-007', 'Core Banking Modernization', 'Banking', '["Core Banking","Java","Spring Boot","Event Sourcing","CQRS","Axons","Domain Driven Design","Event Driven Architecture"]'),
('DIGITAL-008', 'Digital Workplace Transformation', 'Professional Services', '["Digital Workplace","Microsoft 365","Power Platform","SharePoint","Teams","Power Automate","Power Apps","Low Code"]'),
('RISK-009', 'Risk Analytics Platform', 'Insurance', '["Risk Analytics","Actuarial Modeling","Python","R","SAS","Monte Carlo","Solvency II","IFRS 17","Data Visualization"]'),
('SUPPLY-010', 'Supply Chain Control Tower', 'Consumer Goods', '["Supply Chain","Control Tower","SAP IBP","Oracle","Demand Planning","Inventory Optimization","Logistics","IoT Integration"]');