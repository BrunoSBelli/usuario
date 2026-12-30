package com.raposo.usuario.business.DTO.request;

public class TelefoneDTORequestFixture {

    public static TelefoneDTORequest build(
            String numero,
            String ddd) {
        return new TelefoneDTORequest(numero, ddd);
    }
}
