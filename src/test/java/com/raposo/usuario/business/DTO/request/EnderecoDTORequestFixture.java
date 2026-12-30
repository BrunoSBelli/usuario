package com.raposo.usuario.business.DTO.request;

public class EnderecoDTORequestFixture {

    public static EnderecoDTORequest build(

            String rua,
            Long numero,
            String complemento,
            String cidade,
            String estado,
            String cep) {

        return new EnderecoDTORequest(rua, numero, complemento, cidade, estado, cep);
    }
}
