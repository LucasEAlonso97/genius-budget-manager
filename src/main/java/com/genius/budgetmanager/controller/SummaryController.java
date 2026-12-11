package com.genius.budgetmanager.controller;

import com.genius.budgetmanager.model.BudgetSummary;
import com.genius.budgetmanager.model.ClientSummary;
import com.genius.budgetmanager.model.GlobalBudgetSummary;
import com.genius.budgetmanager.service.SummaryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/campaigns")
@Tag(name = "Resumenes", description = "Resumenes de campañas y presupuesto")
public class SummaryController {

    @Autowired
    private SummaryService summaryService;

    @GetMapping("/summary")
    @Operation(
        summary = "Resumen global de presupuesto",
        description = "Agrega KPIs de todas las campañas activas: total asignado, gastado, disponible y porcentaje de consumo."
    )
    public ResponseEntity<GlobalBudgetSummary> getGlobalBudgetSummary() {
        return ResponseEntity.ok(summaryService.getGlobalBudgetSummary());
    }

    @GetMapping("/{id}/summary")
    @Operation(
        summary = "Resumen de presupuesto",
        description = "Retorna el resumen de uso de presupuesto de la campaña."
    )
    public ResponseEntity<BudgetSummary> getBudgetSummary(@PathVariable Long id) {
        return ResponseEntity.ok(summaryService.getBudgetSummary(id));
    }

    @GetMapping("client/summary")
    @Operation(
        summary = "Listar resumen por cliente con campañas activas",
        description = "Retorna resumen por cliente. Solo acepta filtro obligatorio por cliente."
    )
    public ResponseEntity<ClientSummary> getSummaryByClientAndStatus(
        @RequestParam(required = true) String client,
        @RequestParam(defaultValue = "active") String status
    ) {
        if (client != null && !client.isBlank()) {
            return ResponseEntity.ok(summaryService.getSummaryByClientAndStatus(client, status));
        }
        return ResponseEntity.badRequest().build();
    }
}
