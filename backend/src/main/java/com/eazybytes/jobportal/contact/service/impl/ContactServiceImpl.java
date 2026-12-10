package com.eazybytes.jobportal.contact.service.impl;

import com.eazybytes.jobportal.contact.service.IContactService;
import com.eazybytes.jobportal.dto.ContactRequestDto;
import com.eazybytes.jobportal.entity.Contact;
import com.eazybytes.jobportal.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;

import static java.sql.Types.NULL;


@RequiredArgsConstructor
@Service
public class ContactServiceImpl implements IContactService {


    private final ContactRepository contactRepository;

    @Override
    public boolean saveContact(ContactRequestDto contactRequestDto){
        boolean result=false;
        Contact contact = contactRepository.save(transformToEntity(contactRequestDto));
        if(contact != null && contact.getId()!=null){
            result=true;
        }
        return result;
    }

    //Mapper Logic to transfer data From DTO to Entity Object.
    //One way of transferring is using Setter and Getter Methods.
    private Contact transformToEntity(ContactRequestDto contactRequestDto){
        Contact contact = new Contact();
        //we gonna get name of dto object and assign to contact.
        contact.setName(contactRequestDto.name());
        //Below method will copy all fields from bELOW soURCE TO dESTINATION
        BeanUtils.copyProperties(contactRequestDto,contact);
        contact.setCreatedAt(Instant.now());
        contact.setCreatedBy("System");
        if (contact.getStatus() == null || contact.getStatus().isBlank()) {
            contact.setStatus("NEW");
        }
        return contact;
    }
}
