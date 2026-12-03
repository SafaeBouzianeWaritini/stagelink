package ma.stagelink.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.stagelink.dto.DashboardStatsDTO;
import ma.stagelink.dto.SoutenanceRequest;
import ma.stagelink.entities.Candidature;
import ma.stagelink.entities.Soutenance;
import ma.stagelink.services.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "4. Administration & Soutenances", description = "Gestion des soutenances et statistiques globales")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    @Operation(summary = "Récupérer les statistiques globales pour les graphiques du tableau de bord")
    public ResponseEntity<DashboardStatsDTO> getStats() {
        return ResponseEntity.ok(adminService.getGlobalStats());
    }

    @GetMapping("/candidatures-acceptees")
    @Operation(summary = "Lister les candidatures acceptées prêtes pour planification de soutenance")
    public ResponseEntity<List<Candidature>> getCandidaturesAcceptees() {
        return ResponseEntity.ok(adminService.getCandidaturesAcceptees());
    }

    @GetMapping("/soutenances")
    @Operation(summary = "Lister toutes les soutenances planifiées")
    public ResponseEntity<List<Soutenance>> getAllSoutenances() {
        return ResponseEntity.ok(adminService.getAllSoutenances());
    }

    @PostMapping("/soutenances")
    @Operation(summary = "Planifier une nouvelle soutenance pour un stage accepté")
    public ResponseEntity<Soutenance> planifierSoutenance(@Valid @RequestBody SoutenanceRequest request) {
        return new ResponseEntity<>(adminService.planifierSoutenance(request), HttpStatus.CREATED);
    }

    @PatchMapping("/soutenances/{id}/note")
    @Operation(summary = "Attribuer la note finale d'une soutenance")
    public ResponseEntity<Soutenance> attribuerNote(@PathVariable Long id, @RequestParam Double note) {
        return ResponseEntity.ok(adminService.attribuerNote(id, note));
    }
}