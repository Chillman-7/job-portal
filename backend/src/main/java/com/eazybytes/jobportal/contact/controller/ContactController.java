package com.eazybytes.jobportal.contact.controller;


import com.eazybytes.jobportal.contact.service.IContactService;
import com.eazybytes.jobportal.dto.ContactRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.service.annotation.GetExchange;

@Slf4j
@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final IContactService contactService;

    @PostMapping(version="1.0")
    public ResponseEntity<String> saveContactMsg(@RequestBody @Valid ContactRequestDto contactRequestDto){
        try{
            boolean isSaved=contactService.saveContact(contactRequestDto);
            if(isSaved){
                return ResponseEntity.status(HttpStatus.CREATED).body("Request PROCESSED successfully");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Request is not PROCESSED successfully");
        }catch(Exception e){
            log.error("Failed to save contact message", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Request is not PROCESSED successfully");
        }

    }

    @GetMapping
    public ResponseEntity<String> fetchOpenContacts(@RequestParam @Validated @NotBlank(message="Status Cant be Blank") String status){
        return ResponseEntity.ok("These are Contacts with given status" + status);


    }















}
