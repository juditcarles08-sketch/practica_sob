/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.entities;


import java.io.Serializable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Usuario
 */
@Entity
@XmlRootElement
public class Etiqueta implements Serializable{
    @Id
    @SequenceGenerator(name="ETIQUETA_ID_GEN", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ETIQUETA_ID_GEN")
    private Long id;
    
    @Column(unique=true, name="NOM_ETIQUETA")
    @NotNull
    private String name;

    
    //CONSTRUCTOR
    public Etiqueta() {}
    
    
    //GETTERS I SETTERS
        public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
}
