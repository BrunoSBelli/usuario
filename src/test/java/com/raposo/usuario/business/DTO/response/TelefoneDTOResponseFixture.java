package com.raposo.usuario.business.DTO.response;

public class TelefoneDTOResponseFixture {

    public static TelefoneDTOResponse build(
            Long id,
            String numero,
            String ddd) {
        return new TelefoneDTOResponse(id, numero, ddd);
    }
}
