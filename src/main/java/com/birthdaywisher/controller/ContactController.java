package com.birthdaywisher.controller;

import com.birthdaywisher.dto.ContactDTO;
import com.birthdaywisher.model.Contact;
import com.birthdaywisher.model.User;
import com.birthdaywisher.service.ContactService;
import com.birthdaywisher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/contacts")
public class ContactController {
    private static final Logger logger = LoggerFactory.getLogger(ContactController.class);

    @Autowired
    private ContactService contactService;
    @Autowired
    private UserService userService;

    @GetMapping
    public String listContacts(Model model, Principal principal, HttpServletResponse response) {
        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        User user = userService.findByEmail(principal.getName()).orElse(null);
        List<Contact> contacts = contactService.findByUser(user);
        
        // Convert to DTOs to avoid circular reference issues
        List<ContactDTO> contactDTOs = contacts.stream()
            .map(contact -> new ContactDTO(
                contact.getId(),
                contact.getName(),
                contact.getMobileNumber(),
                contact.getDob(),
                contact.getAnniversary()
            ))
            .toList();
        
        model.addAttribute("contacts", contactDTOs);
        return "contacts";
    }


    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> addContact(@RequestBody ContactDTO contactDTO, Principal principal) {
        try {
            logger.info("Received ContactDTO: {}", contactDTO);
            logger.info("Name: {}", contactDTO.getName());
            logger.info("Mobile: {}", contactDTO.getMobileNumber());
            logger.info("DOB: {}", contactDTO.getDob());
            logger.info("Anniversary: {}", contactDTO.getAnniversary());

            User user = userService.findByEmail(principal.getName()).orElse(null);
            if (user == null) {
                logger.warn("User not found for principal: {}", principal.getName());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
            }

            Contact contact = new Contact();
            contact.setName(contactDTO.getName());
            contact.setMobileNumber(contactDTO.getMobileNumber());
            contact.setDob(contactDTO.getDob());
            contact.setAnniversary(contactDTO.getAnniversary());
            contact.setUser(user);

            Contact savedContact = contactService.save(contact);
            logger.info("Saved Contact: {}", savedContact);

            // Explicitly return as JSON
            return ResponseEntity.ok().body(new ContactDTO(
                savedContact.getId(),
                savedContact.getName(),
                savedContact.getMobileNumber(),
                savedContact.getDob(),
                savedContact.getAnniversary()
            ));
        } catch (Exception e) {
            logger.error("Error adding contact: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error adding contact. Please try again.");
        }
    }

    @PutMapping("/edit/{id}")
    @ResponseBody
    public ResponseEntity<?> editContact(@PathVariable Long id, @RequestBody ContactDTO contactDTO, Principal principal) {
        try {
            Contact contact = contactService.findById(id).orElse(null);
            if (contact == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Contact not found");
            }
            
            // Verify that the contact belongs to the current user
            User user = userService.findByEmail(principal.getName()).orElse(null);
            if (user == null || !contact.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }
            
            // Update contact fields from DTO
            contact.setName(contactDTO.getName());
            contact.setMobileNumber(contactDTO.getMobileNumber());
            contact.setDob(contactDTO.getDob());
            contact.setAnniversary(contactDTO.getAnniversary());
            
            Contact savedContact = contactService.save(contact);
            
            // Convert back to DTO to avoid circular reference
            ContactDTO responseDTO = new ContactDTO(
                savedContact.getId(),
                savedContact.getName(),
                savedContact.getMobileNumber(),
                savedContact.getDob(),
                savedContact.getAnniversary()
            );
            
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error updating contact: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteContact(@PathVariable Long id, Principal principal) {
        try {
            Contact contact = contactService.findById(id).orElse(null);
            if (contact == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Contact not found");
            }
            
            // Verify that the contact belongs to the current user
            User user = userService.findByEmail(principal.getName()).orElse(null);
            if (user == null || !contact.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }
            
            contactService.delete(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error deleting contact: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    @ResponseBody
    public List<ContactDTO> getContactsList(Principal principal) {
        User user = userService.findByEmail(principal.getName()).orElse(null);
        if (user == null) {
            return List.of();
        }
        List<Contact> contacts = contactService.findByUser(user);
        return contacts.stream()
            .map(contact -> new ContactDTO(
                contact.getId(),
                contact.getName(),
                contact.getMobileNumber(),
                contact.getDob(),
                contact.getAnniversary()
            ))
            .toList();
    }
}
