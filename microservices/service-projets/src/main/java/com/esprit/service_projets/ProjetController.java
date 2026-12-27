package com.esprit.service_projets;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjetController {

    @GetMapping("/projets")
    public List<Map<String, Object>> projets() {
        return List.of(
            Map.of("id", 1, "nom", "Gestion des projets", "classe", "4Actuariat"),
            Map.of("id", 2, "nom", "Suivi des entreprises", "classe", "4Actuariat"));
    }
}
