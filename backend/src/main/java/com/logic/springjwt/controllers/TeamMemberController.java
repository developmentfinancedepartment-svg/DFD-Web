package com.logic.springjwt.controllers;

import com.logic.springjwt.models.TeamMember;
import com.logic.springjwt.repository.TeamMemberRepository;
import com.logic.springjwt.security.services.AuditLogService;
import com.logic.springjwt.utils.LanguageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/team-members", "/api/team", "/api/v1/team"})
public class TeamMemberController {

    private final TeamMemberRepository teamMemberRepository;

    @Autowired(required = false)
    private AuditLogService auditLogService;

    public TeamMemberController(TeamMemberRepository teamMemberRepository) {
        this.teamMemberRepository = teamMemberRepository;
    }

    @GetMapping
    public ResponseEntity<List<TeamMember>> getAllTeamMembers(
            @RequestParam(value = "division", required = false) String division,
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        List<TeamMember> members;

        boolean hasDivision = division != null && !division.trim().isEmpty() && !division.equalsIgnoreCase("ALL");

        if (hasDivision) {
            members = teamMemberRepository.findByDivisionOrderByDisplayOrderAscIdAsc(division.trim());
        } else {
            members = teamMemberRepository.findAllByOrderByDisplayOrderAscIdAsc();
        }

        members.forEach(m -> m.applyLanguage(resolvedLang));
        return ResponseEntity.ok(members);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamMember> getTeamMemberById(
            @PathVariable Long id,
            @RequestParam(value = "lang", required = false) String lang,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage
    ) {
        String resolvedLang = LanguageUtils.resolveLanguage(lang, acceptLanguage);
        return teamMemberRepository.findById(id)
                .map(m -> ResponseEntity.ok(m.applyLanguage(resolvedLang)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<TeamMember> createTeamMember(@RequestBody TeamMember teamMember) {
        teamMember.setId(null);
        if (teamMember.getDisplayOrder() == null) {
            teamMember.setDisplayOrder(0);
        }
        TeamMember saved = teamMemberRepository.save(teamMember);
        if (auditLogService != null) {
            auditLogService.recordAction("CREATE_TEAM_MEMBER", "TEAM_MEMBER", "Created team member: " + saved.getName(), "SUCCESS");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<TeamMember> updateTeamMember(@PathVariable Long id, @RequestBody TeamMember updated) {
        return teamMemberRepository.findById(id)
                .map(existing -> {
                    if (updated.getNameRaw() != null) existing.setName(updated.getNameRaw().trim());
                    if (updated.getNameSi() != null) existing.setNameSi(updated.getNameSi().trim());
                    if (updated.getNameTa() != null) existing.setNameTa(updated.getNameTa().trim());
                    if (updated.getDesignationRaw() != null) existing.setDesignation(updated.getDesignationRaw().trim());
                    if (updated.getDesignationSi() != null) existing.setDesignationSi(updated.getDesignationSi().trim());
                    if (updated.getDesignationTa() != null) existing.setDesignationTa(updated.getDesignationTa().trim());
                    if (updated.getDivisionRaw() != null) existing.setDivision(updated.getDivisionRaw().trim());
                    if (updated.getDivisionSi() != null) existing.setDivisionSi(updated.getDivisionSi().trim());
                    if (updated.getDivisionTa() != null) existing.setDivisionTa(updated.getDivisionTa().trim());
                    if (updated.getRoomRaw() != null) existing.setRoom(updated.getRoomRaw().trim());
                    if (updated.getRoomSi() != null) existing.setRoomSi(updated.getRoomSi().trim());
                    if (updated.getRoomTa() != null) existing.setRoomTa(updated.getRoomTa().trim());
                    if (updated.getDescriptionRaw() != null) {
                        existing.setDescription(updated.getDescriptionRaw().trim());
                        if (updated.getResponsibilitySubjectFieldRaw() == null) {
                            existing.setResponsibilitySubject(updated.getDescriptionRaw().trim());
                        }
                    }
                    if (updated.getResponsibilitySubjectFieldRaw() != null) {
                        existing.setResponsibilitySubject(updated.getResponsibilitySubjectFieldRaw().trim());
                        if (updated.getDescriptionRaw() == null) {
                            existing.setDescription(updated.getResponsibilitySubjectFieldRaw().trim());
                        }
                    }
                    if (updated.getResponsibilitySubjectSi() != null) existing.setResponsibilitySubjectSi(updated.getResponsibilitySubjectSi().trim());
                    if (updated.getResponsibilitySubjectTa() != null) existing.setResponsibilitySubjectTa(updated.getResponsibilitySubjectTa().trim());
                    if (updated.getOfficePhone() != null) existing.setOfficePhone(updated.getOfficePhone().trim());
                    if (updated.getExtension() != null) existing.setExtension(updated.getExtension().trim());
                    if (updated.getMobilePhone() != null) existing.setMobilePhone(updated.getMobilePhone().trim());
                    if (updated.getFax() != null) existing.setFax(updated.getFax().trim());
                    if (updated.getPrimaryEmail() != null) existing.setPrimaryEmail(updated.getPrimaryEmail().trim());
                    if (updated.getSecondaryEmail() != null) existing.setSecondaryEmail(updated.getSecondaryEmail().trim());
                    if (updated.getDisplayOrder() != null) existing.setDisplayOrder(updated.getDisplayOrder());

                    TeamMember saved = teamMemberRepository.save(existing);
                    if (auditLogService != null) {
                        auditLogService.recordAction("UPDATE_TEAM_MEMBER", "TEAM_MEMBER", "Updated team member ID " + id + ": " + saved.getName(), "SUCCESS");
                    }
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'CONTENT_ADMIN')")
    public ResponseEntity<Void> deleteTeamMember(@PathVariable Long id) {
        if (!teamMemberRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        teamMemberRepository.deleteById(id);
        if (auditLogService != null) {
            auditLogService.recordAction("DELETE_TEAM_MEMBER", "TEAM_MEMBER", "Deleted team member ID " + id, "SUCCESS");
        }
        return ResponseEntity.noContent().build();
    }
}
