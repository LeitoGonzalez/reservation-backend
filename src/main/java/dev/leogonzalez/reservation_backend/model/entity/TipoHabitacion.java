package dev.leogonzalez.reservation_backend.model.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tipos_habitacion")
public class TipoHabitacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cod_tipo_h", nullable = false, unique = true, length = 50)
    private String codTipoH;

    @Column(name = "nombre_tipo_h", nullable = false, length = 120)
    private String nombreTipoH;

    @Lob
    @Column(name = "descripcion_tipo_h", nullable = false)
    private String descripcionTipoH;

    @Column(name = "capacidad_tipo_h", nullable = false)
    private Integer capacidadTipoH;

    @Column(name = "precio_base_tipo_h", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioBaseTipoH;

    @Column(name = "descuento_larga_estadia", nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoLargaEstadia = BigDecimal.ZERO;

    @Column(name = "minimo_dias_descuento", nullable = false)
    private Integer minimoDiasDescuento = 0;
}

