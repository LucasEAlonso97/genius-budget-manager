package com.genius.budgetmanager.controller;

import com.genius.budgetmanager.dto.CampaignRequest;
import com.genius.budgetmanager.dto.CampaignResponse;
import com.genius.budgetmanager.dto.ErrorResponse;
import com.genius.budgetmanager.model.BudgetUpdateRequest;
import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.service.CampaignHelper;
import com.genius.budgetmanager.service.CampaignService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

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
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Campaña creada",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = CampaignResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos al crear la campaña",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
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
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de campañas obtenida correctamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = Campaign.class))
            )
        )
    })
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
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Campaña encontrada",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Campaign.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Campaña no encontrada",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    public ResponseEntity<Campaign> getCampaignById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignHelper.getCampaignById(id));
    }

    @PutMapping("/{id}/budget")
    @Operation(
        summary = "Actualizar presupuesto de la campaña",
        description = "Actualiza el presupuesto de una campaña activa."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Presupuesto actualizado",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Campaign.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos al actualizar el presupuesto",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Campaña no encontrada",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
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
/*Se corrigió el schema del POST (de Campaign a CampaignResponse) y su código de error (404 a 400), se corrigió el PUT de 201 a 200 agregando el 400, y se documentaron los @ApiResponses faltantes en ambos GET usando ErrorResponse.*/