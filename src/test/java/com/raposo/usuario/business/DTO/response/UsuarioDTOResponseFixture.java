package com.raposo.usuario.business.DTO.response;

import com.raposo.usuario.business.DTO.response.EnderecoDTOResponse;
import com.raposo.usuario.business.DTO.response.TelefoneDTOResponse;
import com.raposo.usuario.business.DTO.response.UsuarioDTOResponse;

import java.util.List;

public class UsuarioDTOResponseFixture {
    public static UsuarioDTOResponse build(
            String nome,
            String email,
            String senha,
            List<EnderecoDTOResponse> enderecos,
            List<TelefoneDTOResponse> telefones
    ) {
        return new UsuarioDTOResponse(nome, email, senha, enderecos, telefones);

    }
}
