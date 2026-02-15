package csd230.lab1.controllers;

import csd230.lab1.entities.DiscMagEntity;
import csd230.lab1.repositories.DiscMagRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "DiscMag REST API", description = "JSON API for managing disc magazines")
@RestController
@RequestMapping("/api/rest/discmags")
@CrossOrigin(origins = "*")
public class DiscMagRestController {

    private final DiscMagRepository discMagRepository;

    public DiscMagRestController(DiscMagRepository discMagRepository) {
        this.discMagRepository = discMagRepository;
    }

    // ---------------------------------------------------------
    // GET ALL
    // ---------------------------------------------------------
    @Operation(summary = "Get all disc magazines as JSON")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disc magazines retrieved successfully")
    })
    @GetMapping
    public List<DiscMagEntity> all() {
        return discMagRepository.findAll();
    }

    // ---------------------------------------------------------
    // GET ONE
    // ---------------------------------------------------------
    @Operation(summary = "Get a single disc magazine by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disc magazine found"),
            @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    })
    @GetMapping("/{id}")
    public DiscMagEntity getDiscMag(@PathVariable Long id) {
        return discMagRepository.findById(id)
                .orElseThrow(() -> new DiscMagNotFoundException(id));
    }

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------
    @Operation(summary = "Create a new disc magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Disc magazine created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid disc magazine data")
    })
    @PostMapping
    public DiscMagEntity newDiscMag(@RequestBody DiscMagEntity newDiscMag) {
        return discMagRepository.save(newDiscMag);
    }

    // ---------------------------------------------------------
    // UPDATE / REPLACE
    // ---------------------------------------------------------
    @Operation(summary = "Update or replace a disc magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disc magazine updated successfully"),
            @ApiResponse(responseCode = "201", description = "Disc magazine created because it did not exist"),
            @ApiResponse(responseCode = "400", description = "Invalid disc magazine data")
    })
    @PutMapping("/{id}")
    public DiscMagEntity replaceDiscMag(@RequestBody DiscMagEntity newDiscMag, @PathVariable Long id) {
        return discMagRepository.findById(id)
                .map(dm -> {
                    dm.setTitle(newDiscMag.getTitle());
                    dm.setPrice(newDiscMag.getPrice());
                    dm.setCopies(newDiscMag.getCopies());
                    dm.setOrderQty(newDiscMag.getOrderQty());
                    dm.setCurrentIssue(newDiscMag.getCurrentIssue());
                    dm.setHasDisc(newDiscMag.isHasDisc());
                    return discMagRepository.save(dm);
                })
                .orElseGet(() -> {
                    newDiscMag.setId(id);
                    return discMagRepository.save(newDiscMag);
                });
    }

    // ---------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------
    @Operation(summary = "Delete a disc magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Disc magazine deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    })
    @DeleteMapping("/{id}")
    public void deleteDiscMag(@PathVariable Long id) {
        discMagRepository.deleteById(id);
    }
}