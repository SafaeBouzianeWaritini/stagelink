package ma.stagelink.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.stagelink.entities.Candidature;
import ma.stagelink.enums.StatutCandidature;
import ma.stagelink.services.CandidatureService;
import ma.stagelink.services.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
@Tag(name = "3. Candidatures", description = "Postulation avec upload de CV PDF et suivi des candidatures")
public class CandidatureController {

    private final CandidatureService candidatureService;
    private final FileStorageService fileStorageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Postuler à une offre avec lettre de motivation et CV PDF")
    public ResponseEntity<Candidature> postuler(
            @RequestParam("offreId") Long offreId,
            @RequestParam("lettreMotivation") String lettreMotivation,
            @RequestParam(value = "cv", required = false) MultipartFile cvFile,
            Authentication authentication) {
        Candidature created = candidatureService.postuler(offreId, lettreMotivation, cvFile, authentication.getName());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/mes-candidatures")
    @PreAuthorize("hasRole('ETUDIANT')")
    @Operation(summary = "Consulter l'historique des candidatures de l'étudiant connecté")
    public ResponseEntity<List<Candidature>> getMesCandidatures(Authentication authentication) {
        return ResponseEntity.ok(candidatureService.getMesCandidatures(authentication.getName()));
    }

    @GetMapping("/recues")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @Operation(summary = "Consulter toutes les candidatures reçues par l'entreprise connectée")
    public ResponseEntity<List<Candidature>> getCandidaturesRecues(Authentication authentication) {
        return ResponseEntity.ok(candidatureService.getCandidaturesRecuesEntreprise(authentication.getName()));
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @Operation(summary = "Accepter, refuser ou convoquer un candidat en entretien")
    public ResponseEntity<Candidature> updateStatut(
            @PathVariable Long id,
            @RequestParam StatutCandidature statut,
            Authentication authentication) {
        return ResponseEntity.ok(candidatureService.updateStatut(id, statut, authentication.getName()));
    }

    @GetMapping("/cv/{fileName:.+}")
    @PreAuthorize("hasAnyRole('ENTREPRISE', 'ADMIN', 'ETUDIANT')")
    @Operation(summary = "Télécharger ou visualiser le CV PDF d'un candidat")
    public ResponseEntity<Resource> downloadCv(@PathVariable String fileName) {
        Resource resource = fileStorageService.loadFileAsResource(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
