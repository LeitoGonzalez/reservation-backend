package dev.leogonzalez.reservation_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.leogonzalez.reservation_backend.dto.ClienteDto;
import dev.leogonzalez.reservation_backend.dto.update.UpdateClienteRequest;
import dev.leogonzalez.reservation_backend.exception.BusinessRuleViolationException;
import dev.leogonzalez.reservation_backend.exception.ResourceNotFoundException;
import dev.leogonzalez.reservation_backend.model.entity.Cliente;
import dev.leogonzalez.reservation_backend.repository.ClienteRepository;
import dev.leogonzalez.reservation_backend.repository.ReservaRepository;
import dev.leogonzalez.reservation_backend.service.mapper.ClienteMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final ReservaRepository reservaRepository;

    @Transactional(readOnly = true)
    public List<ClienteDto> list() {
        return clienteRepository.findAll().stream().map(ClienteMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Cliente getEntity(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente not found."));
    }

    @Transactional(readOnly = true)
    public ClienteDto get(Long id) {
        return ClienteMapper.toDto(getEntity(id));
    }

    @Transactional
    public ClienteDto create(ClienteDto dto) {
        Cliente c = ClienteMapper.toEntity(dto);
        c.setId(null);
        return ClienteMapper.toDto(clienteRepository.save(c));
    }

    @Transactional
    public ClienteDto update(Long id, UpdateClienteRequest req) {
        Cliente c = getEntity(id);
        c.setDniCliente(req.dniCliente());
        c.setNombreCliente(req.nombreCliente());
        c.setEmailCliente(req.emailCliente());
        c.setTelefonoCliente(req.telefonoCliente());
        return ClienteMapper.toDto(clienteRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Cliente c = getEntity(id);
        if (reservaRepository.existsByCliente_Id(id)) {
            throw new BusinessRuleViolationException(
                    "No se puede eliminar el cliente: tiene reservas asociadas.");
        }
        clienteRepository.delete(c);
    }
}

