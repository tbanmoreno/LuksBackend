package com.luksapp.mapper;

import com.luksapp.dto.BilleteraDTO;
import com.luksapp.model.Billetera;
import org.springframework.stereotype.Component;

@Component
public class BilleteraMapper {

    public BilleteraDTO toDTO(Billetera billetera) {
        if (billetera == null) return null;

        return new BilleteraDTO(
                billetera.getIdBilletera(),
                billetera.getCliente().getIdUsuario(), // ✅ AQUI PASAMOS EL ID
                billetera.getSaldo(),
                billetera.getMoneda(),
                billetera.getEstado().name(),
                billetera.getCliente().getNombreCompleto()
        );
    }
}