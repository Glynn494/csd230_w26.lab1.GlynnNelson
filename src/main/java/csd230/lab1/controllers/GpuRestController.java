package csd230.lab1.controllers;

import csd230.lab1.entities.GpuEntity;
import csd230.lab1.repositories.GpuRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "GPU REST API", description = "JSON API for managing GPUs")
@RestController
@RequestMapping("/api/rest/gpus")
@CrossOrigin(origins = "*")
public class GpuRestController {

    private final GpuRepository gpuRepository;

    public GpuRestController(GpuRepository gpuRepository) {
        this.gpuRepository = gpuRepository;
    }

    // ---------------------------------------------------------
    // GET ALL
    // ---------------------------------------------------------
    @Operation(summary = "Get all GPUs as JSON")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "GPUs retrieved successfully")
    })
    @GetMapping
    public List<GpuEntity> all() {
        return gpuRepository.findAll();
    }

    // ---------------------------------------------------------
    // GET ONE
    // ---------------------------------------------------------
    @Operation(summary = "Get a single GPU by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "GPU found"),
            @ApiResponse(responseCode = "404", description = "GPU not found")
    })
    @GetMapping("/{id}")
    public GpuEntity getGpu(@PathVariable Long id) {
        return gpuRepository.findById(id)
                .orElseThrow(() -> new GpuNotFoundException(id));
    }

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------
    @Operation(summary = "Create a new GPU")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "GPU created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid GPU data")
    })
    @PostMapping
    public GpuEntity newGpu(@RequestBody GpuEntity newGpu) {
        return gpuRepository.save(newGpu);
    }

    // ---------------------------------------------------------
    // UPDATE / REPLACE
    // ---------------------------------------------------------
    @Operation(summary = "Update or replace a GPU")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "GPU updated successfully"),
            @ApiResponse(responseCode = "201", description = "GPU created because it did not exist"),
            @ApiResponse(responseCode = "400", description = "Invalid GPU data")
    })
    @PutMapping("/{id}")
    public GpuEntity replaceGpu(@RequestBody GpuEntity newGpu, @PathVariable Long id) {
        return gpuRepository.findById(id)
                .map(gpu -> {
                    gpu.setWarrantyMonths(newGpu.getWarrantyMonths());
                    gpu.setVramGb(newGpu.getVramGb());
                    return gpuRepository.save(gpu);
                })
                .orElseGet(() -> {
                    newGpu.setId(id);
                    return gpuRepository.save(newGpu);
                });
    }

    // ---------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------
    @Operation(summary = "Delete a GPU")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "GPU deleted successfully"),
            @ApiResponse(responseCode = "404", description = "GPU not found")
    })
    @DeleteMapping("/{id}")
    public void deleteGpu(@PathVariable Long id) {
        gpuRepository.deleteById(id);
    }
}