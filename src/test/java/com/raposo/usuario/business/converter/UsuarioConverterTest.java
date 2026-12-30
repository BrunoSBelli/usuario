package com.raposo.usuario.business.converter;

import com.raposo.usuario.business.DTO.request.*;
import com.raposo.usuario.infrastructure.entity.Endereco;
import com.raposo.usuario.infrastructure.entity.Telefone;
import com.raposo.usuario.infrastructure.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class UsuarioConverterTest {

    private final UsuarioConverter usuarioConverter = new UsuarioConverter();
    Usuario usuarioEntity;
    Endereco enderecoEntity;
    Telefone telefoneEntity;
    UsuarioDTORequest usuarioDTORequest;
    EnderecoDTORequest enderecoDTORequest;
    TelefoneDTORequest telefoneDTORequest;

    @BeforeEach
    public void setup() {

        enderecoEntity = Endereco.builder().rua("dos bobos").numero(90L).complemento("perto da casa").cidade("Arajá").estado("PR").cep("89295000").build();

        usuarioEntity = Usuario.builder().nome("Usuario").email("usuario@email.com").senha("123455").enderecos(null).telefones(null).build();

        telefoneEntity = Telefone.builder().numero("12345678").ddd("45").build();

        enderecoDTORequest = EnderecoDTORequestFixture.build("dos bobos", 90L, "perto da casa", "Arajá", "PR", "89295000");

        usuarioDTORequest = UsuarioDTORequestFixture.build("Usuario", "usuario@email.com", "123455", null, null);

        telefoneDTORequest = TelefoneDTORequestFixture.build("12345678", "45");
    }

    @Test
    void deveConverterParaUsuarioEntity() {
        Usuario entity = usuarioConverter.paraUsuario(usuarioDTORequest);

        // compara campo por campo, não a referência do objeto
        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(usuarioEntity);
    }

    @Test
    void deveConverterParaEnderecoEntity() {
        Endereco entity = usuarioConverter.paraEndereco(enderecoDTORequest);

        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(enderecoEntity);

    }

    @Test
    void deveConverterParaTelefoneEntity() {
        Telefone entity = usuarioConverter.paraTelefone(telefoneDTORequest);

        assertThat(entity)
                .usingRecursiveComparison()
                .isEqualTo(telefoneEntity);

    }

    @Test
    void deveAtualizarSomenteRua() {
        EnderecoDTORequest dto = EnderecoDTORequestFixture.build("Rua nova", null, null, null, null, null);

        Endereco enderecoAtualizado = usuarioConverter.updateEndereco(dto, enderecoEntity);

        assertThat(enderecoAtualizado.getRua()).isEqualTo("Rua nova"); //mudou
        assertThat(enderecoAtualizado.getNumero()).isEqualTo(90L); //manteve
        assertThat(enderecoAtualizado.getCidade()).isEqualTo("Arajá"); //manteve
    }

    @Test
    void deveAtualizarSomenteNome() {
        UsuarioDTORequest dto = UsuarioDTORequestFixture.build("João", null, null, null, null);

        Usuario usuarioAtualizado = usuarioConverter.updateUsuario(dto, usuarioEntity);

        assertThat(usuarioAtualizado.getNome()).isEqualTo("João"); //mudou
        assertThat(usuarioAtualizado.getSenha()).isEqualTo("123455"); //manteve
        assertThat(usuarioAtualizado.getEmail()).isEqualTo("usuario@email.com"); //manteve
    }

    @Test
    void deveAtualizarDDD() {
        TelefoneDTORequest dto = TelefoneDTORequestFixture.build(null, "047");

        Telefone telefoneAtualizado = usuarioConverter.updateTelefone(dto, telefoneEntity);

        assertThat(telefoneAtualizado.getDdd()).isEqualTo("047"); //mudou
        assertThat(telefoneAtualizado.getNumero()).isEqualTo("12345678"); //manteve

    }


}
