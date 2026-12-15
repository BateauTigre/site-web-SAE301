package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.service.TableauDeBord;
import iut.nantes.sae301.boutique.service.TableauDeBordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Tableau de bord de l'administrateur (besoin Am) : ventes, stock et dons sur une période,
 * avec export CSV du rapport (optionnel dans le dossier).
 */
@Controller
public class TableauDeBordController {

    @Autowired
    private TableauDeBordService tableauDeBordService;

    @GetMapping("/admin/tableau-de-bord")
    public String tableauDeBord(@RequestParam(required = false) String debut, @RequestParam(required = false) String fin,
                                Model model) {
        LocalDate[] periode = periode(debut, fin, model);
        model.addAttribute("tableau", tableauDeBordService.calculer(periode[0], periode[1]));
        return "admin/tableau-de-bord";
    }

    /** HORS COURS : ResponseEntity pour renvoyer un fichier à télécharger au lieu d'une page. */
    @GetMapping("/admin/tableau-de-bord/export")
    public ResponseEntity<byte[]> exporter(@RequestParam(required = false) String debut,
                                           @RequestParam(required = false) String fin) {
        LocalDate[] periode = periode(debut, fin, null);
        TableauDeBord tableau = tableauDeBordService.calculer(periode[0], periode[1]);
        // BOM UTF-8 en tête : le tableur reconnaît les accents.
        byte[] contenu = ("﻿" + tableauDeBordService.exporterCsv(tableau)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rapport-" + periode[0] + "-au-" + periode[1] + ".csv\"")
                .body(contenu);
    }

    /** Période demandée ; par défaut les 30 derniers jours. Une date invalide est remplacée et signalée. */
    private LocalDate[] periode(String debut, String fin, Model model) {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate d = aujourdHui.minusDays(30);
        LocalDate f = aujourdHui;
        try {
            if (debut != null && !debut.isBlank()) {
                d = LocalDate.parse(debut);
            }
            if (fin != null && !fin.isBlank()) {
                f = LocalDate.parse(fin);
            }
        } catch (DateTimeParseException e) {
            if (model != null) {
                model.addAttribute("messageFiltre", "Date invalide : la période des 30 derniers jours est affichée.");
            }
            d = aujourdHui.minusDays(30);
            f = aujourdHui;
        }
        if (d.isAfter(f)) {
            LocalDate t = d;
            d = f;
            f = t;
            if (model != null) {
                model.addAttribute("messageFiltre", "Les dates étaient inversées : elles ont été remises dans l'ordre.");
            }
        }
        return new LocalDate[]{d, f};
    }
}
