/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.entities;



import java.io.Serializable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;
import authn.*;


/**
 *
 * @author Aran del Real i Judit Carles
 */
@Entity
@XmlRootElement
public class Customer implements Serializable{
    @Id
    @SequenceGenerator(name="CUSTOMER_ID_GEN", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="CUSTOMER_ID_GEN")
    private Long id;
    
    @NotNull
    @Column(name="NOM_CUSTOMER")
    private String nom;
    
    @OneToOne
    @JoinColumn(name="CUSTOMER_CREDENTIALS_ID", unique=true, nullable=false)
    private Credentials credentials;

    //CONSTRUCTOR
    public Customer() {
    }

    //GETTERS I SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Credentials getCredentials() {
        return credentials;
    }

    public void setCredentials(Credentials credentials) {
        this.credentials = credentials;
    }
    
}
