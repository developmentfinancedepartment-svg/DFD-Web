package com.logic.springjwt.controllers;

import com.logic.springjwt.models.TeamMember;
import com.logic.springjwt.repository.TeamMemberRepository;
import com.logic.springjwt.security.services.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/team-members")
public class TeamMemberController {

    private final TeamMemberRepository teamMemberRepository;

    @Autowired(required = false)
    private AuditLogService auditLogService;

    public TeamMemberController(TeamMemberRepository teamMemberRepository) {
        this.teamMemberRepository = teamMemberRepository;
    }

    @GetMapping
    public ResponseEntity<List<TeamMember>> getAllTeamMembers(
            @RequestParam(value = "division", required = false) String division
    ) {
        List<TeamMember> members;

        boolean hasDivision = division != null && !division.trim().isEmpty() && !division.equalsIgnoreCase("ALL");

        if (hasDivision) {
            members = teamMemberRepository.findByDivisionOrderByDisplayOrderAscIdAsc(division.trim());
        } else {
            members = teamMemberRepository.findAllByOrderByDisplayOrderAscIdAsc();
        }

        return ResponseEntity.ok(members);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamMember> getTeamMemberById(@PathVariable Long id) {
        return teamMemberRepository.findById(id)
                .map(ResponseEntity::ok)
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
                    if (updated.getName() != null) existing.setName(updated.getName().trim());
                    if (updated.getDesignation() != null) existing.setDesignation(updated.getDesignation().trim());
                    if (updated.getDivision() != null) existing.setDivision(updated.getDivision().trim());
                    if (updated.getRoom() != null) existing.setRoom(updated.getRoom().trim());
                    if (updated.getDescription() != null) existing.setDescription(updated.getDescription().trim());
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
