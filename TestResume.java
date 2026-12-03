import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TestResume {
    public static void main(String[] args) throws Exception {
        String resumeText = """
                JOHN DOE
                Senior Software Engineer | john.doe@email.com | +1-555-0123 | LinkedIn: linkedin.com/in/johndoe

                PROFESSIONAL SUMMARY
                Results-driven Senior Software Engineer with 8+ years of experience in designing, developing, and deploying
                scalable enterprise applications. Expertise in Java, Spring Boot, Microservices, Cloud Technologies (AWS/Azure),
                and DevOps practices. Proven track record of leading cross-functional teams and delivering high-quality solutions
                for Fortune 500 clients including Deloitte internal projects.

                TECHNICAL SKILLS
                Languages: Java, Python, JavaScript, TypeScript, SQL, Go
                Frameworks: Spring Boot, Spring Cloud, React, Node.js, Express, Django
                Databases: PostgreSQL, MySQL, MongoDB, Redis, Elasticsearch
                Cloud & DevOps: AWS (EC2, Lambda, RDS, S3), Azure, Docker, Kubernetes, Terraform, Jenkins, GitLab CI/CD
                Messaging: Kafka, RabbitMQ
                Methodologies: Agile/Scrum, TDD, Microservices Architecture, RESTful APIs, GraphQL
                Tools: Git, Maven, Gradle, JUnit, TestNG, Mockito

                PROFESSIONAL EXPERIENCE

                Senior Software Engineer | Deloitte Consulting | Jan 2020 - Present
                • Lead developer for Deloitte Digital Transformation Platform - a Spring Boot microservices platform serving 10,000+ users
                • Architected and implemented the Deloitte Cloud Migration Framework using AWS, Kubernetes, and Terraform
                • Designed Deloitte Analytics Dashboard with React, TypeScript, and PostgreSQL for real-time business insights
                • Mentored team of 5 engineers, established CI/CD pipelines reducing deployment time by 60%
                • Technologies: Java 17, Spring Boot 3.x, AWS, Kubernetes, React, PostgreSQL, Kafka

                Software Engineer | TechCorp Solutions | Jun 2017 - Dec 2019
                • Developed and maintained Deloitte Client Portal - a React/Node.js application for client management
                • Built Deloitte Data Pipeline using Python, Spark, and Airflow for ETL processes
                • Implemented automated testing frameworks reducing bug rate by 40%
                • Technologies: JavaScript, React, Node.js, Python, Spark, Airflow, PostgreSQL

                Junior Developer | StartupXYZ | Jan 2015 - May 2017
                • Contributed to Deloitte Mobile Banking App using Java and Spring Framework
                • Worked on Deloitte Regulatory Reporting System with Oracle and PL/SQL
                • Technologies: Java, Spring, Oracle, PL/SQL, Maven

                KEY PROJECTS

                Deloitte Digital Transformation Platform
                A comprehensive microservices platform for digital transformation initiatives. Built with Spring Boot 3.x,
                Kubernetes, and React. Handles 10,000+ concurrent users with 99.9% uptime.
                Tech Stack: Java 17, Spring Boot 3.2, Spring Cloud, Kubernetes, AWS, React, PostgreSQL, Kafka, Redis

                Deloitte Cloud Migration Framework
                Automated framework for migrating legacy applications to cloud. Supports AWS and Azure with Terraform.
                Tech Stack: Terraform, AWS, Azure, Kubernetes, Docker, Go, Python

                Deloitte Analytics Dashboard
                Real-time business intelligence dashboard with interactive visualizations.
                Tech Stack: React, TypeScript, PostgreSQL, D3.js, Node.js, Express

                Deloitte Client Portal
                Client-facing portal for project tracking, document sharing, and communication.
                Tech Stack: React, Node.js, Express, MongoDB, JWT Authentication

                Deloitte Data Pipeline
                Scalable ETL pipeline for processing enterprise data feeds.
                Tech Stack: Python, Apache Spark, Apache Airflow, PostgreSQL, Redis

                Deloitte Mobile Banking App
                Mobile banking application with secure authentication and transaction processing.
                Tech Stack: Java, Spring Framework, Oracle, PL/SQL, Maven

                Deloitte Regulatory Reporting System
                Automated regulatory reporting for financial compliance.
                Tech Stack: Java, Spring, Oracle, PL/SQL, JasperReports

                EDUCATION
                Master of Science in Computer Science | University of Technology | 2014
                Bachelor of Science in Software Engineering | State University | 2012

                CERTIFICATIONS
                • AWS Certified Solutions Architect - Professional
                • Certified Kubernetes Administrator (CKA)
                • Spring Professional Certification
                """;

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float fontSize = 10;
            float leading = 14;
            float margin = 50;
            float yPosition = 750;

            String[] lines = resumeText.split("\n");

            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];

                // Check if we need a new page
                if (yPosition < 50) {
                    page = new PDPage();
                    document.addPage(page);
                    yPosition = 750;
                }

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page,
                        PDPageContentStream.AppendMode.APPEND, true)) {

                    contentStream.beginText();
                    contentStream.setFont(font, fontSize);
                    contentStream.newLineAtOffset(margin, yPosition);
                    contentStream.setLeading(leading);

                    // Handle long lines by wrapping
                    if (line.length() > 90) {
                        String[] words = line.split(" ");
                        StringBuilder currentLine = new StringBuilder();
                        for (String word : words) {
                            if (currentLine.length() + word.length() + 1 > 90) {
                                contentStream.showText(currentLine.toString());
                                contentStream.newLine();
                                currentLine = new StringBuilder(word);
                            } else {
                                if (currentLine.length() > 0) currentLine.append(" ");
                                currentLine.append(word);
                            }
                        }
                        if (currentLine.length() > 0) {
                            contentStream.showText(currentLine.toString());
                        }
                    } else {
                        contentStream.showText(line);
                    }
                    contentStream.newLine();
                    contentStream.endText();

                    yPosition -= leading;
                }
            }

            document.save(new File("test-resume.pdf"));
            System.out.println("PDF created successfully: test-resume.pdf");
        }
    }
}