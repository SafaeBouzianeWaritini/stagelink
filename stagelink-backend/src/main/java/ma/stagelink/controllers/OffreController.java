package ma.stagelink.controllers;


import ma.stagelink.entities.Offre;
import ma.stagelink.enums.TypeStage;
import ma.stagelink.services.OffreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ma.stagelink.dto.OffreRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/offres")
@CrossOrigin(origins = "http://localhost:4200")
public class OffreController {

    @Autowired
    private OffreService offreService;

    @GetMapping
    public ResponseEntity<List<Offre>> getOffres(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String typeStage) {
        
        TypeStage enumType = null;
        if (typeStage != null && !typeStage.isBlank() && !typeStage.equals("null")) {
            try {
                enumType = TypeStage.valueOf(typeStage);
            } catch (IllegalArgumentException e) {
                enumType = null;
            }
        }
        
        
        List<Offre> offres = offreService.searchOffres(keyword, ville, enumType);
        return ResponseEntity.ok(offres);
    }
    
    @GetMapping("/mes-offres")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ResponseEntity<List<Offre>> getMesOffres(Authentication authentication) {
        return ResponseEntity.ok(offreService.getOffresByEntreprise(authentication.getName()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ResponseEntity<Offre> createOffre(@RequestBody OffreRequest request,
                                             Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(offreService.createOffre(request, authentication.getName()));
    }
    
    @PatchMapping("/{id}/toggle-statut")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ResponseEntity<Offre> toggleStatut(@PathVariable Long id,
                                              Authentication authentication) {
        return ResponseEntity.ok(offreService.toggleStatut(id, authentication.getName()));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ResponseEntity<Void> deleteOffre(@PathVariable Long id,
                                           Authentication authentication) {
        offreService.deleteOffre(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}