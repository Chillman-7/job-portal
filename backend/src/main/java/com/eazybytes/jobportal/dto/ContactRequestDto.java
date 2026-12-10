package com.eazybytes.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

public record ContactRequestDto(

        @NotBlank(message = "Email Cannot be Empty")
        String email,

        @NotBlank(message = "Message Cannot be Empty")
        @Size(min=5,max=300,message = "Message should be between 5 and 500 Characters.")
        String message,

        @NotBlank(message = "Name Cannot be Empty")
        @Size(min=5,max=30,message = "Name should be between 5 and 100 Characters.")
        String name,

        @NotBlank(message = "Subject Cannot be Empty")
        @Size(min=5,max=150,message = "Subject should be between 5 and 150 Characters.")
        String subject,

        @NotBlank(message = "userType Cannot be Empty")
        @Pattern(regexp="Job Seeker|Employer|Other",message="User-Type must be of type JobSeeker,Employer,Other.")
        String userType)

        implements Serializable {


}
