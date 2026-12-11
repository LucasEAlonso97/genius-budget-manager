package com.genius.budgetmanager.controller;

import com.genius.budgetmanager.dto.CampaignRequest;
import com.genius.budgetmanager.dto.CampaignResponse;

import com.genius.budgetmanager.model.BudgetSummary;
import com.genius.budgetmanager.model.BudgetUpdateRequest;
import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.model.ClientSummary;
import com.genius.budgetmanager.model.Expense;
import com.genius.budgetmanager.model.GlobalBudgetSummary;
import com.genius.budgetmanager.service.CampaignService;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.net.URI;

@RestController
@RequestMapping("/api/campaigns")
@Tag(name = "Campaigns", description = "Gestion de campañas y presupuestos")
public class CampaignController {

    @Autowired
    private CampaignService campaignService;

    @GetMapping
    @Operation(
        summary = "Listar campañas",
        description = "Retorna todas las campañas. Acepta filtro opcional por status o cliente."
    )
    public ResponseEntity<List<Campaign>> getCampaigns(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String client) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(campaignService.getCampaignsByStatus(status));
        }

        if (client != null && !client.isBlank()) {
            return ResponseEntity.ok(campaignService.getCampaignsByClient(client));
        }

        return ResponseEntity.ok(campaignService.getAllCampaigns());
    }

    @GetMapping("/summary")
    @Operation(
        summary = "Resumen global de presupuesto",
        description = "Agrega KPIs de todas las campañas activas: total asignado, gastado, disponible y porcentaje de consumo."
    )
    public ResponseEntity<GlobalBudgetSummary> getGlobalBudgetSummary() {
        return ResponseEntity.ok(campaignService.getGlobalBudgetSummary());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener campaña por ID")
    public ResponseEntity<Campaign> getCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignById(id));
    }

    @GetMapping("/{id}/summary")
    @Operation(
        summary = "Resumen de presupuesto",
        description = "Retorna el resumen de uso de presupuesto de la campaña."
    )
    public ResponseEntity<BudgetSummary> getBudgetSummary(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getBudgetSummary(id));
    }

    @GetMapping("/{id}/expenses")
    @Operation(summary = "Listar gastos de una campaña")
    public ResponseEntity<List<Expense>> getExpenses(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getExpensesByCampaign(id));
    }

    @PostMapping("/{id}/expenses")
    @Operation(summary = "Registrar un gasto en la campaña")
    @ApiResponses( value = {
        @ApiResponse(
            responseCode = "201",
            description = "Gasto registrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Expense.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Error al registrar un gasto",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = java.util.Map.class),
                examples = @ExampleObject(
                    value = "{\"error\": \"string\"}"
                )
            )
        )
    })
    public ResponseEntity<Expense> addExpense(@PathVariable Long id, @RequestBody Expense expense) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campaignService.addExpense(id, expense));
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
            return ResponseEntity.ok(campaignService.getSummaryByClientAndStatus(client, status));
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}/budget")
    @Operation(
        summary = "Actualizar presupuesto de la campaña",
        description = "Actualiza el presupuesto de una campaña activa."
    )
    @ApiResponses( value = {
        @ApiResponse(
            responseCode = "201",
            description = "Presupuesto actualizado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Campaign.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Error al actualizar el presupuesto",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = java.util.Map.class),
                examples = @ExampleObject(
                    value = "{\"error\": \"string\"}"
                )
            )
        )
    })
    public ResponseEntity<Campaign> updateBudget(@PathVariable Long id, @RequestBody BudgetUpdateRequest request) {
        return ResponseEntity.ok(campaignService.updateBudget(id, request.getBudget()));
    }

    @PostMapping
    @Operation(
        summary = "Crear una campaña",
        description = "Registra una nueva campaña con su presupuesto y gasto inicial"
    )
    @ApiResponses( value = {
        @ApiResponse(
            responseCode = "201",
            description = "Campaña creada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Campaign.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Datos invalidos al crear la campaña",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = java.util.Map.class),
                examples = @ExampleObject(
                    value = "{\"error\": \"string\"}"
                )
            )
        )
    })
    public ResponseEntity<CampaignResponse> create(@RequestBody CampaignRequest request) {
        CampaignResponse created = campaignService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}
