/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.entities;

import java.io.Serializable;
import java.util.Date;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Usuario
 */
@Entity
@XmlRootElement
public class Tool implements Serializable {
    @Id
    @SequenceGenerator(name="EINA_ID_GEN", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EINA_ID_GEN")
    private Long id;
    
    @NotNull
    @Column(name="NOM_EINA")
    private String nom;
    
    @Column(length=1000, name="DESCRIPCIO_EINA")
    private String descripcio;
    
    @NotNull
    @Column(name="LLENGUATGE_EINA")
    private String llenguatge;
    
    @NotNull
    @Column(length=4000, name="CODI_EINA")
    private String codi;
    
    @Column(name="ES_PRIVAT_EINA")
    private boolean isPrivate;
    
    @ManyToOne
    @JoinColumn(nullable=false, name="AUTOR_EINA_ID")
    private Customer autor;
    
    @Column(name="VERSIO_EINA")
    private String versio;
    
    @Column(name="DATA_CREACIO_EINA")
    private Date data_creacio;
    
    //CONSTRUCTOR
    public Tool() {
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

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public String getLlenguatge() {
        return llenguatge;
    }

    public void setLlenguatge(String llenguatge) {
        this.llenguatge = llenguatge;
    }

    public String getCodi() {
        return codi;
    }

    public void setCodi(String codi) {
        this.codi = codi;
    }

    public Boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public Customer getAutor() {
        return autor;
    }

    public void setAutor(Customer autor) {
        this.autor = autor;
    }

    public String getVersio() {
        return versio;
    }

    public void setVersio(String versio) {
        this.versio = versio;
    }

    public Date getData_creacio() {
        return data_creacio;
    }

    public void setData_creacio(Date data_creacio) {
        this.data_creacio = data_creacio;
    }

    
    
}
