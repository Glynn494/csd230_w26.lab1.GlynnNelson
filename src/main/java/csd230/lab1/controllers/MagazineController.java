package csd230.lab1.controllers;

import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.repositories.MagazineRepository;
import csd230.lab1.repositories.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Magazines", description = "Operations related to Magazine Management")
@Controller
@RequestMapping("/magazines")
public class MagazineController {

    @Autowired
    private MagazineRepository magazineRepository;

    @Autowired
    private CartRepository cartRepository;

    @Operation(
            summary = "Get all magazines",
            description = "Returns the HTML view of the magazine list"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public String getAllMagazines(Model model) {
        model.addAttribute("magazines", magazineRepository.findAll());
        return "magazineList";
    }

    @Operation(
            summary = "Get magazine by ID",
            description = "Displays details for a specific magazine"
    )
    @ApiResponse(responseCode = "200", description = "Magazine found and displayed")
    @ApiResponse(responseCode = "404", description = "Magazine not found")
    @GetMapping("/{id}")
    public String getMagazineById(@PathVariable Long id, Model model) {
        MagazineEntity magazine = magazineRepository.findById(id).orElse(null);
        model.addAttribute("magazine", magazine);
        return "magazineDetails";
    }

    @Operation(
            summary = "Show form to add a new magazine",
            description = "Displays the HTML form for creating a new magazine"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @GetMapping("/add")
    public String addMagazineForm(Model model) {
        model.addAttribute("magazine", new MagazineEntity());
        return "addMagazine";
    }

    @Operation(
            summary = "Add a new magazine",
            description = "Saves a new magazine to the database"
    )
    @ApiResponse(responseCode = "302", description = "Magazine added and redirected to list")
    @PostMapping("/add")
    public String addMagazine(@ModelAttribute MagazineEntity magazine) {
        magazineRepository.save(magazine);
        return "redirect:/magazines";
    }

    @Operation(
            summary = "Show form to edit a magazine",
            description = "Displays the HTML form for editing an existing magazine"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @ApiResponse(responseCode = "404", description = "Magazine not found")
    @GetMapping("/edit/{id}")
    public String editMagazineForm(@PathVariable Long id, Model model) {
        MagazineEntity magazine = magazineRepository.findById(id).orElse(null);
        model.addAttribute("magazine", magazine);
        return "editMagazine";
    }

    @Operation(
            summary = "Edit an existing magazine",
            description = "Updates magazine details in the database"
    )
    @ApiResponse(responseCode = "302", description = "Magazine updated and redirected to list")
    @ApiResponse(responseCode = "404", description = "Magazine not found")
    @PostMapping("/edit/{id}")
    public String editMagazine(@PathVariable Long id, @ModelAttribute MagazineEntity updatedMagazine) {
        MagazineEntity existingMagazine = magazineRepository.findById(id).orElse(null);

        if (existingMagazine != null) {
            existingMagazine.setTitle(updatedMagazine.getTitle());
            existingMagazine.setPrice(updatedMagazine.getPrice());
            existingMagazine.setCopies(updatedMagazine.getCopies());
            existingMagazine.setOrderQty(updatedMagazine.getOrderQty());
            existingMagazine.setCurrentIssue(updatedMagazine.getCurrentIssue());
            magazineRepository.save(existingMagazine);
        }

        return "redirect:/magazines";
    }

    @Operation(
            summary = "Delete a magazine",
            description = "Removes a magazine from the database and any carts containing it"
    )
    @ApiResponse(responseCode = "302", description = "Magazine deleted and redirected to list")
    @ApiResponse(responseCode = "404", description = "Magazine not found")
    @GetMapping("/delete/{id}")
    public String deleteMagazine(@PathVariable Long id) {
        MagazineEntity magazine = magazineRepository.findById(id).orElse(null);

        if (magazine != null) {
            for (CartEntity cart : magazine.getCarts()) {
                cart.getProducts().remove(magazine);
                cartRepository.save(cart);
            }
            magazineRepository.deleteById(id);
        }

        return "redirect:/magazines";
    }
}