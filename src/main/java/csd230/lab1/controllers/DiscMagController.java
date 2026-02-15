package csd230.lab1.controllers;

import csd230.lab1.entities.DiscMagEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.repositories.DiscMagRepository;
import csd230.lab1.repositories.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "DiscMag", description = "Operations related to Disc Magazine Management")
@Controller
@RequestMapping("/discmag")
public class DiscMagController {

    @Autowired
    private DiscMagRepository discMagRepository;

    @Autowired
    private CartRepository cartRepository;

    @Operation(
            summary = "Get all disc magazines",
            description = "Returns the HTML view of the disc magazine list"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public String getAllDiscMags(Model model) {
        model.addAttribute("discmags", discMagRepository.findAll());
        return "discMagList";
    }

    @Operation(
            summary = "Get disc magazine by ID",
            description = "Displays details for a specific disc magazine"
    )
    @ApiResponse(responseCode = "200", description = "Disc magazine found and displayed")
    @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    @GetMapping("/{id}")
    public String getDiscMagById(@PathVariable Long id, Model model) {
        DiscMagEntity discMag = discMagRepository.findById(id).orElse(null);
        model.addAttribute("discmag", discMag);
        return "discMagDetails";
    }

    @Operation(
            summary = "Show form to add a new disc magazine",
            description = "Displays the HTML form for creating a new disc magazine"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @GetMapping("/add")
    public String addDiscMagForm(Model model) {
        model.addAttribute("discmag", new DiscMagEntity());
        return "addDiscMag";
    }

    @Operation(
            summary = "Add a new disc magazine",
            description = "Saves a new disc magazine to the database"
    )
    @ApiResponse(responseCode = "302", description = "Disc magazine added and redirected to list")
    @PostMapping("/add")
    public String addDiscMag(@ModelAttribute DiscMagEntity discMag) {
        discMagRepository.save(discMag);
        return "redirect:/discmag";
    }

    @Operation(
            summary = "Show form to edit a disc magazine",
            description = "Displays the HTML form for editing an existing disc magazine"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    @GetMapping("/edit/{id}")
    public String editDiscMagForm(@PathVariable Long id, Model model) {
        DiscMagEntity discMag = discMagRepository.findById(id).orElse(null);
        model.addAttribute("discmag", discMag);
        return "editDiscMag";
    }

    @Operation(
            summary = "Edit an existing disc magazine",
            description = "Updates disc magazine details in the database"
    )
    @ApiResponse(responseCode = "302", description = "Disc magazine updated and redirected to list")
    @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    @PostMapping("/edit/{id}")
    public String editDiscMag(@PathVariable Long id, @ModelAttribute DiscMagEntity updatedDiscMag) {
        DiscMagEntity existingDiscMag = discMagRepository.findById(id).orElse(null);

        if (existingDiscMag != null) {
            existingDiscMag.setTitle(updatedDiscMag.getTitle());
            existingDiscMag.setPrice(updatedDiscMag.getPrice());
            existingDiscMag.setCopies(updatedDiscMag.getCopies());
            existingDiscMag.setOrderQty(updatedDiscMag.getOrderQty());
            existingDiscMag.setCurrentIssue(updatedDiscMag.getCurrentIssue());
            existingDiscMag.setHasDisc(updatedDiscMag.isHasDisc());
            discMagRepository.save(existingDiscMag);
        }

        return "redirect:/discmag";
    }

    @Operation(
            summary = "Delete a disc magazine",
            description = "Removes a disc magazine from the database and any carts containing it"
    )
    @ApiResponse(responseCode = "302", description = "Disc magazine deleted and redirected to list")
    @ApiResponse(responseCode = "404", description = "Disc magazine not found")
    @GetMapping("/delete/{id}")
    public String deleteDiscMag(@PathVariable Long id) {
        DiscMagEntity discMag = discMagRepository.findById(id).orElse(null);

        if (discMag != null) {
            for (CartEntity cart : discMag.getCarts()) {
                cart.getProducts().remove(discMag);
                cartRepository.save(cart);
            }
            discMagRepository.deleteById(id);
        }

        return "redirect:/discmag";
    }
}