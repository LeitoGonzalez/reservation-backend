package dev.leogonzalez.reservation_backend.service.mapper;

import dev.leogonzalez.reservation_backend.dto.ClienteDto;
import dev.leogonzalez.reservation_backend.model.entity.Cliente;

public final class ClienteMapper {
    private ClienteMapper() {
    }

    public static ClienteDto toDto(Cliente c) {
        if (c == null) {
            return null;
        }
        return new ClienteDto(
                c.getId(),
                c.getDniCliente(),
                c.getNombreCliente(),
                c.getEmailCliente(),
                c.getTelefonoCliente());
    }

    public static Cliente toEntity(ClienteDto dto) {
        if (dto == null) {
            return null;
        }
        Cliente c = new Cliente();
        c.setId(dto.id());
        c.setDniCliente(dto.dniCliente());
        c.setNombreCliente(dto.nombreCliente());
        c.setEmailCliente(dto.emailCliente());
        c.setTelefonoCliente(dto.telefonoCliente());
        return c;
    }
}

