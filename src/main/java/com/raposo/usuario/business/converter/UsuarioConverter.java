package com.raposo.usuario.business.converter;

import com.raposo.usuario.business.DTO.request.EnderecoDTORequest;
import com.raposo.usuario.business.DTO.request.TelefoneDTORequest;
import com.raposo.usuario.business.DTO.request.UsuarioDTORequest;
import com.raposo.usuario.business.DTO.response.EnderecoDTOResponse;
import com.raposo.usuario.business.DTO.response.TelefoneDTOResponse;
import com.raposo.usuario.business.DTO.response.UsuarioDTOResponse;
import com.raposo.usuario.infrastructure.entity.Endereco;
import com.raposo.usuario.infrastructure.entity.Telefone;
import com.raposo.usuario.infrastructure.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UsuarioConverter {

    public Usuario paraUsuario(UsuarioDTORequest usuarioDTORequest) {
        return Usuario.builder().nome(usuarioDTORequest.getNome()).
                email(usuarioDTORequest.getEmail()).
                senha(usuarioDTORequest.getSenha()).
                enderecos(usuarioDTORequest.getEnderecos() != null ? paraListaEndereco(usuarioDTORequest.getEnderecos()) : null).
                telefones(usuarioDTORequest.getTelefones() != null ? paraListaTelefone(usuarioDTORequest.getTelefones()) : null).
                build();

    }

    public List<Endereco> paraListaEndereco(List<EnderecoDTORequest> enderecoDTORequests) {
        return enderecoDTORequests.stream().map(this::paraEndereco).toList();

        // OU pode fazer como abaixo:
        //List<Endereco> enderecos = new ArrayList<>();
        // for (EnderecoDTO enderecoDTO: enderecoDTOS){
        //      enderecos.add(paraEndereco(enderecoDTO));
        //  }
        //  return enderecos;

    }

    public Endereco paraEndereco(EnderecoDTORequest enderecoDTORequest) {
        return Endereco.builder()
                .rua(enderecoDTORequest.getRua()).
                numero(enderecoDTORequest.getNumero()).
                complemento(enderecoDTORequest.getComplemento()).
                cidade(enderecoDTORequest.getCidade()).
                estado(enderecoDTORequest.getEstado()).
                cep(enderecoDTORequest.getCep()).
                build();
    }

    public List<Telefone> paraListaTelefone(List<TelefoneDTORequest> telefoneDTORequests) {
        return telefoneDTORequests.stream().map(this::paraTelefone).toList();

    }

    public Telefone paraTelefone(TelefoneDTORequest telefoneDTORequest) {
        return Telefone.builder().
                numero(telefoneDTORequest.getNumero()).
                ddd(telefoneDTORequest.getDdd()).
                build();
    }

    //Metodo contrario - De Entity para DTO


    public UsuarioDTOResponse paraUsuarioDTO(Usuario usuarioDTO) {
        return UsuarioDTOResponse.builder().nome(usuarioDTO.getNome()).
                email(usuarioDTO.getEmail()).
                senha(usuarioDTO.getSenha()).
                enderecos(usuarioDTO.getEnderecos() != null ? paraListaEnderecoDTO(usuarioDTO.getEnderecos()) : null).
                telefones(usuarioDTO.getTelefones() != null ? paraListaTelefoneDTO(usuarioDTO.getTelefones()) : null).
                build();

    }

    public List<EnderecoDTOResponse> paraListaEnderecoDTO(List<Endereco> enderecoDTOS) {
        return enderecoDTOS.stream().map(this::paraEnderecoDTO).toList();

        // OU pode fazer como abaixo:
        //List<Endereco> enderecos = new ArrayList<>();
        // for (EnderecoDTO enderecoDTO: enderecoDTOS){
        //      enderecos.add(paraEndereco(enderecoDTO));
        //  }
        //  return enderecos;

    }

    public EnderecoDTOResponse paraEnderecoDTO(Endereco endereco) {
        return EnderecoDTOResponse.builder().id(endereco.getId())
                .rua(endereco.getRua()).
                numero(endereco.getNumero()).
                complemento(endereco.getComplemento()).
                cidade(endereco.getCidade()).
                estado(endereco.getEstado()).
                cep(endereco.getCep()).
                build();
    }

    public List<TelefoneDTOResponse> paraListaTelefoneDTO(List<Telefone> telefoneDTOs) {
        return telefoneDTOs.stream().map(this::paraTelefoneDTO).toList();

    }

    public TelefoneDTOResponse paraTelefoneDTO(Telefone telefone) {
        return TelefoneDTOResponse.builder().
                id(telefone.getId()).
                numero(telefone.getNumero()).
                ddd(telefone.getDdd()).
                build();
    }

    public Usuario updateUsuario(UsuarioDTORequest dto, Usuario entity) {
        return Usuario.builder()
                .nome(dto.getNome() != null ? dto.getNome() : entity.getNome())
                .id(entity.getId())
                .senha(dto.getSenha() != null ? dto.getSenha() : entity.getSenha())
                .email(dto.getEmail() != null ? dto.getEmail() : entity.getEmail())
                .enderecos(entity.getEnderecos())
                .telefones(entity.getTelefones())
                .build();
    }


    public Endereco updateEndereco(EnderecoDTORequest dto, Endereco entity) {
        return Endereco.builder()
                .id(entity.getId())
                .rua(dto.getRua() != null ? dto.getRua() : entity.getRua())
                .numero(dto.getNumero() != null ? dto.getNumero() : entity.getNumero())
                .cidade(dto.getCidade() != null ? dto.getCidade() : entity.getCidade())
                .estado(dto.getEstado() != null ? dto.getEstado() : entity.getEstado())
                .complemento(dto.getComplemento() != null ? dto.getComplemento() : entity.getComplemento())
                .cep(dto.getCep() != null ? dto.getCep() : entity.getCep())
                .usuario_id(entity.getUsuario_id())
                .build();
    }


    public Telefone updateTelefone(TelefoneDTORequest dto, Telefone entity) {
        return Telefone.builder()
                .id(entity.getId())
                .numero(dto.getNumero() != null ? dto.getNumero() : entity.getNumero())
                .ddd(dto.getDdd() != null ? dto.getDdd() : entity.getDdd())
                .usuario_id(entity.getUsuario_id())
                .build();
    }

    public Endereco paraEnderecoEntity(EnderecoDTORequest dto, Long idUsuario) {
        return Endereco.builder()
                .rua(dto.getRua()).
                numero(dto.getNumero()).
                complemento(dto.getComplemento()).
                cidade(dto.getCidade()).
                estado(dto.getEstado()).
                cep(dto.getCep()).
                usuario_id(idUsuario).
                build();
    }

    public Telefone paraTelefoneEntity(TelefoneDTORequest dto, Long idUsuario) {
        return Telefone.builder().
                numero(dto.getNumero()).
                ddd(dto.getDdd()).
                usuario_id(idUsuario).
                build();
    }


}
