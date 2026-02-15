package csd230.lab1.controllers;

import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.repositories.MagazineRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Magazine REST API", description = "JSON API for managing magazines")
@RestController
@RequestMapping("/api/rest/magazines")
@CrossOrigin(origins = "*")
public class MagazineRestController {

    private final MagazineRepository magazineRepository;

    public MagazineRestController(MagazineRepository magazineRepository) {
        this.magazineRepository = magazineRepository;
    }

    // ---------------------------------------------------------
    // GET ALL
    // ---------------------------------------------------------
    @Operation(summary = "Get all magazines as JSON")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Magazines retrieved successfully")
    })
    @GetMapping
    public List<MagazineEntity> all() {
        return magazineRepository.findAll();
    }

    // ---------------------------------------------------------
    // GET ONE
    // ---------------------------------------------------------
    @Operation(summary = "Get a single magazine by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Magazine found"),
            @ApiResponse(responseCode = "404", description = "Magazine not found")
    })
    @GetMapping("/{id}")
    public MagazineEntity getMagazine(@PathVariable Long id) {
        return magazineRepository.findById(id)
                .orElseThrow(() -> new MagazineNotFoundException(id));
    }

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------
    @Operation(summary = "Create a new magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Magazine created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid magazine data")
    })
    @PostMapping
    public MagazineEntity newMagazine(@RequestBody MagazineEntity newMagazine) {
        return magazineRepository.save(newMagazine);
    }

    // ---------------------------------------------------------
    // UPDATE / REPLACE
    // ---------------------------------------------------------
    @Operation(summary = "Update or replace a magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Magazine updated successfully"),
            @ApiResponse(responseCode = "201", description = "Magazine created because it did not exist"),
            @ApiResponse(responseCode = "400", description = "Invalid magazine data")
    })
    @PutMapping("/{id}")
    public MagazineEntity replaceMagazine(@RequestBody MagazineEntity newMagazine, @PathVariable Long id) {
        return magazineRepository.findById(id)
                .map(mag -> {
                    mag.setTitle(newMagazine.getTitle());
                    mag.setPrice(newMagazine.getPrice());
                    mag.setCopies(newMagazine.getCopies());
                    mag.setOrderQty(newMagazine.getOrderQty());
                    mag.setCurrentIssue(newMagazine.getCurrentIssue());
                    return magazineRepository.save(mag);
                })
                .orElseGet(() -> {
                    newMagazine.setId(id);
                    return magazineRepository.save(newMagazine);
                });
    }

    // ---------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------
    @Operation(summary = "Delete a magazine")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Magazine deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Magazine not found")
    })
    @DeleteMapping("/{id}")
    public void deleteMagazine(@PathVariable Long id) {
        magazineRepository.deleteById(id);
    }
}