package com.genius.budgetmanager.controller;

import com.genius.budgetmanager.dto.CampaignRequest;
import com.genius.budgetmanager.dto.CampaignResponse;

import com.genius.budgetmanager.model.BudgetUpdateRequest;
import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.service.CampaignHelper;
import com.genius.budgetmanager.service.CampaignService;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private CampaignHelper campaignHelper;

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
    public ResponseEntity<CampaignResponse> create(@Valid @RequestBody CampaignRequest request) {
        CampaignResponse created = campaignService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
        summary = "Listar campañas",
        description = "Retorna todas las campañas. Acepta filtro opcional por status o cliente."
    )
    public ResponseEntity<List<Campaign>> getCampaigns(
        @Parameter(description = "Filtrar por estado de la campana (ej: active, paused, closed, draft)")
        @RequestParam(required = false) String status,
        @Parameter(description = "Filtrar por nombre del cliente (ej: SuenoSimple, TechStore)")
        @RequestParam(required = false) String client) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(campaignHelper.getCampaignsByStatus(status));
        }

        if (client != null && !client.isBlank()) {
            return ResponseEntity.ok(campaignHelper.getCampaignsByClient(client));
        }

        return ResponseEntity.ok(campaignHelper.getAllCampaigns());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener campaña por ID")
    public ResponseEntity<Campaign> getCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignHelper.getCampaignById(id));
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
    public ResponseEntity<Campaign> updateBudget(
        @PathVariable Long id,
        @RequestBody BudgetUpdateRequest request
    ) {
        return ResponseEntity.ok(campaignService.updateBudget(id, request.getBudget()));
    }
}
