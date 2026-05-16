package com.example.ms_pedidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PedidoRequestDTO {

    @NotBlank(message = "El cliente no debe estar vacío")
    private String cliente;

    @NotBlank(message = "El correo no debe estar vacío")
    @Email(message = "El correo debe tener formato válido")
    private String correoCliente;

    @NotNull(message = "El id del producto es obligatorio")
    private Long productoId;

    @NotBlank(message = "El nombre del producto no debe estar vacío")
    private String nombreProducto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima es 1")
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @Min(value = 0, message = "El precio unitario debe ser mayor o igual a 0")
    private BigDecimal precioUnitario;
}
