package com.example.back.controllers;

import com.example.back.entities.RendezVousNonConfirme;
import com.example.back.entities.ConfirmationRendezVous;
import com.example.back.entities.Patient;
import com.example.back.repositories.RepoRendezVousNonConfirme;
import com.example.back.repositories.RepoConfirmationRendezVous;
import com.example.back.repositories.RepoPatient;


import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.messaging.simp.SimpMessagingTemplate;


@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/rendezvous-non-confirme")
public class RendezVousNonConfirmeController {
    private static final Logger log = LoggerFactory.getLogger(RendezVousNonConfirmeController.class);
    private final RepoRendezVousNonConfirme repo;
    private final RepoPatient patientRepo;
    
    private final RepoConfirmationRendezVous confirmationRepo;


    public RendezVousNonConfirmeController(RepoRendezVousNonConfirme repo,
                                           RepoPatient patientRepo,
                                           
                                            SimpMessagingTemplate messagingTemplate,RepoConfirmationRendezVous confirmationRepo  ) {
        this.repo = repo;
        this.patientRepo = patientRepo;
       
        this.confirmationRepo = confirmationRepo;
    }

    // ===================== CRUD =====================

    @GetMapping
    public List<RendezVousNonConfirme> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RendezVousNonConfirme> getById(@PathVariable Integer id) {
        Optional<RendezVousNonConfirme> rdv = repo.findById(id);
        return rdv.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody RendezVousNonConfirme in) {
        try {
            in.setIdFactPriseRendezVous(null); // force INSERT
            RendezVousNonConfirme saved = repo.save(in);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur création RDV : " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody RendezVousNonConfirme newRdv) {
        try {
            return repo.findById(id)
                    .map(rdv -> {
                        rdv.setIdDimPatient(newRdv.getIdDimPatient());
                        rdv.setIdDimActe(newRdv.getIdDimActe());
                        rdv.setIdDimConfirmationRendezVous(newRdv.getIdDimConfirmationRendezVous());
                        rdv.setIdDimDevis(newRdv.getIdDimDevis());
                        rdv.setDatePrevisionnelle(newRdv.getDatePrevisionnelle());
                        rdv.setHeurePrevisionnelle(newRdv.getHeurePrevisionnelle());
                        rdv.setCommentaires(newRdv.getCommentaires());
                        return ResponseEntity.ok(repo.save(rdv));
                    })
                    .orElseGet(() -> {
                        newRdv.setIdFactPriseRendezVous(id); // upsert
                        return ResponseEntity.ok(repo.save(newRdv));
                    });
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur update RDV : " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        try {
            if (!repo.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("RDV introuvable (id=" + id + ")");
            }
            repo.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur suppression RDV : " + e.getMessage());
        }
    }

    // Liste des RDV non confirmés (id_dim_confirmation_rendez_vous = 0)
    @GetMapping("/non-confirmes")
    public List<RendezVousNonConfirme> getNonConfirmedAppointments() {
        return repo.findNonConfirmedAppointments();
    }

    



}
