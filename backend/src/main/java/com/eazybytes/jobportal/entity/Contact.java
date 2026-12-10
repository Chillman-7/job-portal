package com.eazybytes.jobportal.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name="CONTACTS")
@Getter
@Setter
public class Contact extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id",nullable=false)
    private Long id;

    @Column(name = "EMAIL", nullable = false)
    private String email;

    @Lob
    @Column(name = "MESSAGE", nullable = false)
    private String message;

    @Column(name = "NAME", nullable = false)
    private String name;

    //so IF I DONT FILL VALUE FOR STATUS,THEN BY DEFAULT KEEP IT AS NEW.
    @ColumnDefault("'NEW'")
    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;

    @Column(name = "SUBJECT", nullable = false)
    private String subject;

    @Column(name = "USER_TYPE", nullable = false, length = 50)
    private String userType;

}
