package com.example.ms_pedidos.service;

import com.example.ms_pedidos.dto.PedidoRequestDTO;
import com.example.ms_pedidos.dto.PedidoResponseDTO;
import com.example.ms_pedidos.entity.EstadoPedido;

import java.util.List;

public interface PedidoService {
    List<PedidoResponseDTO> listarTodos();
    PedidoResponseDTO obtenerPorId(Long id);
    PedidoResponseDTO guardar(PedidoRequestDTO pedidoRequestDTO);
    PedidoResponseDTO actualizar(Long id, PedidoRequestDTO pedidoRequestDTO);
    void eliminar(Long id);
    PedidoResponseDTO actualizarEstado(Long id, EstadoPedido estado);
}
