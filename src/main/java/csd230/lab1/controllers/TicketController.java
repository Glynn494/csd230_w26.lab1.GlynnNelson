package csd230.lab1.controllers;

import csd230.lab1.entities.TicketEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.repositories.TicketRepository;
import csd230.lab1.repositories.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Tickets", description = "Operations related to Ticket Management")
@Controller
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CartRepository cartRepository;

    @Operation(
            summary = "Get all tickets",
            description = "Returns the HTML view of the ticket list"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public String getAllTickets(Model model) {
        model.addAttribute("tickets", ticketRepository.findAll());
        return "ticketList";
    }

    @Operation(
            summary = "Get ticket by ID",
            description = "Displays details for a specific ticket"
    )
    @ApiResponse(responseCode = "200", description = "Ticket found and displayed")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @GetMapping("/{id}")
    public String getTicketById(@PathVariable Long id, Model model) {
        TicketEntity ticket = ticketRepository.findById(id).orElse(null);
        model.addAttribute("ticket", ticket);
        return "ticketDetails";
    }

    @Operation(
            summary = "Show form to add a new ticket",
            description = "Displays the HTML form for creating a new ticket"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @GetMapping("/add")
    public String addTicketForm(Model model) {
        model.addAttribute("ticket", new TicketEntity());
        return "addTicket";
    }

    @Operation(
            summary = "Add a new ticket",
            description = "Saves a new ticket to the database"
    )
    @ApiResponse(responseCode = "302", description = "Ticket added and redirected to list")
    @PostMapping("/add")
    public String addTicket(@ModelAttribute TicketEntity ticket) {
        ticketRepository.save(ticket);
        return "redirect:/tickets";
    }

    @Operation(
            summary = "Show form to edit a ticket",
            description = "Displays the HTML form for editing an existing ticket"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @GetMapping("/edit/{id}")
    public String editTicketForm(@PathVariable Long id, Model model) {
        TicketEntity ticket = ticketRepository.findById(id).orElse(null);
        model.addAttribute("ticket", ticket);
        return "editTicket";
    }

    @Operation(
            summary = "Edit an existing ticket",
            description = "Updates ticket details in the database"
    )
    @ApiResponse(responseCode = "302", description = "Ticket updated and redirected to list")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @PostMapping("/edit/{id}")
    public String editTicket(@PathVariable Long id, @ModelAttribute TicketEntity updatedTicket) {
        TicketEntity existingTicket = ticketRepository.findById(id).orElse(null);

        if (existingTicket != null) {
            existingTicket.setDescription(updatedTicket.getDescription());
            existingTicket.setPrice(updatedTicket.getPrice());
            ticketRepository.save(existingTicket);
        }

        return "redirect:/tickets";
    }

    @Operation(
            summary = "Delete a ticket",
            description = "Removes a ticket from the database and any carts containing it"
    )
    @ApiResponse(responseCode = "302", description = "Ticket deleted and redirected to list")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @GetMapping("/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        TicketEntity ticket = ticketRepository.findById(id).orElse(null);

        if (ticket != null) {
            for (CartEntity cart : ticket.getCarts()) {
                cart.getProducts().remove(ticket);
                cartRepository.save(cart);
            }
            ticketRepository.deleteById(id);
        }

        return "redirect:/tickets";
    }
}