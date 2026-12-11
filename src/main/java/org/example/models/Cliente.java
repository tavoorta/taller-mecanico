package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente del taller, particular o empresa, con su persona de contacto y su historial de citas.
 */
@Data
@Entity
@Table(name = "cliente", schema = "ad")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 30)
    private String tipo;

    @Column(name = "fecha_alta")
    private LocalDate fechaAlta;

    @Column(name = "persona_contacto", nullable = false, length = 80)
    private String personaContacto;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @Column(name = "ultima_cita")
    private LocalDate ultimaCita;

    @OneToMany(mappedBy = "cliente", fetch = FetchType.EAGER)
    private List<Cita> citas = new ArrayList<>();

    /**
     * Añade una cita al cliente y la enlaza con él.
     *
     * @param cita cita que se añade
     */
    public void addCita(Cita cita) {
        cita.setCliente(this);
        this.citas.add(cita);
    }

    /**
     * Quita una cita del cliente y la deja sin cliente.
     *
     * @param cita cita que se quita
     */
    public void removeCita(Cita cita) {
        cita.setCliente(null);
        this.citas.remove(cita);
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", personaContacto='" + personaContacto + '\'' +
                ", telefonoContacto='" + telefonoContacto + '\'' +
                ", ultimaCita=" + ultimaCita +
                '}';
    }


}