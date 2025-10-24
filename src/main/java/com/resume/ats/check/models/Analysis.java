package com.resume.ats.check.models;

import jakarta.persistence.*;

@Entity
@Table(name = "analyses")
public class Analysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "resume_id")
    private Resume resume;

    private String jobDescription;
    private Double matchPercentage;
    private String missingKeywords;

    // Constructors
    public Analysis() {}

    public Analysis(Resume resume, String jobDescription, Double matchPercentage, String missingKeywords) {
        this.resume = resume;
        this.jobDescription = jobDescription;
        this.matchPercentage = matchPercentage;
        this.missingKeywords = missingKeywords;
    }

    // Getters and setters
    public Long getId() { return id; }
    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public Double getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Double matchPercentage) { this.matchPercentage = matchPercentage; }
    public String getMissingKeywords() { return missingKeywords; }
    public void setMissingKeywords(String missingKeywords) { this.missingKeywords = missingKeywords; }
}
