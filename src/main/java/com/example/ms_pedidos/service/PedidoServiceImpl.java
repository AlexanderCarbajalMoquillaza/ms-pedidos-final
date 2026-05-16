package com.example.ms_pedidos.service;

import com.example.ms_pedidos.dto.PedidoRequestDTO;
import com.example.ms_pedidos.dto.PedidoResponseDTO;
import com.example.ms_pedidos.entity.EstadoPedido;
import com.example.ms_pedidos.entity.Pedido;
import com.example.ms_pedidos.exception.ResourceNotFoundException;
import com.example.ms_pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;

    @Override
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PedidoResponseDTO obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));
        return mapToDTO(pedido);
    }

    @Override
    public PedidoResponseDTO guardar(PedidoRequestDTO request) {
        Pedido pedido = new Pedido();
        pedido.setCliente(request.getCliente());
        pedido.setCorreoCliente(request.getCorreoCliente());
        pedido.setProductoId(request.getProductoId());
        pedido.setNombreProducto(request.getNombreProducto());
        pedido.setCantidad(request.getCantidad());
        pedido.setPrecioUnitario(request.getPrecioUnitario());
        
        // Cálculo automático del total
        BigDecimal total = request.getPrecioUnitario().multiply(new BigDecimal(request.getCantidad()));
        pedido.setTotal(total);
        
        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        return mapToDTO(pedidoGuardado);
    }

    @Override
    public PedidoResponseDTO actualizar(Long id, PedidoRequestDTO request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));
        
        pedido.setCliente(request.getCliente());
        pedido.setCorreoCliente(request.getCorreoCliente());
        pedido.setProductoId(request.getProductoId());
        pedido.setNombreProducto(request.getNombreProducto());
        pedido.setCantidad(request.getCantidad());
        pedido.setPrecioUnitario(request.getPrecioUnitario());
        
        // Recálculo del total
        BigDecimal total = request.getPrecioUnitario().multiply(new BigDecimal(request.getCantidad()));
        pedido.setTotal(total);
        
        Pedido pedidoActualizado = pedidoRepository.save(pedido);
        return mapToDTO(pedidoActualizado);
    }

    @Override
    public void eliminar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));
        pedidoRepository.delete(pedido);
    }

    @Override
    public PedidoResponseDTO actualizarEstado(Long id, EstadoPedido estado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));
        
        pedido.setEstado(estado);
        Pedido pedidoActualizado = pedidoRepository.save(pedido);
        return mapToDTO(pedidoActualizado);
    }

    private PedidoResponseDTO mapToDTO(Pedido pedido) {
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setId(pedido.getId());
        dto.setCliente(pedido.getCliente());
        dto.setCorreoCliente(pedido.getCorreoCliente());
        dto.setProductoId(pedido.getProductoId());
        dto.setNombreProducto(pedido.getNombreProducto());
        dto.setCantidad(pedido.getCantidad());
        dto.setPrecioUnitario(pedido.getPrecioUnitario());
        dto.setTotal(pedido.getTotal());
        dto.setEstado(pedido.getEstado());
        dto.setFechaCreacion(pedido.getFechaCreacion());
        return dto;
    }
}
