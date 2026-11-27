/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.entities;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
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
public class Prompt implements Serializable{
    @Id
    @SequenceGenerator(name="PROMPT_ID_GEN", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PROMPT_ID_GEN")
    private Long id;
    
    @NotNull
    @Column(name="TITOL_PROMPT")
    private String titol;
    
    @Column(length=1000, name="DESCRIPCIO_PROMPT")
    private String descripcio;
    
    @NotNull
    @Column(length=4000, name="PLANTILLA_PROMPT")
    private String plantilla;
    
    @NotNull
    @ManyToOne
    @JoinColumn(name="AUTOR_PROMPT_ID", nullable=false)
    private Customer autor;
    
    @Column(name="ES_PRIVAT_PROMPT")
    private boolean isPrivate;
    
    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
        name="ETIQUETA_PROMPT",
        joinColumns=@JoinColumn(name="PROMPT_ID"),
        inverseJoinColumns=@JoinColumn(name="ETIQUETA_ID")
    )
    private List<Etiqueta> etiquetes = new ArrayList<>();
    
    @ManyToMany
    @JoinTable(
        name="EINA_PROMPT",
        joinColumns=@JoinColumn(name="PROMPT_ID"),
        inverseJoinColumns=@JoinColumn(name="EINA_ID")
    )
    private List<Tool> eina = new ArrayList<>();
    
    @Column(name="DATA_CREACIO_PROMPT")
    private Date data_creacio;

    //CONSTRUCTOR
    public Prompt() {}
    
    //GETTERS I SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitol() {
        return titol;
    }

    public void setTitol(String titol) {
        this.titol = titol;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public String getPlantilla() {
        return plantilla;
    }

    public void setPlantilla(String plantilla) {
        this.plantilla = plantilla;
    }

    public Customer getAutor() {
        return autor;
    }

    public void setAutor(Customer autor) {
        this.autor = autor;
    }

    public Boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public List<Etiqueta> getEtiquetes() {
        return etiquetes;
    }

    public void setEtiquetes(List<Etiqueta> etiquetes) {
        this.etiquetes = etiquetes;
    }

    public List<Tool> getEina() {
        return eina;
    }

    public void setEina(List<Tool> eina) {
        this.eina = eina;
    }

    public Date getData_creacio() {
        return data_creacio;
    }

    public void setData_creacio(Date data_creacio) {
        this.data_creacio = data_creacio;
    }

    
    
}
