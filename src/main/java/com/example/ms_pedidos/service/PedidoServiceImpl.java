package com.example.ms_pedidos.service;

import com.example.ms_pedidos.client.ProductoApiClient;
import com.example.ms_pedidos.dto.PedidoRequestDTO;
import com.example.ms_pedidos.dto.PedidoResponseDTO;
import com.example.ms_pedidos.entity.EstadoPedido;
import com.example.ms_pedidos.entity.Pedido;
import com.example.ms_pedidos.exception.ResourceNotFoundException;
import com.example.ms_pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoApiClient productoApiClient;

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
    @Transactional
    public PedidoResponseDTO guardar(PedidoRequestDTO request) {
        productoApiClient.descontarStock(request.getProductoId(), request.getCantidad());

        Pedido pedido = new Pedido();
        pedido.setCliente(request.getCliente());
        pedido.setCorreoCliente(request.getCorreoCliente());
        pedido.setProductoId(request.getProductoId());
        pedido.setNombreProducto(request.getNombreProducto());
        pedido.setCantidad(request.getCantidad());
        pedido.setPrecioUnitario(request.getPrecioUnitario());
        pedido.setEstado(EstadoPedido.RECIBIDO);

        BigDecimal total = request.getPrecioUnitario().multiply(new BigDecimal(request.getCantidad()));
        pedido.setTotal(total);

        return mapToDTO(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public PedidoResponseDTO actualizar(Long id, PedidoRequestDTO request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));

        boolean estabaCancelado = pedido.getEstado() == EstadoPedido.CANCELADO;

        if (!estabaCancelado) {
            productoApiClient.aumentarStock(pedido.getProductoId(), pedido.getCantidad());
        }

        productoApiClient.descontarStock(request.getProductoId(), request.getCantidad());

        pedido.setCliente(request.getCliente());
        pedido.setCorreoCliente(request.getCorreoCliente());
        pedido.setProductoId(request.getProductoId());
        pedido.setNombreProducto(request.getNombreProducto());
        pedido.setCantidad(request.getCantidad());
        pedido.setPrecioUnitario(request.getPrecioUnitario());

        BigDecimal total = request.getPrecioUnitario().multiply(new BigDecimal(request.getCantidad()));
        pedido.setTotal(total);

        if (estabaCancelado) {
            pedido.setEstado(EstadoPedido.RECIBIDO);
        }

        return mapToDTO(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));

        if (pedido.getEstado().reservaStock()) {
            productoApiClient.aumentarStock(pedido.getProductoId(), pedido.getCantidad());
        }

        pedidoRepository.delete(pedido);
    }

    @Override
    @Transactional
    public PedidoResponseDTO actualizarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con el id: " + id));

        EstadoPedido estadoAnterior = pedido.getEstado();

        if (estadoAnterior != EstadoPedido.CANCELADO && nuevoEstado == EstadoPedido.CANCELADO) {
            productoApiClient.aumentarStock(pedido.getProductoId(), pedido.getCantidad());
        } else if (estadoAnterior == EstadoPedido.CANCELADO && nuevoEstado != EstadoPedido.CANCELADO) {
            productoApiClient.descontarStock(pedido.getProductoId(), pedido.getCantidad());
        }

        pedido.setEstado(nuevoEstado);
        return mapToDTO(pedidoRepository.save(pedido));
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
