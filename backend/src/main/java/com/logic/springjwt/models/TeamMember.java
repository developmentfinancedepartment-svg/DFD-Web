package com.logic.springjwt.models;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.logic.springjwt.utils.LanguageUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "team_members")
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_si")
    private String nameSi;

    @Column(name = "name_ta")
    private String nameTa;

    @Column(nullable = false)
    private String designation;

    @Column(name = "designation_si")
    private String designationSi;

    @Column(name = "designation_ta")
    private String designationTa;

    @Column(nullable = false)
    private String division; // e.g. "Executive Directorate", "Financial Solution", "Market Access & Development", "Admin and Accounts"

    @Column(name = "division_si")
    private String divisionSi;

    @Column(name = "division_ta")
    private String divisionTa;

    private String room;

    @Column(name = "room_si")
    private String roomSi;

    @Column(name = "room_ta")
    private String roomTa;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "responsibility_subject", columnDefinition = "TEXT")
    private String responsibilitySubject;

    @Column(name = "responsibility_subject_si", columnDefinition = "TEXT")
    private String responsibilitySubjectSi;

    @Column(name = "responsibility_subject_ta", columnDefinition = "TEXT")
    private String responsibilitySubjectTa;

    @Transient
    private String activeLang;

    private String officePhone;
    private String extension;
    private String mobilePhone;
    private String fax;

    private String primaryEmail;
    private String secondaryEmail;

    private Integer displayOrder = 0;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        if (this.displayOrder == null) {
            this.displayOrder = 0;
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public TeamMember() {
    }

    public TeamMember(String name, String designation, String division, String room, String description,
                      String officePhone, String extension, String mobilePhone, String fax,
                      String primaryEmail, String secondaryEmail, Integer displayOrder) {
        this.name = name;
        this.designation = designation;
        this.division = division;
        this.room = room;
        this.description = description;
        this.officePhone = officePhone;
        this.extension = extension;
        this.mobilePhone = mobilePhone;
        this.fax = fax;
        this.primaryEmail = primaryEmail;
        this.secondaryEmail = secondaryEmail;
        this.displayOrder = displayOrder != null ? displayOrder : 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TeamMember applyLanguage(String lang) {
        this.activeLang = LanguageUtils.effectiveLanguage(lang);
        return this;
    }

    @JsonProperty("lang")
    public String getLang() {
        return LanguageUtils.effectiveLanguage(this.activeLang);
    }

    public String getName() {
        return LanguageUtils.pickLocalized(this.activeLang, this.name, this.nameSi, this.nameTa);
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonIgnore
    public String getNameRaw() {
        return this.name;
    }

    @JsonProperty("nameEn")
    public String getNameEn() {
        return this.name;
    }

    @JsonProperty("nameEn")
    public void setNameEn(String nameEn) {
        if (this.name == null || this.name.isEmpty()) {
            this.name = nameEn;
        }
    }

    public String getNameSi() {
        return nameSi;
    }

    public void setNameSi(String nameSi) {
        this.nameSi = nameSi;
    }

    public String getNameTa() {
        return nameTa;
    }

    public void setNameTa(String nameTa) {
        this.nameTa = nameTa;
    }

    public String getDesignation() {
        return LanguageUtils.pickLocalized(this.activeLang, this.designation, this.designationSi, this.designationTa);
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    @JsonIgnore
    public String getDesignationRaw() {
        return this.designation;
    }

    @JsonProperty("designationEn")
    public String getDesignationEn() {
        return this.designation;
    }

    @JsonProperty("designationEn")
    public void setDesignationEn(String designationEn) {
        if (this.designation == null || this.designation.isEmpty()) {
            this.designation = designationEn;
        }
    }

    public String getDesignationSi() {
        return designationSi;
    }

    public void setDesignationSi(String designationSi) {
        this.designationSi = designationSi;
    }

    public String getDesignationTa() {
        return designationTa;
    }

    public void setDesignationTa(String designationTa) {
        this.designationTa = designationTa;
    }

    public String getDivision() {
        return LanguageUtils.pickLocalized(this.activeLang, this.division, this.divisionSi, this.divisionTa);
    }

    public void setDivision(String division) {
        this.division = division;
    }

    @JsonIgnore
    public String getDivisionRaw() {
        return this.division;
    }

    @JsonProperty("divisionEn")
    public String getDivisionEn() {
        return this.division;
    }

    @JsonProperty("divisionEn")
    public void setDivisionEn(String divisionEn) {
        if (this.division == null || this.division.isEmpty()) {
            this.division = divisionEn;
        }
    }

    public String getDivisionSi() {
        return divisionSi;
    }

    public void setDivisionSi(String divisionSi) {
        this.divisionSi = divisionSi;
    }

    public String getDivisionTa() {
        return divisionTa;
    }

    public void setDivisionTa(String divisionTa) {
        this.divisionTa = divisionTa;
    }

    public String getRoom() {
        return LanguageUtils.pickLocalized(this.activeLang, this.room, this.roomSi, this.roomTa);
    }

    public void setRoom(String room) {
        this.room = room;
    }

    @JsonIgnore
    public String getRoomRaw() {
        return this.room;
    }

    @JsonProperty("roomEn")
    public String getRoomEn() {
        return this.room;
    }

    @JsonProperty("roomEn")
    public void setRoomEn(String roomEn) {
        if (this.room == null || this.room.isEmpty()) {
            this.room = roomEn;
        }
    }

    public String getRoomSi() {
        return roomSi;
    }

    public void setRoomSi(String roomSi) {
        this.roomSi = roomSi;
    }

    public String getRoomTa() {
        return roomTa;
    }

    public void setRoomTa(String roomTa) {
        this.roomTa = roomTa;
    }

    public String getDescription() {
        String baseEn = LanguageUtils.hasText(this.description) ? this.description : this.responsibilitySubject;
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.responsibilitySubjectSi, this.responsibilitySubjectTa);
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @JsonIgnore
    public String getDescriptionRaw() {
        return this.description;
    }

    @JsonProperty("descriptionEn")
    public String getDescriptionEn() {
        return LanguageUtils.hasText(this.description) ? this.description : this.responsibilitySubject;
    }

    @JsonProperty("descriptionSi")
    public String getDescriptionSi() {
        return this.responsibilitySubjectSi;
    }

    @JsonProperty("descriptionTa")
    public String getDescriptionTa() {
        return this.responsibilitySubjectTa;
    }

    public String getResponsibilitySubject() {
        String baseEn = LanguageUtils.hasText(this.responsibilitySubject) ? this.responsibilitySubject : this.description;
        return LanguageUtils.pickLocalized(this.activeLang, baseEn, this.responsibilitySubjectSi, this.responsibilitySubjectTa);
    }

    public void setResponsibilitySubject(String responsibilitySubject) {
        this.responsibilitySubject = responsibilitySubject;
    }

    @JsonIgnore
    public String getResponsibilitySubjectRaw() {
        return LanguageUtils.hasText(this.responsibilitySubject) ? this.responsibilitySubject : this.description;
    }

    @JsonIgnore
    public String getResponsibilitySubjectFieldRaw() {
        return this.responsibilitySubject;
    }

    @JsonProperty("responsibilitySubjectEn")
    public String getResponsibilitySubjectEn() {
        return LanguageUtils.hasText(this.responsibilitySubject) ? this.responsibilitySubject : this.description;
    }

    @JsonProperty("responsibilitySubjectEn")
    public void setResponsibilitySubjectEn(String responsibilitySubjectEn) {
        if (this.responsibilitySubject == null || this.responsibilitySubject.isEmpty()) {
            this.responsibilitySubject = responsibilitySubjectEn;
        }
    }

    public String getResponsibilitySubjectSi() {
        return responsibilitySubjectSi;
    }

    @JsonProperty("responsibilitySubjectSi")
    @JsonAlias({"descriptionSi", "responsibility_subject_si"})
    public void setResponsibilitySubjectSi(String responsibilitySubjectSi) {
        this.responsibilitySubjectSi = responsibilitySubjectSi;
    }

    public String getResponsibilitySubjectTa() {
        return responsibilitySubjectTa;
    }

    @JsonProperty("responsibilitySubjectTa")
    @JsonAlias({"descriptionTa", "responsibility_subject_ta"})
    public void setResponsibilitySubjectTa(String responsibilitySubjectTa) {
        this.responsibilitySubjectTa = responsibilitySubjectTa;
    }

    public String getOfficePhone() {
        return officePhone;
    }

    public void setOfficePhone(String officePhone) {
        this.officePhone = officePhone;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getPrimaryEmail() {
        return primaryEmail;
    }

    public void setPrimaryEmail(String primaryEmail) {
        this.primaryEmail = primaryEmail;
    }

    public String getSecondaryEmail() {
        return secondaryEmail;
    }

    public void setSecondaryEmail(String secondaryEmail) {
        this.secondaryEmail = secondaryEmail;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
