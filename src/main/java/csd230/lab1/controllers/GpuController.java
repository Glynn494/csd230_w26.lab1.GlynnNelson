package csd230.lab1.controllers;

import csd230.lab1.entities.GpuEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.repositories.GpuRepository;
import csd230.lab1.repositories.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "GPUs", description = "Operations related to GPU Management")
@Controller
@RequestMapping("/gpus")
public class GpuController {

    @Autowired
    private GpuRepository gpuRepository;

    @Autowired
    private CartRepository cartRepository;

    @Operation(
            summary = "Get all GPUs",
            description = "Returns the HTML view of the GPU list"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public String getAllGpus(Model model) {
        model.addAttribute("gpus", gpuRepository.findAll());
        return "gpuList";
    }

    @Operation(
            summary = "Get GPU by ID",
            description = "Displays details for a specific GPU"
    )
    @ApiResponse(responseCode = "200", description = "GPU found and displayed")
    @ApiResponse(responseCode = "404", description = "GPU not found")
    @GetMapping("/{id}")
    public String getGpuById(@PathVariable Long id, Model model) {
        GpuEntity gpu = gpuRepository.findById(id).orElse(null);
        model.addAttribute("gpu", gpu);
        return "gpuDetails";
    }

    @Operation(
            summary = "Show form to add a new GPU",
            description = "Displays the HTML form for creating a new GPU"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @GetMapping("/add")
    public String addGpuForm(Model model) {
        model.addAttribute("gpu", new GpuEntity());
        return "addGpu";
    }

    @Operation(
            summary = "Add a new GPU",
            description = "Saves a new GPU to the database"
    )
    @ApiResponse(responseCode = "302", description = "GPU added and redirected to list")
    @PostMapping("/add")
    public String addGpu(@ModelAttribute GpuEntity gpu) {
        gpuRepository.save(gpu);
        return "redirect:/gpus";
    }

    @Operation(
            summary = "Show form to edit a GPU",
            description = "Displays the HTML form for editing an existing GPU"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @ApiResponse(responseCode = "404", description = "GPU not found")
    @GetMapping("/edit/{id}")
    public String editGpuForm(@PathVariable Long id, Model model) {
        GpuEntity gpu = gpuRepository.findById(id).orElse(null);
        model.addAttribute("gpu", gpu);
        return "editGpu";
    }

    @Operation(
            summary = "Edit an existing GPU",
            description = "Updates GPU details in the database"
    )
    @ApiResponse(responseCode = "302", description = "GPU updated and redirected to list")
    @ApiResponse(responseCode = "404", description = "GPU not found")
    @PostMapping("/edit/{id}")
    public String editGpu(@PathVariable Long id, @ModelAttribute GpuEntity updatedGpu) {
        GpuEntity existingGpu = gpuRepository.findById(id).orElse(null);

        if (existingGpu != null) {
            existingGpu.setVramGb(updatedGpu.getVramGb());
            existingGpu.setWarrantyMonths(updatedGpu.getWarrantyMonths());
            gpuRepository.save(existingGpu);
        }

        return "redirect:/gpus";
    }

    @Operation(
            summary = "Delete a GPU",
            description = "Removes a GPU from the database and any carts containing it"
    )
    @ApiResponse(responseCode = "302", description = "GPU deleted and redirected to list")
    @ApiResponse(responseCode = "404", description = "GPU not found")
    @GetMapping("/delete/{id}")
    public String deleteGpu(@PathVariable Long id) {
        GpuEntity gpu = gpuRepository.findById(id).orElse(null);

        if (gpu != null) {
            for (CartEntity cart : gpu.getCarts()) {
                cart.getProducts().remove(gpu);
                cartRepository.save(cart);
            }
            gpuRepository.deleteById(id);
        }

        return "redirect:/gpus";
    }
}