package com.genius.budgetmanager.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.genius.budgetmanager.dto.ErrorResponse;
import com.genius.budgetmanager.model.Expense;
import com.genius.budgetmanager.service.ExpenseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/campaigns")
@Tag(name = "Gastos", description = "Gestion de gastos de las campañas")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @GetMapping("/{id}/expenses")
    @Operation(summary = "Listar gastos de una campaña")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de gastos obtenida correctamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = Expense.class))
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
    public ResponseEntity<List<Expense>> getExpenses(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpensesByCampaign(id));
    }

    @PostMapping("/{id}/expenses")
    @Operation(summary = "Registrar un gasto en una campaña")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Gasto registrado",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Expense.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos al registrar el gasto",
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
    public ResponseEntity<Expense> addExpense(@PathVariable Long id, @RequestBody Expense expense) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(expenseService.addExpense(id, expense));
    }

}

/*Se agregaron @ApiResponses explícitos al GET /{id}/expenses (200 array de Expense y 404), y se sumó la respuesta 400 al POST /{id}/expenses tipando los errores con ErrorResponse. */