package com.deloitte.benchmatcher.entity;

import com.deloitte.benchmatcher.config.ObjectMapperHolder;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "internal_projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternalProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_code", unique = true, nullable = false, length = 50)
    private String projectCode;

    @Column(name = "project_name", nullable = false, length = 255)
    private String projectName;

    @Column(name = "client_domain", length = 100)
    private String clientDomain;

    @Column(name = "keywords_json", nullable = false, columnDefinition = "CLOB")
    private String keywordsJson;

    @Transient
    public List<String> getKeywords() {
        if (keywordsJson == null || keywordsJson.isBlank()) {
            return List.of();
        }
        try {
            return ObjectMapperHolder.INSTANCE.readValue(keywordsJson, ObjectMapperHolder.INSTANCE.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (Exception e) {
            return List.of();
        }
    }

    public void setKeywords(List<String> keywords) {
        try {
            this.keywordsJson = ObjectMapperHolder.INSTANCE.writeValueAsString(keywords);
        } catch (Exception e) {
            this.keywordsJson = "[]";
        }
    }
}