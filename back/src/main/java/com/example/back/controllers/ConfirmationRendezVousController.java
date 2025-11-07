package com.example.back.controllers;

import com.example.back.entities.ConfirmationRendezVous;
import com.example.back.entities.Patient;
import com.example.back.entities.RendezVousNonConfirme;
import com.example.back.repositories.RepoConfirmationRendezVous;
import com.example.back.repositories.RepoRendezVousNonConfirme;
import com.example.back.repositories.RepoPatient;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RestController
@RequestMapping("/api/rendezvous")
public class ConfirmationRendezVousController {

    private static final Logger log = LoggerFactory.getLogger(ConfirmationRendezVousController.class);
    
    private final RepoConfirmationRendezVous repository;
    private final RepoPatient patientRepo;

    public ConfirmationRendezVousController(RepoConfirmationRendezVous repository,
                                            RepoPatient patientRepo ) {
        this.repository = repository;
        
        this.patientRepo = patientRepo ;
        
    }

    // ---- CRUD de base ----

    @GetMapping
    public List<ConfirmationRendezVous> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{idDim}")
    public ConfirmationRendezVous getById(@PathVariable Integer idDim) {
        return repository.findById(idDim)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rendez-vous " + idDim + " introuvable"));
    }

    @PostMapping
    public ConfirmationRendezVous create(@RequestBody ConfirmationRendezVous body) {
        return repository.save(body);
    }

    @PutMapping("/{idDim}")
    public ConfirmationRendezVous update(@PathVariable Integer idDim,
                                         @RequestBody ConfirmationRendezVous body) {
        return repository.findById(idDim)
                .map(rdv -> {
                    rdv.setIdPatient(body.getIdPatient());
                    rdv.setId(body.getId());
                    rdv.setIdActe(body.getIdActe());
                    rdv.setIdPersonnel(body.getIdPersonnel());
                    rdv.setIdFauteuil(body.getIdFauteuil());
                    rdv.setDateRdvConfirme(body.getDateRdvConfirme());
                    rdv.setHeureRdvConfirme(body.getHeureRdvConfirme());
                    rdv.setDateArriveePatient(body.getDateArriveePatient());
                    rdv.setHeureArriveePatient(body.getHeureArriveePatient());
                    rdv.setRdvDuree(body.getRdvDuree());
                    rdv.setHeureSalleAttente(body.getHeureSalleAttente());
                    rdv.setHeureSortie(body.getHeureSortie());
                    return repository.save(rdv);
                })
                .orElseGet(() -> repository.save(body));
    }

    @DeleteMapping("/{idDim}")
    public void delete(@PathVariable Integer idDim) {
        repository.deleteById(idDim);
    }



}
