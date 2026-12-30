package com.raposo.usuario.business.DTO.request;

import com.raposo.usuario.business.DTO.request.EnderecoDTORequest;
import com.raposo.usuario.business.DTO.request.TelefoneDTORequest;
import com.raposo.usuario.business.DTO.request.UsuarioDTORequest;

import java.util.List;

public class UsuarioDTORequestFixture {
    public static UsuarioDTORequest build(
            String nome,
            String email,
            String senha,
            List<EnderecoDTORequest> enderecos,
            List<TelefoneDTORequest> telefones
    ) {
        return new UsuarioDTORequest(nome, email, senha, enderecos, telefones);

    }
}
