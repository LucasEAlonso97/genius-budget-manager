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

import com.genius.budgetmanager.model.Expense;
import com.genius.budgetmanager.service.ExpenseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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
    public ResponseEntity<List<Expense>> getExpenses(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpensesByCampaign(id));
    }

    @PostMapping("/{id}/expenses")
    @Operation(summary = "Registrar un gasto en una campaña")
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
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(expenseService.addExpense(id, expense));
    }

}
