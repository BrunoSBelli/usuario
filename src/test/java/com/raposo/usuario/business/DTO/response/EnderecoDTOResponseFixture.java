package com.raposo.usuario.business.DTO.response;

import com.raposo.usuario.business.DTO.response.EnderecoDTOResponse;

public class EnderecoDTOResponseFixture {
    public static EnderecoDTOResponse build(
            Long id,
            String rua,
            Long numero,
            String complemento,
            String cidade,
            String estado,
            String cep) {
        return new EnderecoDTOResponse(id, rua, numero, complemento, cidade, estado, cep);
    }
}
